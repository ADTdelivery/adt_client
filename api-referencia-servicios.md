# Referencia de servicios — API móvil

Todos bajo `/api/mobile/**`. Sin login ni sesión de usuario — la única credencial es el header `X-App-Api-Key` (valor fijo de la app); si falta o es inválida, cualquier endpoint responde `401`.

`?` = campo opcional/nullable.

**`GET /api/mobile/reportes` y `GET /api/mobile/reportes/cercanos` son públicos sin login de persona** — cualquiera con la API key de la app (no secreta de cara al usuario final) puede listar todos los reportes del sistema, incluida su evidencia. Por eso, a propósito, **no** incluyen ningún dato personal (ni del reportante ni del perjudicado): esos campos solo existen en `ReporteDetalleResponse`, de la API web autenticada por rol. La evidencia (`multimedia`, con `urlDescarga`) **sí** es pública — decisión explícita distinta de la de los datos personales, no un descuido.

Formato de error, igual en todos los endpoints:
```
{ timestamp, status: int, error: String, message: String, path: String, detalles: [String] }
```
`detalles` solo viene poblado en errores `400` de validación de formato (uno por campo inválido, formato `"campo: mensaje"`).

---

## GET /api/mobile/categorias

**Qué hace:** devuelve el catálogo de categorías activas, para que la app arme el selector de categoría y decida qué tan largo mostrar el formulario de reporte (según `flujo`).

**Request:** sin parámetros.

**Response — 200 OK:**
```
[
  { id: Long, nombre: String, flujo: "RAPIDO" | "COMPLETO", requiereMultimedia: boolean }
]
```
- `flujo`: `RAPIDO` = formulario mínimo (categoría + ubicación + opcional foto/comentario, pensado para emergencias); `COMPLETO` = incluye comentario detallado y formulario de perjudicado.
- `requiereMultimedia`: si es `true`, el reporte creado con esa categoría **no se asigna a un punto de atención** hasta que se confirme al menos un archivo multimedia (ver paso 3 más abajo).

**Casos:**
- Catálogo vacío (no hay categorías activas): `200` con `[]`, no es un error.
- Categorías inactivas (`activo = false` en el panel web): no aparecen en esta lista.
- Sin `X-App-Api-Key` o inválida: `401`.

---

## GET /api/mobile/reportes

**Qué hace:** lista **todos** los reportes del sistema (de cualquier vecino, no solo los creados por el dispositivo que llama), paginado. Reutiliza el mismo caso de uso que usa el panel superadmin — sin datos personales, ver nota al principio de este documento.

**Request (query params, todos opcionales):**
```
estados: EstadoReporte[]   // filtro por estado, repetible (?estados=ASIGNADO&estados=EN_ATENCION)
page: int                  // 0-indexed, default 0
size: int                  // default 20
sort: String               // ej. "prioridad,desc" o "fechaCreacion,asc", repetible
```

**Response — 200 OK:**
```
{
  contenido: [
    {
      id, codigoSeguimiento, categoriaId, prioridad: "ALTA"|"MEDIA"|"BAJA",
      estado: "PENDIENTE"|"ASIGNADO"|"EN_ATENCION"|"RESUELTO"|"REASIGNADO"|"DESCARTADO"|"FALSO_REPORTE",
      latitud, longitud,
      departamentoDetectado?, provinciaDetectado?, distritoDetectado?,   // los 3 juntos, o ninguno si no hubo matching todavía
      flujoOrigen: "RAPIDO"|"COMPLETO",
      multimediaConfirmada: boolean,
      requiereRevisionOperador: boolean,
      fechaCreacion, fechaActualizacion,
      multimedia: [
        {
          id, tipo: "FOTO"|"VIDEO"|"AUDIO", claveS3,
          duracionSegundos?,   // aplica a audio/video
          tamanoBytes?,
          orden,
          urlDescarga          // URL de lectura pre-firmada, generada al vuelo en cada consulta
        }
      ]
    }
  ],
  pagina: int, tamano: int, totalElementos: long, totalPaginas: int
}
```
`multimedia` solo trae archivos con `estadoSubida = CONFIRMADA` en la base (los pendientes/fallidos no tienen contenido real en S3 todavía, así que se excluyen). `urlDescarga` expira igual que las de subida (`presigned-url-expiration-minutes`, 15 min por defecto) — no guardarla más allá de esa consulta.

**No incluye** `comentario`, `reportanteNombre/Apellido/DocumentoIdentidad/Telefono` ni `perjudicados` — esos son exclusivos de la API web autenticada.

**Pendiente de confirmar (2026-08-12):** el usuario pidió mostrar `puntoAtencionAsignado` (mismo shape que en `POST /reportes` — ver más abajo) también en el detalle de un reporte ya creado. Verificado con una captura real: hoy **no** viene en esta respuesta, ni siquiera para un reporte con `estado: "ASIGNADO"` (ver `api-ejemplos-reportes-movil.md`, id 87). La app ya está lista para mostrarlo apenas el backend lo agregue acá (campo opcional, no rompe nada mientras no llegue) — falta que el backend lo sume a este endpoint.

