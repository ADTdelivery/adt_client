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
