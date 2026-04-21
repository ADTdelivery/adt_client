package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.Loan

interface LoanRepository {
    suspend fun getLoanByPlate(plate: String): Result<Loan>
    suspend fun getCachedLoan(plate: String): Loan?
}
