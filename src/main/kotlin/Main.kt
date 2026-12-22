package com.techmatrix18

import com.techmatrix18.plugins.configureExposed
import com.techmatrix18.plugins.configureSerialization
import com.techmatrix18.plugins.configureSpark
import com.techmatrix18.plugins.configureStatusPages
import com.techmatrix18.routes.configureRouting
import io.ktor.server.application.*
import io.ktor.server.netty.*

/**
 * Spark Analytics Microservice
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

fun main(args: Array<String>): Unit = EngineMain.main(args)

fun Application.module() {
    configureSerialization()
    configureExposed()
    configureSpark()
    configureRouting()
    configureStatusPages()
}

