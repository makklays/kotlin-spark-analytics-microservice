package com.techmatrix18.plugins

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.github.cdimascio.dotenv.dotenv
import io.ktor.server.application.*
import org.jetbrains.exposed.sql.Database
import org.flywaydb.core.Flyway

/**
 * Конфигурация подключения к базе данных с использованием HikariCP и Exposed.\
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

fun Application.configureExposed() {
    val dotenv = dotenv {
        directory = System.getProperty("user.dir")
        ignoreIfMissing = true
    }

    val dbConfig = environment.config.config("postgres")
    val resolvedUrl = dotenv["DB_JDBC_URL"]
        ?: System.getenv("DB_JDBC_URL")
        ?: "jdbc:postgresql://${dbConfig.property("host").getString()}:${dbConfig.property("port").getString()}/${dbConfig.property("name").getString()}"

    val dbPassword = dotenv["DB_PASSWORD"]
        ?: System.getenv("DB_PASSWORD")
        ?: dbConfig.propertyOrNull("password")?.getString()
        ?: ""

    println("DEBUG DB_PASSWORD length: ${dbPassword.length}, workDir: ${System.getProperty("user.dir")}")

    val hikariConfig = HikariConfig().apply {
        jdbcUrl = resolvedUrl
        driverClassName = "org.postgresql.Driver"
        username = dbConfig.property("user").getString()
        password = dbPassword
        maximumPoolSize = 10
        isAutoCommit = false
        transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        validate()
    }

    val dataSource = HikariDataSource(hikariConfig)

    // Запуск миграций Flyway при старте приложения
    val flyway = Flyway.configure()
        .dataSource(dataSource)
        .locations("classpath:db/migration")
        //.baselineOnMigrate(true) // Безопасно пропустит существующие таблицы, если истории ещё нет
        .load()
    flyway.migrate()

    Database.connect(dataSource)
}