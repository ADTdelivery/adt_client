# App móvil del vecino — Lógica de negocio (Kotlin Multiplatform)

**Alcance de este documento:** únicamente la lógica de negocio de la app móvil (Kotlin KMP, Android/iOS) que usa el vecino para reportar incidentes de seguridad. No incluye código ni decisiones de UI visual. Se apoya enteramente en la API móvil ya implementada (`backend-logica-sistema-reportes.md`, sección 4). El panel Angular (superadmin/operador) se documenta aparte.

Esta es la única superficie del sistema donde el usuario **no tiene cuenta ni sesión**: el reportante es y debe permanecer siempre anónimo. La app nunca envía, ni el backend nunca pide, ningún dato que identifique a quien reporta.

---

## 1. Principios de diseño heredados del backend

1. **Anonimato total.** La app no maneja login de usuario, no genera ni envía ningún identificador de persona. El único header de autenticación es la **API key de aplicación** (fija, embebida en el binario/config de la app, nunca ligada a una persona) — ver sección 2.
2. **El perjudicado es opcional y es otra persona, no quien reporta.** La app puede ofrecer un formulario para cargar datos de la persona afectada (si aplica al tipo de incidente), pero deja explícito en la UI que es sobre "otra persona", no autoidentificación del reportante.
3. **Modo offline es responsabilidad exclusiva de la app.** El backend no sabe ni le importa si el reporte se generó hace 2 minutos o hace 3 horas sin conexión — por eso existe `fechaCapturaUbicacion` (momento real de la captura GPS) separado de la fecha de creación en el servidor. La app debe:
   - Permitir crear un reporte completo sin conexión (guardado en almacenamiento local).
   - Reintentar el envío cuando vuelva la conexión, sin duplicar (ver sección 3, idempotencia).
   - Mostrar al usuario claramente qué reportes están "guardados localmente, pendientes de enviar" vs. "enviados y con código de seguimiento confirmado".
4. **Todas las operaciones de creación/confirmación son idempotentes del lado del servidor** — la app debe generar y reutilizar sus propias claves de idempotencia (UUID) para poder reintentar con seguridad ante caídas de red a mitad de una operación.
5. **La app nunca ve el estado interno de gestión del reporte** (quién lo atiende, comentarios de operador, etc.) — solo puede consultar el estado público y las fechas, de forma anónima, con el código de seguimiento.

---

## 2. Autenticación de la app (API key)

- Cada request a `/api/mobile/**` debe incluir el header `X-App-Api-Key` con el valor fijo distribuido con la build oficial de la app (no es secreta de cara al usuario final del dispositivo, pero sí debe protegerse de exponerse en logs o en control de versiones del repositorio de la app — se recomienda inyectarla en tiempo de build desde una variable de entorno del pipeline de CI, nunca hardcodeada en el repo).
- Si la key falta o es inválida, el backend responde `401` para **cualquier** endpoint móvil, incluida la consulta anónima de estado — no es un fallo silencioso, la app debe tener un manejo de error genérico para este caso (típicamente indica una build vieja/corrupta o un problema de configuración, no algo que el usuario final pueda resolver).
- No hay concepto de "renovar" esta key en tiempo de ejecución: es fija por versión de la app. Si se debe rotar, implica una nueva versión de la app.

---

## 3. Flujo de creación de un reporte

Reproduce exactamente los pasos 1-3 de la sección 4 del documento de backend. La app debe modelarlo como una máquina de estados local (no solo una llamada HTTP secuencial), porque cada paso puede fallar independientemente por la red.

### Paso 0 — Selección de categoría (previo, en el propio dispositivo)

- `GET /api/mobile/categorias` — catálogo de categorías activas (`id`, `nombre`, `flujo`, `requiereMultimedia`). Cachear esta lista localmente (cambia con poca frecuencia) para poder iniciar un reporte incluso sin conexión; refrescar en cada arranque de la app si hay red disponible.
- El campo `flujo` (`RAPIDO`/`COMPLETO`) determina cuántos pasos tiene el formulario:
  - **RAPIDO**: categoría + ubicación + (opcional) foto/comentario mínimo — pensado para reportar en segundos en una emergencia.
  - **COMPLETO**: incluye además comentario detallado y el formulario opcional de perjudicado.
