package com.techmatrix18.service

import com.techmatrix18.model.FraudAlertDto
import com.techmatrix18.repository.FraudAlertRepository

/**
 * AnalyticsService
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

class AnalyticsService(
    private val repository: FraudAlertRepository = FraudAlertRepository()
) {
    suspend fun getRecentAlerts(limit: Int?): List<FraudAlertDto> {
        val safeLimit = (limit ?: 50).coerceIn(1, 500)
        return repository.findLatest(safeLimit)
    }
}