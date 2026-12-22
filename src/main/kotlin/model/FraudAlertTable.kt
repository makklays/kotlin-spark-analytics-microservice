package com.techmatrix18.model

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.javatime.CurrentDateTime
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * FraudAlertTable
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

object FraudAlertTable : LongIdTable("fraud_alerts") {
    val topic = varchar("topic", 100)
    val eventKey = varchar("event_key", 128).nullable()
    val cardNumber = varchar("card_number", 64).nullable()
    val amount = decimal("amount", 19, 4).nullable()
    val currency = varchar("currency", 10).nullable()
    val reason = varchar("reason", 255)
    val rawPayload = text("raw_payload")
    val createdAt = datetime("created_at").defaultExpression(CurrentDateTime)
}

@Serializable
data class FraudAlertDto(
    val id: Long,
    val topic: String,
    val eventKey: String?,
    val cardNumber: String?,
    val amount: String?,
    val currency: String?,
    val reason: String,
    val rawPayload: String,
    val createdAt: String
)