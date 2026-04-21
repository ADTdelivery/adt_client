package com.adt.adtclient

import com.adt.adtclient.domain.model.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Sprint 02 — domain/loan/LoanTest.kt
 */
class LoanTest {

    private fun makeLoan(
        paidPercentage: Double = 40.0,
        installments: List<Installment> = emptyList()
    ) = Loan(
        id = "L001",
        referenceNo = "CC00001",
        state = "en_curso",
        customer = Customer("C1", "Juan", "999", "Av 1", "PE", MaritalStatus.SINGLE),
        totalDebt = 15000.0,
        paidAmount = 6000.0,
        pendingAmount = 9000.0,
        paidPercentage = paidPercentage,
        currency = "PEN",
        installments = installments,
        paymentAccounts = emptyList(),
        contacts = emptyList()
    )

    private fun makeInstallment(status: InstallmentStatus) = Installment(
        number = 1, name = "Cuota 1", dueDate = "2025-01-15", amount = 1000.0,
        status = status, paidAt = null, lateFee = 0.0, lateFeeStatus = LateFeeStatus.NONE
    )

    @Test
    fun paidPercentage_100_means_loan_is_fully_settled() {
        val loan = makeLoan(paidPercentage = 100.0)
        assertTrue(loan.isFullyPaid)
    }

    @Test
    fun paidPercentage_40_is_not_fully_settled() {
        val loan = makeLoan(paidPercentage = 40.0)
        assertFalse(loan.isFullyPaid)
    }

    @Test
    fun overdueCount_counts_only_OVERDUE_installments() {
        val loan = makeLoan(installments = listOf(
            makeInstallment(InstallmentStatus.PAID),
            makeInstallment(InstallmentStatus.OVERDUE),
            makeInstallment(InstallmentStatus.OVERDUE),
            makeInstallment(InstallmentStatus.PENDING)
        ))
        assertEquals(2, loan.overdueCount)
    }

    @Test
    fun loan_with_all_PAID_installments_has_no_overdue() {
        val loan = makeLoan(installments = listOf(
            makeInstallment(InstallmentStatus.PAID),
            makeInstallment(InstallmentStatus.PAID),
            makeInstallment(InstallmentStatus.PAID)
        ))
        assertEquals(0, loan.overdueCount)
    }

    @Test
    fun overdueInstallments_filters_correctly() {
        val overdue1 = makeInstallment(InstallmentStatus.OVERDUE)
        val loan = makeLoan(installments = listOf(
            makeInstallment(InstallmentStatus.PAID),
            overdue1,
            makeInstallment(InstallmentStatus.PENDING)
        ))
        assertEquals(1, loan.overdueInstallments.size)
        assertEquals(InstallmentStatus.OVERDUE, loan.overdueInstallments.first().status)
    }
}