- El campo `requiereMultimedia` condiciona el formulario: si es `true`, la app debe guiar al usuario a adjuntar al menos un archivo antes de considerar el reporte "listo para enviar" (aunque técnicamente el paso 1 del backend no lo exige de forma bloqueante — ver nota en la sección 4).

### Paso 1 — Creación de metadata

`POST /api/mobile/reportes`

Campos que la app arma y envía:
- `claveIdempotencia`: **UUID generado por la propia app en el dispositivo**, en el momento en que el usuario confirma el envío (no en el momento de guardar el borrador local). Debe persistirse junto con el borrador local, para que un reintento posterior (incluso tras cerrar y reabrir la app) reutilice el mismo valor.
- `categoriaId`.
- `comentario` (opcional, texto libre).
- `latitud`, `longitud`: capturadas por GPS. Validar en el dispositivo que estén dentro de rango antes de intentar enviar (-90/90, -180/180) — el backend las rechaza igual, pero es un error evitable en el propio formulario.
- `precisionMetros`: la precisión reportada por el GPS del dispositivo en el momento de la captura (viene del propio proveedor de ubicación del sistema operativo).
- `ubicacionAjustadaManualmente`: `true` si el usuario movió el pin en el mapa a mano porque el GPS venía impreciso. **Este flag es importante**: si el backend recibe una precisión pobre y este flag en `false`, marca el reporte para revisión manual del operador y **no lo asigna automáticamente** a un punto de atención. La app debe, entonces:
  - Mostrar al usuario, cuando la precisión del GPS sea mala (umbral configurable en el backend, orientativamente >100 m), una sugerencia activa de "ajustar el pin manualmente" antes de enviar, explicando que esto agiliza la atención.
  - Si el usuario efectivamente arrastra el pin, enviar `ubicacionAjustadaManualmente = true` con las coordenadas finales.
- `fechaCapturaUbicacion`: el instante real en que se tomó la coordenada (no el instante de envío) — crítico para reportes creados offline y enviados después.
- `perjudicados` (opcional, lista): cada uno con `nombre`, `documentoIdentidad`, `telefonoContacto`, `relacionConIncidente` y `aceptaSerContactado`, todos opcionales salvo que la UI decida pedir algo como mínimo por buenas prácticas propias (el backend acepta un registro vacío o parcial).

Respuesta: `reporteId`, `codigoSeguimiento`, `estado` (siempre `PENDIENTE` en este punto), `requiereRevisionOperador`, `requiereMultimedia`.

- **Guardar inmediatamente `reporteId` y `codigoSeguimiento` en el almacenamiento local**, asociados al borrador — a partir de aquí, cualquier reintento de los pasos 2/3 usa este `reporteId`, no se vuelve a llamar al paso 1.
- Mostrar el `codigoSeguimiento` al usuario apenas se recibe, con una explicación clara de que es su forma de hacer seguimiento anónimo (sección 5) — es lo único que "le queda" al vecino de su reporte, conviene ofrecer copiarlo/compartirlo/guardarlo en una sección de "mis reportes" local del dispositivo.
- **Reintento ante fallo de red en este paso**: reenviar exactamente el mismo `claveIdempotencia` y el mismo cuerpo. El backend detecta la clave ya usada y devuelve el mismo `reporteId`/`codigoSeguimiento` sin crear un duplicado — la app debe tratar una respuesta `201` en el reintento igual que en el primer intento exitoso (no hay forma de que el cliente distinga "se creó ahora" de "ya existía", y no debería importarle: el resultado observable es el mismo).

### Paso 2 — Solicitud de URLs de subida (solo si hay multimedia)

`POST /api/mobile/reportes/{reporteId}/multimedia/urls`