**Casos:**
- **Sin filtros:** `200` con todos los reportes del sistema, página por defecto (20).
- **Con `estados`:** solo devuelve reportes en alguno de los estados indicados.
- **Reporte sin evidencia, o con archivos declarados pero aún no confirmados:** `multimedia: []`, no `null`.
- **Sistema sin reportes:** `200` con `contenido: []`, `totalElementos: 0`.
- **`page` más allá del total de páginas:** `200` con `contenido: []` (no es un error).
- **Sin `X-App-Api-Key` o inválida:** `401`.

---

## GET /api/mobile/reportes/cercanos

**Qué hace:** lista los reportes dentro de un radio (en km) alrededor de una coordenada, ordenados del más cercano al más lejano. Pensado para "reportes cerca de mí" en el mapa de la app, con radio ajustable por el usuario (ej. 5 km, 10 km). Misma política de datos que el resto de la API móvil: sin campos personales.

**Request (query params):**
```
latitud: BigDecimal        // obligatorio, -90 a 90
longitud: BigDecimal       // obligatorio, -180 a 180
radioKm: double            // obligatorio, > 0 — el radio de búsqueda que el usuario ajusta
estados: EstadoReporte[]   // opcional, repetible
page: int                  // opcional, default 0
size: int                  // opcional, default 20
```
No acepta `sort`: el orden siempre es por distancia ascendente, no es configurable.

**Response — 200 OK:**
```
{
  contenido: [
    {
      id, codigoSeguimiento, categoriaId, prioridad, estado,
      latitud, longitud,
      departamentoDetectado?, provinciaDetectado?, distritoDetectado?,
      flujoOrigen, multimediaConfirmada, requiereRevisionOperador,
      fechaCreacion, fechaActualizacion,
      distanciaKm: double,   // distancia real (Haversine) al punto buscado, calculada en cada consulta
      multimedia: [
        { id, tipo: "FOTO"|"VIDEO"|"AUDIO", claveS3, duracionSegundos?, tamanoBytes?, orden, urlDescarga }
      ]
    }
  ],
  pagina: int, tamano: int, totalElementos: long, totalPaginas: int
}
```
Mismo criterio que en `GET /api/mobile/reportes`: `multimedia` solo trae archivos `CONFIRMADA`, `urlDescarga` se genera al vuelo y expira a los 15 min por defecto.

**Casos:**
- **Ajustar el radio:** mismo `latitud`/`longitud`, cambiar solo `radioKm` (ej. de `5` a `10`) — un radio mayor nunca devuelve menos resultados que uno menor sobre el mismo centro.
- **Nada dentro del radio:** `200` con `contenido: []`, `totalElementos: 0` (no es un error).
- **`radioKm` ≤ 0:** `422`.
- **`latitud`/`longitud` fuera de rango:** `422`.
- **Falta `latitud`, `longitud` o `radioKm`:** `400` ("Falta el parámetro obligatorio '...'").
- **Alguno con formato inválido** (ej. `radioKm=abc`): `400`.
- **Con `estados`:** solo cuenta para el radio los reportes en alguno de esos estados.
- **Reporte sin evidencia confirmada:** `multimedia: []`.
- **Sin `X-App-Api-Key` o inválida:** `401`.

---

## POST /api/mobile/reportes

**Qué hace:** crea el reporte (paso 1 del flujo). Si no requiere multimedia, además intenta el matching geográfico automático en el mismo request y puede devolver el reporte ya `ASIGNADO`. Es **idempotente** por `claveIdempotencia`: reintentar con la misma clave nunca crea un segundo reporte.

**Request:**
```
{
  claveIdempotencia: UUID,             // generado por la app, reutilizado en reintentos
  categoriaId: Long,
  comentario?: String,
  latitud: BigDecimal,                 // -90 a 90
  longitud: BigDecimal,                // -180 a 180
  precisionMetros?: BigDecimal,        // precisión del GPS reportada por el dispositivo
  ubicacionAjustadaManualmente: boolean, // true si el usuario movió el pin a mano
  fechaCapturaUbicacion: Instant,      // momento real de la captura GPS (no el del envío)
  reportanteNombre: String,            // obligatorio
  reportanteApellido: String,          // obligatorio
  reportanteDocumentoIdentidad: String, // obligatorio
  reportanteTelefono?: String,         // opcional
  perjudicados?: [                     // lista en sí opcional
    {
      nombre: String,                  // obligatorio si se incluye el elemento
      apellido: String,                // obligatorio si se incluye el elemento
      documentoIdentidad: String,      // obligatorio si se incluye el elemento
      telefonoContacto?: String,       // opcional
      relacionConIncidente?: String,   // opcional (víctima directa, testigo, familiar, etc.)
      aceptaSerContactado: boolean
    }
  ]
}
```

