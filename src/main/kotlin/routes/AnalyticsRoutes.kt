package com.techmatrix18.routes

import com.techmatrix18.service.AnalyticsService
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * UserRoutes
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

fun Route.analyticsRoutes(analyticsService: AnalyticsService) {
    route("/api/v1/analytics") {
        get("/alerts") {
            val limit = call.request.queryParameters["limit"]?.toIntOrNull()
            call.respond(analyticsService.getRecentAlerts(limit))
        }
    }
}