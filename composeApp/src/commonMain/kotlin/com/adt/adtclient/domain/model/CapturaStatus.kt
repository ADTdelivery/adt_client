package com.adt.adtclient.domain.model

data class CapturaStatus(
    val plate: String,
    val vehicleId: Int,
    val isInCaptura: Boolean,
    val currentCapture: CapturaRecord?,
    val previousCapturesCount: Int,
    val previousCaptures: List<CapturaRecord>
) {
    val totalCapturesCount: Int get() = previousCapturesCount + if (isInCaptura) 1 else 0
}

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
