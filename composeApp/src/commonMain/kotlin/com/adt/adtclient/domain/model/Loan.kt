package com.adt.adtclient.domain.model

data class Loan(
    val id: String,
    val referenceNo: String,
    val state: String,
    val customer: Customer,
    val totalDebt: Double,
    val paidAmount: Double,
    val pendingAmount: Double,
    val paidPercentage: Double,
    val currency: String,
    val installments: List<Installment>,
    val paymentAccounts: List<PaymentAccount>,
    val contacts: List<Contact>,
    val plate: String = "",
    val paymentType: String = "",
    val cuotaTotal: Int = 0,
    val cuotasPagadas: Int = 0,
    val cuotasRetrasadas: Int = 0,
    val montoCuotasRetrasadas: Double = 0.0,
    val montoCuotaPendiente: Double = 0.0,
    val totalPendienteCobrar: Double = 0.0,
    val unreadCount: Int = 0
)

data class Customer(
    val id: String,
    val fullName: String,
    val phone: String,
    val address: String,
    val nationality: String,
    val maritalStatus: MaritalStatus
)

data class Installment(
    val number: Int,
    val name: String,
    val dueDate: String,
    val amount: Double,
    val status: InstallmentStatus,
    val paidAt: String?,
    val lateFee: Double,
    val lateFeeStatus: LateFeeStatus,
    // Optional voucher info (if backend provides a URL to a previously uploaded voucher)
    val voucherUrl: String? = null,
    val voucherUrlExpiresAt: String? = null,
    val totalConMora: Double = 0.0
)

data class PaymentAccount(
    val id: String,
    val name: String,
    val iconUrl: String,
    val accountNumber: String
)

data class Contact(
    val id: String,
    val name: String,
    val phone: String,
    val role: ContactRole
)

enum class InstallmentStatus { PAID, PENDING, OVERDUE, DEFERRED }
enum class LateFeeStatus { NONE, PENDING, PAID, WAIVED }
enum class MaritalStatus { SINGLE, MARRIED, DIVORCED, WIDOWED }
enum class ContactRole { SUPPORT, COLLECTIONS, EMERGENCY }

// Domain extensions
val Loan.overdueCount: Int get() = installments.count { it.status == InstallmentStatus.OVERDUE }
val Loan.isFullyPaid: Boolean get() = paidPercentage >= 100.0
val Loan.overdueInstallments: List<Installment> get() = installments.filter { it.status == InstallmentStatus.OVERDUE }
