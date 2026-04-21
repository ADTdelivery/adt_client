package com.adt.adtclient.data.cache

import com.adt.adtclient.domain.model.Loan

/**
 * Simple in-memory cache for loan data.
 * Shows cached data immediately while the network refreshes in background.
 */
class LoanCache {
    private val cache = mutableMapOf<String, Loan>()

    fun save(plate: String, loan: Loan) {
        cache[plate.uppercase()] = loan
    }

    fun get(plate: String): Loan? = cache[plate.uppercase()]

    fun clear() {
        cache.clear()
    }
}
