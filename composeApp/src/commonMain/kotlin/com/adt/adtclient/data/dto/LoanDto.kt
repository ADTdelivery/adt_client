package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.*
import kotlinx.serialization.Serializable

/**
 * Top-level DTO matching the API response "data" field:
 * { customer, loan, paymentAccounts, contacts }
 */
@Serializable
data class LoanResponseDto(
    val customer: CustomerDto = CustomerDto(),
    val loan: LoanDetailDto = LoanDetailDto(),
    val paymentAccounts: List<PaymentAccountDto> = emptyList(),
    val contacts: List<ContactDto> = emptyList(),
    val unreadCount: Int = 0
)

@Serializable
data class LoanDetailDto(
    val id: String = "",
    val referenceNo: String = "",
    val state: String = "",
    val totalDebt: Double = 0.0,
    val paidAmount: Double = 0.0,
    val pendingAmount: Double = 0.0,
    val paidPercentage: Double = 0.0,
    val currency: String = "PEN",
    val plate: String = "",
    val paymentType: String = "",
    val cuotaTotal: Int = 0,
    val cuotasPagadas: Int = 0,
    val cuotasRetrasadas: Int = 0,
    val montoCuotasRetrasadas: Double = 0.0,
    val montoCuotaPendiente: Double = 0.0,
    val totalPendienteCobrar: Double = 0.0,
    val installments: List<InstallmentDto> = emptyList()
)

@Serializable
data class CustomerDto(
    val id: String = "",
    val fullName: String = "",
    val phone: String? = null,
    val address: String = "",
    val nationality: String = "",
    val maritalStatus: String = "SINGLE"
)

@Serializable
data class InstallmentDto(
    val number: Int = 0,
    val name: String = "",
    val dueDate: String = "",
    val amount: Double = 0.0,
    val status: String = "PENDING",
    val paidAt: String? = null,
    val lateFee: Double = 0.0,
    val lateFeeStatus: String = "NONE",
    val voucherUrl: String? = null,
    val voucherUrlExpiresAt: String? = null,
    val totalConMora: Double = 0.0
)

@Serializable
data class PaymentAccountDto(
    val id: String = "",
    val name: String = "",
    val iconUrl: String = "",
    val accountNumber: String = ""
)

@Serializable
data class ContactDto(
    val id: String = "",
    val name: String = "",
    val phone: String? = null,
    val role: String = "SUPPORT"
)

fun LoanResponseDto.toDomain() = Loan(
    id = loan.id,
    referenceNo = loan.referenceNo,
    state = loan.state,
    customer = customer.toDomain(),
    totalDebt = loan.totalDebt,
    paidAmount = loan.paidAmount,
    pendingAmount = loan.pendingAmount,
    paidPercentage = loan.paidPercentage,
    currency = loan.currency,
    installments = loan.installments.map { it.toDomain() },
    paymentAccounts = paymentAccounts.map { it.toDomain() },
    contacts = contacts.map { it.toDomain() },
    plate = loan.plate,
    paymentType = loan.paymentType,
    cuotaTotal = loan.cuotaTotal,
    cuotasPagadas = loan.cuotasPagadas,
    cuotasRetrasadas = loan.cuotasRetrasadas,
    montoCuotasRetrasadas = loan.montoCuotasRetrasadas,
    montoCuotaPendiente = loan.montoCuotaPendiente,
    totalPendienteCobrar = loan.totalPendienteCobrar,
    unreadCount = unreadCount
)

fun CustomerDto.toDomain() = Customer(
    id = id,
    fullName = fullName,
    phone = phone ?: "",
    address = address,
    nationality = nationality,
    maritalStatus = try { MaritalStatus.valueOf(maritalStatus) } catch (_: Exception) { MaritalStatus.SINGLE }
)

fun InstallmentDto.toDomain() = Installment(
    number = number,
    name = name,
    dueDate = dueDate,
    amount = amount,
    status = try { InstallmentStatus.valueOf(status) } catch (_: Exception) { InstallmentStatus.PENDING },
    paidAt = paidAt,
    lateFee = lateFee,
    lateFeeStatus = try { LateFeeStatus.valueOf(lateFeeStatus) } catch (_: Exception) { LateFeeStatus.NONE },
    voucherUrl = voucherUrl,
    voucherUrlExpiresAt = voucherUrlExpiresAt,
    totalConMora = totalConMora
)

fun PaymentAccountDto.toDomain() = PaymentAccount(
    id = id,
    name = name,
    iconUrl = iconUrl,
    accountNumber = accountNumber
)

fun ContactDto.toDomain() = Contact(
    id = id,
    name = name,
    phone = phone ?: "",
    role = try { ContactRole.valueOf(role) } catch (_: Exception) { ContactRole.SUPPORT }
)