**Response — 201 Created:**
```
{
  reporteId: Long,
  codigoSeguimiento: String,           // código corto y único
  estado: "PENDIENTE" | "ASIGNADO",    // ASIGNADO si matcheó en el acto; PENDIENTE si no
  requiereRevisionOperador: boolean,   // true = GPS impreciso y sin ajuste manual, no matcheó a propósito
  requiereMultimedia: boolean,         // heredado de la categoría elegida
  puntoAtencionAsignado?: {            // solo presente junto con estado: "ASIGNADO" — confirmado 2026-08-12
    id: Long,
    tipo: String,                     // "COMISARIA" confirmado; otros valores posibles sin confirmar
    nombre: String,
    latitud: Double,
    longitud: Double
  }
}
```

**Casos:**
- **Éxito, matching inmediato:** categoría sin multimedia obligatoria + ubicación confiable + punto de atención cubriendo la zona → `201` con `estado: "ASIGNADO"` y `puntoAtencionAsignado` poblado con el punto real que matcheó.
- **Éxito, queda pendiente:** categoría `requiereMultimedia = true` → `201` con `estado: "PENDIENTE"`, no matchea hasta confirmar archivos (paso 3).
- **GPS impreciso sin ajuste manual:** si `precisionMetros` supera el umbral configurado (orientativamente >100 m) y `ubicacionAjustadaManualmente = false` → `201` igual, pero `requiereRevisionOperador: true` y **no** se ejecuta el matching automático (un operador debe revisarlo y reasignar manualmente desde el panel).
- **Reintento con la misma `claveIdempotencia`:** `201` de nuevo, devuelve el **mismo** `reporteId`/`codigoSeguimiento` que la primera vez — no duplica el reporte. Tratar este `201` igual que el original.
- **Fuera de cobertura:** si ningún punto de atención cubre la zona (ni por polígono ni por el radio de fallback configurado), igual se crea el reporte (`201`), pero queda `PENDIENTE` sin punto asignado hasta que un superadmin lo gestione manualmente.
- **Falta un campo obligatorio** (`claveIdempotencia`, `categoriaId`, `latitud`, `longitud`, `fechaCapturaUbicacion`, `reportanteNombre`, `reportanteApellido`, `reportanteDocumentoIdentidad`, o algún campo obligatorio dentro de un perjudicado incluido): `400`, con un mensaje por campo en `detalles`.
- **Latitud/longitud fuera de rango:** `400`.
- **`categoriaId` no existe:** `404` (no `422`, a pesar de ser un error de referencia — así responde el backend real).
- **API key faltante/inválida:** `401`.

---

## POST /api/mobile/reportes/{reporteId}/multimedia/urls

**Qué hace:** paso 2, solo si el reporte lleva evidencia. Declara los archivos que se van a subir y devuelve una URL pre-firmada de S3 por cada uno, para que la app suba el binario **directo al bucket**, sin pasar por el backend.

**Request:**
```
{
  archivos: [
    {
      tipo: "FOTO" | "VIDEO" | "AUDIO",
      mimeType: String,               // debe empezar con "image/", "video/" o "audio/" según tipo
      tamanoBytes: long,               // > 0 y ≤ límite configurado (100 MB por defecto)
      duracionSegundos?: Integer,      // aplica a audio/video
      orden: int,                      // ≥ 0, posición de presentación
      nombreArchivoOriginal?: String   // usado para armar la clave S3
    }
  ]
}
```

**Response — 200 OK:**
```
[
  { multimediaId: Long, claveS3: String, urlSubida: String, expira: Instant }
]
```
Una entrada por archivo declarado, en el mismo orden. `urlSubida` es una URL `PUT` pre-firmada; `expira` es cuándo deja de ser válida (`presigned-url-expiration-minutes`, 15 min por defecto). La app debe hacer `PUT` del binario directo a `urlSubida` (no al backend).

**Casos:**
- **Éxito:** un archivo declarado válido → una URL en la respuesta.
- **Varios archivos en un solo request:** se procesan todos; la respuesta trae una entrada por cada uno, en el mismo orden que se declararon.
- **Reintento con los mismos datos (mismo `reporteId` + `tipo` + `orden` + `nombreArchivoOriginal`, que determinan la misma `claveS3`):** `200` de nuevo, reutiliza la **misma fila** (`multimediaId` igual) en vez de crear un duplicado — pero la `urlSubida` que devuelve es una URL firmada nueva. Es el mecanismo para poder reintentar este paso ante una subida a S3 que falló a mitad de camino.
- **Tipo MIME no corresponde al `tipo` declarado** (ej. `tipo: "FOTO"` con `mimeType: "video/mp4"`) o vacío: `422`, no se genera ninguna URL para ese archivo.
- **`tamanoBytes` ≤ 0 o mayor al máximo permitido:** `422`.
- **Lista `archivos` vacía:** `400` (`@NotEmpty`).
- **`reporteId` no existe:** `404`.
- **API key faltante/inválida:** `401`.
