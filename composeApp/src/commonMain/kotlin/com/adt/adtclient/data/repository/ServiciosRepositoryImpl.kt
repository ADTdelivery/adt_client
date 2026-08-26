package com.adt.adtclient.data.repository

import com.adt.adtclient.domain.model.CasoReal
import com.adt.adtclient.domain.model.Recomendacion
import com.adt.adtclient.domain.model.Servicio
import com.adt.adtclient.domain.model.TipoServicio
import com.adt.adtclient.domain.repository.ServiciosRepository

/**
 * TODO: reemplazar por una llamada real a backend (`GET /v1/beneficios` o
 * como se llame) cuando exista el endpoint — no hay uno hoy, "Beneficios" es
 * funcionalidad enteramente nueva (spec 3.13, sin contraparte previa en la
 * app). Mientras tanto, esta implementación expone los 3 servicios fijos que
 * pide la spec detrás de la MISMA interfaz `Result`-based que usaría una
 * implementación real (Ktor, mismo patrón que el resto de repositorios de
 * este proyecto) — reemplazar esto no toca ViewModel ni Composables, solo
 * este archivo.
 */
class ServiciosRepositoryImpl : ServiciosRepository {
    override suspend fun getServicios(): Result<List<Servicio>> = Result.success(SERVICIOS_SEED)
}

private val SERVICIOS_SEED = listOf(
    Servicio(
        id = "abogados",
        tipo = TipoServicio.ABOGADOS,
        nombre = "Abogados",
        descripcionCorta = "Papeletas, depósito y trámites vehiculares",
        descripcionLarga = "Asesoría legal especializada en trámites vehiculares: descargo de papeletas, retiro de vehículos en depósito y otros procedimientos administrativos frente a la municipalidad y la PNP.",
        imagenes = emptyList(),
        whatsappNumero = "51999111222",
        whatsappMensaje = "Hola, necesito ayuda con un trámite legal de mi vehículo (papeleta/depósito).",
        telefonoEmergencia = "51999111222",
        recomendaciones = listOf(
            Recomendacion("📸", "Guarda la papeleta", "Toma una foto legible de la papeleta apenas la recibas, antes de que se borre o se pierda."),
            Recomendacion("🕒", "No dejes pasar los plazos", "Los descargos y apelaciones tienen fecha límite — contáctanos apenas puedas."),
            Recomendacion("📄", "Ten tus documentos a la mano", "Tarjeta de propiedad, SOAT y tu DNI agilizan cualquier trámite.")
        ),
        casosReales = listOf(
            CasoReal("Jose Uriburu", "San Juan de Lurigancho", "Me ayudaron a descargar una papeleta mal impuesta en menos de una semana."),
            CasoReal("Rosa Quispe", "Comas", "Retiraron mi mototaxi del depósito sin que tenga que ir yo mismo a hacer la cola.")
        )
    ),
    Servicio(
        id = "grua",
        tipo = TipoServicio.GRUA,
        nombre = "Grúa 24 horas",
        descripcionCorta = "Para mototaxi y otros vehículos, cualquier hora",
        descripcionLarga = "Servicio de grúa disponible las 24 horas del día para mototaxis y otros vehículos — choques, fallas que impiden circular, o cualquier situación en la que necesites remolque.",
        badge = "24/7",
        imagenes = emptyList(),
        whatsappNumero = "51999333444",
        whatsappMensaje = "Hola, necesito una grúa para mi vehículo. Mi ubicación es:",
        telefonoEmergencia = "51999333444",
        recomendaciones = listOf(
            Recomendacion("📍", "Comparte tu ubicación", "Envía tu ubicación exacta por WhatsApp para que la grúa te encuentre rápido."),
            Recomendacion("🚧", "Ponte en un lugar seguro", "Aléjate de la vía si es posible, y activa las luces de emergencia."),
            Recomendacion("📄", "Ten la tarjeta de propiedad lista", "La grúa la va a pedir para confirmar que el vehículo es tuyo.")
        ),
        casosReales = listOf(
            CasoReal("Luis Fernández", "Ate", "Se me malogró el motor en plena avenida y llegaron en 20 minutos."),
            CasoReal("Marisol Torres", "Villa El Salvador", "Chocaron mi mototaxi de madrugada y la grúa llegó rapidísimo.")
        )
    ),
    Servicio(
        id = "auxilio_mecanico",
        tipo = TipoServicio.AUXILIO_MECANICO,
        nombre = "Auxilio mecánico",
        descripcionCorta = "Fallas mecánicas en ruta",
        descripcionLarga = "Asistencia mecánica a domicilio o en ruta para fallas comunes: batería descargada, llanta baja, problemas eléctricos y más — sin necesidad de remolcar el vehículo si el problema se puede resolver en el sitio.",
        imagenes = emptyList(),
        whatsappNumero = "51999555666",
        whatsappMensaje = "Hola, tengo una falla mecánica y necesito auxilio en ruta.",
        telefonoEmergencia = "51999555666",
        recomendaciones = listOf(
            Recomendacion("⚠️", "Identifica la falla", "Si sabes qué pasó (batería, llanta, ruido raro), cuéntanoslo — ayuda a mandar al técnico correcto."),
            Recomendacion("🛑", "No sigas forzando el motor", "Si escuchas ruidos raros o pierdes potencia, detente antes de que el daño sea mayor."),
            Recomendacion("📍", "Comparte tu ubicación", "Así el técnico llega directo, sin perder tiempo preguntando referencias.")
        ),
        casosReales = listOf(
            CasoReal("Pedro Ramírez", "Los Olivos", "Se me quedó la batería en medio de la ruta y me ayudaron a arrancar en el sitio."),
            CasoReal("Carmen Vega", "San Martín de Porres", "Una llanta baja a mitad de turno — el técnico llegó y la cambió ahí mismo.")
        )
    )
)
