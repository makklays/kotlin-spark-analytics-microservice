package com.techmatrix18.repository

import com.techmatrix18.model.FraudAlertDto
import com.techmatrix18.model.FraudAlertTable
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * FraudAlertRepository
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

class FraudAlertRepository {

    fun saveAlertSync(
        topicName: String,
        key: String?,
        card: String?,
        txAmount: BigDecimal?,
        txCurrency: String?,
        alertReason: String,
        payloadJson: String
    ) {
        transaction {
            FraudAlertTable.insert {
                it[topic] = topicName
                it[eventKey] = key
                it[cardNumber] = card
                it[amount] = txAmount
                it[currency] = txCurrency
                it[reason] = alertReason
                it[rawPayload] = payloadJson
                it[createdAt] = LocalDateTime.now()
            }
        }
    }

    suspend fun findLatest(limit: Int): List<FraudAlertDto> = newSuspendedTransaction {
        FraudAlertTable.selectAll()
            .orderBy(FraudAlertTable.id to SortOrder.DESC)
            .limit(limit)
            .map { row ->
                FraudAlertDto(
                    id = row[FraudAlertTable.id].value,
                    topic = row[FraudAlertTable.topic],
                    eventKey = row[FraudAlertTable.eventKey],
                    cardNumber = row[FraudAlertTable.cardNumber],
                    amount = row[FraudAlertTable.amount]?.toPlainString(),
                    currency = row[FraudAlertTable.currency],
                    reason = row[FraudAlertTable.reason],
                    rawPayload = row[FraudAlertTable.rawPayload],
                    createdAt = row[FraudAlertTable.createdAt].toString()
                )
            }
    }
}