- Se envía la lista de archivos que la app **tiene intención de subir**: por cada uno, `tipo` (`FOTO`/`VIDEO`/`AUDIO`), `mimeType`, `tamanoBytes`, `duracionSegundos` (si aplica), `orden` (para mantener el orden de presentación) y `nombreArchivoOriginal`.
- El backend valida tipo MIME y tamaño contra los límites configurados **antes** de generar la URL — si un archivo no pasa la validación, ese ítem específico falla (`422`) y el resto puede seguir su curso; la app debe manejar esto por archivo, no abortar todo el lote por un archivo inválido.
- La respuesta trae, por archivo, `multimediaId`, `claveS3`, `urlSubida` (URL pre-firmada de PUT directo a S3) y `expira` (momento de expiración de la URL, por defecto ~15 minutos).
- **La app sube el binario directamente a S3 usando esa URL** (un `PUT` HTTP con el archivo como cuerpo y el `Content-Type` correspondiente) — el backend nunca recibe ni ve el archivo. Esto es intencional para conexiones inestables y archivos pesados (video): la subida no compite con el resto del tráfico de la API ni depende de que el backend esté disponible.
- Si la URL expira antes de completar la subida (conexión muy lenta, o el usuario dejó la app en segundo plano un buen rato), **reintentar el paso 2 para ese archivo puntual**: como la clave S3 se construye de forma determinística (`reporteId` + `tipo` + `orden` + nombre), pedir de nuevo la URL para el mismo `orden` reutiliza el mismo registro en el backend en vez de crear uno duplicado — es seguro reintentar este paso las veces que haga falta.
- Guardar localmente, por cada archivo, el `multimediaId` recibido — se necesita para el paso 3.

### Paso 3 — Confirmación de subida

`POST /api/mobile/reportes/{reporteId}/multimedia/confirmar` con la lista de `multimediaIds` que se subieron **con éxito** a S3 (verificado por un código `200`/`204` de la propia subida PUT a S3, no solo por haber iniciado la subida).

- Confirmar únicamente los que realmente terminaron de subirse. Si algún archivo falló definitivamente (tras los reintentos que la app considere razonables), no incluirlo en la confirmación — puede confirmarse una subida parcial (por ejemplo, 2 de 3 fotos) y el reporte sigue su curso igual.
- Cuando el backend recibe la confirmación de **todos** los archivos que había declarado en el paso 2 para ese reporte, marca `multimediaConfirmada = true` y, si la categoría es de flujo estándar (no requiere revisión por GPS impreciso), recién en ese momento dispara el matching geográfico y la asignación a un punto de atención — **para categorías con `requiereMultimedia = true`, el reporte no se asigna hasta que este paso se complete**. La app debe comunicar esto con claridad: "tu reporte no será atendido hasta que termine de subir la evidencia", con un indicador de progreso persistente (no algo que desaparezca si el usuario cierra la app a mitad de la subida).
- Si la categoría no exige multimedia (`requiereMultimedia = false`), el backend ya intentó la asignación en el paso 1 — subir archivos después (si el usuario decide agregar una foto opcional) sigue funcionando vía los pasos 2/3, pero no es bloqueante para la atención del reporte.
- Este paso es naturalmente reintentable: reenviar la misma lista de `multimediaIds` confirmados no tiene efectos adversos (el backend simplemente vuelve a marcarlos como confirmados).

---

## 4. Cola de envío offline

La app debe mantener una cola local persistente (base de datos embebida — SQLDelight u otra solución KMP) con los reportes que todavía no completaron los 3 pasos, y un worker de sincronización en segundo plano (WorkManager en Android, BGTaskScheduler en iOS, o el mecanismo KMP equivalente) que:

1. Detecta conectividad disponible.
2. Recorre los reportes locales en estado `borrador_sin_enviar` → ejecuta el paso 1 si no tiene `reporteId` todavía.
3. Para los que ya tienen `reporteId` pero archivos sin subir → reintenta paso 2/subida S3/paso 3 por cada archivo pendiente.
4. Actualiza el estado local del reporte a `enviado` recién cuando el paso 1 fue exitoso (con o sin multimedia pendiente) — el usuario debe poder ver su `codigoSeguimiento` apenas se complete el paso 1, sin esperar a que termine de subir toda la evidencia.
5. Maneja backoff exponencial ante fallos repetidos, y un límite razonable de reintentos automáticos antes de requerir una acción explícita del usuario ("reintentar ahora").

La app **no debe** re-generar `claveIdempotencia` en cada reintento del worker — se genera una sola vez por reporte, al momento en que el usuario confirma el envío inicial, y se reutiliza en todos los reintentos subsiguientes de ese mismo reporte, sin importar cuánto tiempo pase.

---

## 5. Consulta anónima de estado

`GET /api/mobile/reportes/seguimiento/{codigoSeguimiento}` — sin autenticación de persona, sin necesidad de tener el `reporteId` (que es interno), solo con el código público.

- Respuesta: `codigoSeguimiento`, `estado`, `fechaCreacion`, `fechaActualizacion`. Nada más — el backend deliberadamente no expone comentarios de operador, punto de atención asignado, ni ningún otro dato interno.
- La app debe ofrecer una pantalla de "seguir un reporte" donde el vecino pueda ingresar (o pegar) un código de seguimiento, incluso de un reporte hecho desde otro dispositivo o reinstalación de la app — es intencionalmente independiente de cualquier identidad de dispositivo o cuenta.
- Traducir el `estado` técnico a un lenguaje claro para el vecino, por ejemplo:
  | Estado técnico | Mensaje sugerido al vecino |
  |---|---|
  | `PENDIENTE` | "Tu reporte está siendo procesado." |
  | `ASIGNADO` | "Tu reporte fue recibido por la comisaría/serenazgo correspondiente." |
  | `EN_ATENCION` | "Tu reporte está siendo atendido." |
  | `RESUELTO` | "Tu reporte fue atendido y cerrado." |
  | `REASIGNADO` | "Tu reporte está siendo reasignado a otro punto de atención." |
  | `DESCARTADO` / `FALSO_REPORTE` | "Tu reporte fue revisado y cerrado sin seguimiento adicional." |
- Si el código no existe (`404`), mostrar un mensaje de "código no encontrado, verifica que esté bien escrito" — no distinguir entre "nunca existió" y "fue borrado", el backend no borra reportes.

---

## 6. Manejo de errores y reintentos

- Mismo contrato de error del backend en toda la API móvil: `{ timestamp, status, error, message, path, detalles? }`.
- `401` (API key inválida/ausente): error de configuración de la app, no accionable por el usuario — reportarlo a un canal de diagnóstico/crash-reporting propio de la app, no mostrarlo crudo al usuario.
- `422` en el paso 1 (p. ej. categoría inexistente porque el catálogo local quedó desactualizado): refrescar el catálogo de categorías y permitir reintentar la selección.
- `422` puntual en el paso 2 (un archivo con MIME/tamaño inválido): descartar ese archivo específico de la subida, avisar al usuario cuál y por qué, y continuar con el resto.
- Errores de red genéricos en cualquier paso: delegar al mecanismo de cola/reintento de la sección 4, no fallar visiblemente al usuario salvo que se agoten los reintentos automáticos.

---

## 7. Fuera de alcance de este documento

- Diseño visual/UX detallado de las pantallas.
- Lógica del panel web (Angular), documentada aparte en `frontend-logica-panel-superadmin.md` y `frontend-logica-panel-operador.md`.
- Lógica antispam (fuera de alcance también del backend; se define con otra técnica, en otro documento).
- Alertas comunitarias preventivas (posible fase futura, no contemplada en el backend actual).
- Contacto directo al perjudicado desde la app (no existe ese flujo; el `telefonoContacto` es solo para que el punto de atención lo use, nunca para que la propia app llame o mensajee).
