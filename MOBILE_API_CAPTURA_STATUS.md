# Mobile API - Estado de Captura de Vehículo

Este documento describe el servicio:

- `GET /v1/vehicles/captura-status`

Pensado para el full screen de alerta que muestra si el vehículo está
actualmente en captura (con los motivos) y cuántas capturas anteriores tuvo.

> Backend: `adt_comercial/controllers/mobile_api.py` → `get_vehicle_captura_status`.
> Requiere que el módulo `adt_captura` esté instalado (si no, el backend
> responde `503 CAPTURA_MODULE_NOT_AVAILABLE`).

## Autenticación

Todos los servicios requieren header:

```http
Authorization: Bearer <token>
```

---

## 1) Consultar estado de captura por placa

**Endpoint**

```http
GET /v1/vehicles/captura-status
```

### Query params

- `plate` (string, requerido) — placa del vehículo, ej. `ABC-123`.

### Ejemplo Request

```http
GET /v1/vehicles/captura-status?plate=ABC-123
Authorization: Bearer <token>
```

No lleva body (es un `GET`).

### Response 200 (OK) — vehículo actualmente en captura

```json
{
  "success": true,
  "statusCode": 200,
  "message": "OK",
  "data": {
    "plate": "ABC-123",
    "vehicleId": 12,
    "isInCaptura": true,
    "currentCapture": {
      "id": 5,
      "reference": "CAP-00005",
      "captureType": "INMEDIATA",
      "captureTypeLabel": "Inmediata",
      "state": "CAPTURADO",
      "stateLabel": "Capturado",
      "capturedAt": "2026-07-01T10:00:00Z",
      "motoRecogida": false,
      "commitmentDate": null,
      "intervencionMonto": 50.0,
      "paymentState": "PENDIENTE",
      "reasons": [
        "Cliente ausente en domicilio",
        "Comentario adicional del capturador"
      ]
    },
    "previousCapturesCount": 3,
    "previousCaptures": [
      {
        "id": 3,
        "reference": "CAP-00003",
        "captureType": "COMPROMISO",
        "captureTypeLabel": "Compromiso de Pago",
        "state": "LIBERADO",
        "stateLabel": "Liberado",
        "capturedAt": "2026-05-10T09:15:00Z",
        "motoRecogida": true,
        "commitmentDate": "2026-05-20",
        "intervencionMonto": 50.0,
        "paymentState": "PAGADO",
        "reasons": []
      }
    ]
  },
  "meta": {
    "timestamp": "2026-07-09T04:00:00Z",
    "requestId": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
  }
}
```

### Response 200 (OK) — vehículo sin captura activa ni historial

```json
{
  "success": true,
  "statusCode": 200,
  "message": "OK",
  "data": {
    "plate": "ABC-123",
    "vehicleId": 12,
    "isInCaptura": false,
    "currentCapture": null,
    "previousCapturesCount": 0,
    "previousCaptures": []
  },
  "meta": {
    "timestamp": "2026-07-09T04:00:00Z",
    "requestId": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
  }
}
```

### Campos de `currentCapture` / cada item de `previousCaptures`

| Campo               | Tipo             | Descripción                                                                 |
|---------------------|------------------|-------------------------------------------------------------------------------|
| `id`                | int              | ID interno del registro de captura.                                          |
| `reference`         | string \| null   | Número de secuencia, ej. `CAP-00005`.                                        |
| `captureType`       | string enum      | `INMEDIATA` \| `COMPROMISO`.                                                  |
| `captureTypeLabel`  | string           | Etiqueta legible en español.                                                  |
| `state`             | string enum      | `CAPTURADO` \| `LIBERADO` \| `DISOLUCION_CONTRATO` \| `CANCELADO` \| `RECOLOCADA`. |
| `stateLabel`        | string           | Etiqueta legible en español.                                                  |
| `capturedAt`        | string ISO-8601  | Fecha/hora en que se creó el registro de captura.                            |
| `motoRecogida`      | boolean          | Si la moto fue recogida al momento de la captura.                            |
| `commitmentDate`    | string \| null   | Formato `YYYY-MM-DD`. Solo presente si `captureType = COMPROMISO`.           |
| `intervencionMonto` | number           | Monto de la intervención (S/).                                               |
| `paymentState`      | string enum      | `PENDIENTE` \| `PAGADO`.                                                      |
| `reasons`           | string[]         | Motivos combinados (motivo de no recogida, comentarios, motivo de disolución, observaciones). Puede venir vacío. |

### Errores comunes

- `401 TOKEN_MISSING|TOKEN_INVALID|TOKEN_EXPIRED`
- `422 VALIDATION_ERROR` — falta `plate` o formato inválido (ej. esperado `ABC-123`)
- `404 PLATE_NOT_FOUND` — no existe un vehículo con esa placa
- `503 CAPTURA_MODULE_NOT_AVAILABLE` — el módulo `adt_captura` no está instalado en el backend
- `500 INTERNAL_ERROR`

Ejemplo de error:

```json
{
  "success": false,
  "statusCode": 404,
  "error": {
    "code": "PLATE_NOT_FOUND",
    "message": "No existe préstamo activo para la placa indicada."
  },
  "meta": {
    "timestamp": "2026-07-09T04:00:00Z",
    "requestId": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
  }
}
```

---

## 2) Implementación en el cliente (Kotlin Multiplatform / Compose)

Los snippets siguen exactamente el patrón ya usado en el proyecto para
`/v1/documents` (`DocumentDto.kt`, `ApiService.getDocuments`, etc.).

### 2.1 `NetworkConstants.kt`

Agregar la constante del endpoint junto a las demás:

```kotlin
// composeApp/src/commonMain/kotlin/com/adt/adtclient/core/network/NetworkConstants.kt
const val VEHICLE_CAPTURA_STATUS = "v1/vehicles/captura-status"
```

### 2.2 DTOs — `CapturaStatusDto.kt`

```kotlin
// composeApp/src/commonMain/kotlin/com/adt/adtclient/data/dto/CapturaStatusDto.kt
package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.CapturaRecord
import com.adt.adtclient.domain.model.CapturaState
import com.adt.adtclient.domain.model.CapturaStatus
import com.adt.adtclient.domain.model.CapturaType
import com.adt.adtclient.domain.model.PaymentState
import kotlinx.serialization.Serializable

@Serializable
data class CapturaStatusResponseDto(
    val plate: String = "",
    val vehicleId: Int = 0,
    val isInCaptura: Boolean = false,
    val currentCapture: CapturaRecordDto? = null,
    val previousCapturesCount: Int = 0,
    val previousCaptures: List<CapturaRecordDto> = emptyList()
)

@Serializable
data class CapturaRecordDto(
    val id: Int = 0,
    val reference: String? = null,
    val captureType: String = "",
    val captureTypeLabel: String = "",
    val state: String = "",
    val stateLabel: String = "",
    val capturedAt: String = "",
    val motoRecogida: Boolean = false,
    val commitmentDate: String? = null,
    val intervencionMonto: Double = 0.0,
    val paymentState: String = "",
    val reasons: List<String> = emptyList()
)

fun CapturaStatusResponseDto.toDomain() = CapturaStatus(
    plate = plate,
    vehicleId = vehicleId,
    isInCaptura = isInCaptura,
    currentCapture = currentCapture?.toDomain(),
    previousCapturesCount = previousCapturesCount,
    previousCaptures = previousCaptures.map { it.toDomain() }
)

fun CapturaRecordDto.toDomain() = CapturaRecord(
    id = id,
    reference = reference,
    captureType = try { CapturaType.valueOf(captureType) } catch (_: Exception) { CapturaType.INMEDIATA },
    captureTypeLabel = captureTypeLabel,
    state = try { CapturaState.valueOf(state) } catch (_: Exception) { CapturaState.CAPTURADO },
    stateLabel = stateLabel,
    capturedAt = capturedAt,
    motoRecogida = motoRecogida,
    commitmentDate = commitmentDate,
    intervencionMonto = intervencionMonto,
    paymentState = try { PaymentState.valueOf(paymentState) } catch (_: Exception) { PaymentState.PENDIENTE },
    reasons = reasons
)
```

### 2.3 Modelo de dominio — `CapturaStatus.kt`

```kotlin
// composeApp/src/commonMain/kotlin/com/adt/adtclient/domain/model/CapturaStatus.kt
package com.adt.adtclient.domain.model

data class CapturaStatus(
    val plate: String,
    val vehicleId: Int,
    val isInCaptura: Boolean,
    val currentCapture: CapturaRecord?,
    val previousCapturesCount: Int,
    val previousCaptures: List<CapturaRecord>
)

data class CapturaRecord(
    val id: Int,
    val reference: String?,
    val captureType: CapturaType,
    val captureTypeLabel: String,
    val state: CapturaState,
    val stateLabel: String,
    val capturedAt: String,
    val motoRecogida: Boolean,
    val commitmentDate: String?,
    val intervencionMonto: Double,
    val paymentState: PaymentState,
    val reasons: List<String>
)

enum class CapturaType { INMEDIATA, COMPROMISO }

enum class CapturaState { CAPTURADO, LIBERADO, DISOLUCION_CONTRATO, CANCELADO, RECOLOCADA }

enum class PaymentState { PENDIENTE, PAGADO }
```

### 2.4 `ApiService.kt`

Agregar el método junto a `getDocuments` / `getLoanByPlate`:

```kotlin
suspend fun getVehicleCapturaStatus(plate: String): ApiResponse<CapturaStatusResponseDto> {
    return httpClient.get(NetworkConstants.VEHICLE_CAPTURA_STATUS) {
        parameter("plate", plate)
    }.body()
}
```

### 2.5 Repository — interfaz + implementación

```kotlin
// domain/repository/CapturaStatusRepository.kt
package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.CapturaStatus

interface CapturaStatusRepository {
    suspend fun getCapturaStatus(plate: String): Result<CapturaStatus>
}
```

```kotlin
// data/repository/CapturaStatusRepositoryImpl.kt
package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.CapturaStatus
import com.adt.adtclient.domain.repository.CapturaStatusRepository

class CapturaStatusRepositoryImpl(
    private val apiService: ApiService
) : CapturaStatusRepository {

    override suspend fun getCapturaStatus(plate: String): Result<CapturaStatus> = runCatching {
        val response = apiService.getVehicleCapturaStatus(plate)
        if (response.success) {
            response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Respuesta vacía")
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }
}
```

Registrar el binding en `Modules.kt` (DI) igual que `DocumentRepository`:

```kotlin
single<CapturaStatusRepository> { CapturaStatusRepositoryImpl(get()) }
```

### 2.6 Uso típico en un ViewModel

```kotlin
class CapturaStatusViewModel(
    private val repository: CapturaStatusRepository
) : ViewModel() {

    fun loadCapturaStatus(plate: String) {
        viewModelScope.launch {
            repository.getCapturaStatus(plate)
                .onSuccess { status ->
                    // status.isInCaptura, status.currentCapture, status.previousCapturesCount, ...
                }
                .onFailure { error ->
                    // mostrar error (ApiException.code / message)
                }
        }
    }
}
```

Con `status.isInCaptura` decides si mostrar el full screen de alerta;
`status.currentCapture?.reasons` para el listado de motivos, y
`status.previousCapturesCount` para el contador de capturas anteriores.
