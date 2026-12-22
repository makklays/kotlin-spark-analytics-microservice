plugins {
    kotlin("jvm") version "1.9.24"
    kotlin("plugin.serialization") version "1.9.24"
    application
}

group = "com.techmatrix18"
version = "0.0.1"

repositories {
    mavenCentral()
}

val ktorVersion = "2.3.12"
val exposedVersion = "0.52.0"
val sparkVersion = "4.3.0"

dependencies {
    // 1. Ktor Server (Netty + JSON Serialization)
    implementation("io.ktor:ktor-server-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-netty-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")

    // 2. JetBrains Exposed + PostgreSQL + HikariCP + Flyway
    implementation("org.jetbrains.exposed:exposed-core:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-dao:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-jdbc:$exposedVersion")
    implementation("org.jetbrains.exposed:exposed-java-time:$exposedVersion")
    implementation("org.postgresql:postgresql:42.7.4")
    implementation("com.zaxxer:HikariCP:6.2.1")
    implementation("org.flywaydb:flyway-core:10.20.1")
    implementation("org.flywaydb:flyway-database-postgresql:10.20.1")

    // 3. Apache Spark 4.3.0 + Kafka Connector (Scala 2.13)
    implementation("org.apache.spark:spark-sql_2.13:$sparkVersion")
    implementation("org.apache.spark:spark-sql-kafka-0-10_2.13:$sparkVersion")

    // Логирование
    implementation("ch.qos.logback:logback-classic:1.5.12")

    // .env
    implementation("io.github.cdimascio:dotenv-kotlin:6.4.2")

    // for application.yml
    implementation("io.ktor:ktor-server-config-yaml-jvm:$ktorVersion")

    // status pages
    implementation("io.github.cdimascio:dotenv-kotlin:6.4.1")
    implementation("io.ktor:ktor-server-status-pages-jvm:$ktorVersion")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

application {
    mainClass.set("com.techmatrix18.MainKt")
}

