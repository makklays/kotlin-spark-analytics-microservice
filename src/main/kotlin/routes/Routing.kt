package com.techmatrix18.routes

import com.techmatrix18.repository.FraudAlertRepository
import com.techmatrix18.service.AnalyticsService
import io.github.cdimascio.dotenv.dotenv
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.transactions.TransactionManager
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

/**
 * Routing
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

fun Application.configureRouting() {

    val dotenv = dotenv {
        directory = System.getProperty("user.dir")
        ignoreIfMissing = true
    }

    val fraudAlertRepository = FraudAlertRepository()

    val analyticsService = AnalyticsService(fraudAlertRepository)

    routing {
        get("/health") {
            val dbStatus = try {
                newSuspendedTransaction {
                    TransactionManager.current().exec("SELECT 1")
                }
                "UP"
            } catch (e: Exception) {
                "DOWN: ${e.message}"
            }

            val isUp = dbStatus == "UP"
            val httpStatus = if (isUp) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable

            call.respond(
                httpStatus,
                mapOf(
                    "status" to if (isUp) "UP" else "DEGRADED",
                    "database" to dbStatus
                )
            )
        }

        analyticsRoutes(analyticsService)
    }
}