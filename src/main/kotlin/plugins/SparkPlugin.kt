package com.techmatrix18.plugins

import com.techmatrix18.model.FraudAlertTable
import io.ktor.server.application.*
import org.apache.spark.sql.Dataset
import org.apache.spark.sql.Row
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions.col
import org.apache.spark.sql.streaming.StreamingQuery
import org.apache.spark.sql.streaming.Trigger
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import kotlin.concurrent.thread

/**
 * Spark
 *
 * @author Alexander Kuziv <makklays@gmail.com>
 * @company TechMatrix18
 * @version 0.0.1
 * @since 22.12.2026
 */

fun Application.configureSpark() {
    val kafkaConfig = environment.config.config("kafka")
    val bootstrapServers = System.getenv("KAFKA_BOOTSTRAP_SERVERS")
        ?: "${kafkaConfig.property("host").getString()}:${kafkaConfig.property("port").getString()}"

    val topicsConfig = kafkaConfig.config("topics")
    val sparkConfig = environment.config.config("spark")
    val topics = listOf(
        topicsConfig.property("transactions").getString(),
        topicsConfig.property("currencyUpdates").getString(),
        topicsConfig.property("cardEvents").getString()
    ).joinToString(",")

    val sparkMaster = sparkConfig.property("master").getString()
    val lakehousePath = sparkConfig.property("lakehousePath").getString()

    var streamingQuery: StreamingQuery? = null
    var sparkSession: SparkSession? = null

    thread(name = "spark-streaming-worker", isDaemon = true) {
        try {
            val spark = SparkSession.builder()
                .appName("SparkAnalyticsMicroservice")
                .master(sparkMaster)
                .config("spark.sql.shuffle.partitions", "2")
                .getOrCreate()
            sparkSession = spark
            spark.sparkContext().setLogLevel("WARN")

            val kafkaStream = spark.readStream()
                .format("kafka")
                .option("kafka.bootstrap.servers", bootstrapServers)
                .option("subscribe", topics)
                .option("startingOffsets", "latest")
                .option("failOnDataLoss", "false")
                .load()

            val eventsDf = kafkaStream.select(
                col("topic"),
                col("key").cast("string").alias("event_key"),
                col("value").cast("string").alias("payload"),
                col("timestamp").alias("event_time")
            )

            streamingQuery = eventsDf.writeStream()
                .trigger(Trigger.ProcessingTime("5 seconds"))
                .foreachBatch { batchDf: Dataset<Row>, batchId: Long ->
                    if (!batchDf.isEmpty) {
                        // 1. Сохраняем события в Parquet Data Lake
                        batchDf.write()
                            .mode("append")
                            .partitionBy("topic")
                            .parquet("$lakehousePath/raw_events")

                        // 2. Пишем события в PostgreSQL через Exposed
                        val rows = batchDf.collectAsList()
                        transaction {
                            for (row in rows) {
                                FraudAlertTable.insert {
                                    it[topic] = row.getAs<String>("topic") ?: "unknown"
                                    it[eventKey] = row.getAs<String>("event_key")
                                    it[reason] = "Ingested in Spark batch #$batchId"
                                    it[rawPayload] = row.getAs<String>("payload") ?: "{}"
                                    it[createdAt] = LocalDateTime.now()
                                }
                            }
                        }
                        log.info("Spark batch #$batchId: saved ${rows.size} events")
                    }
                }
                .option("checkpointLocation", "$lakehousePath/checkpoints/kafka_ingest")
                .start()

            streamingQuery?.awaitTermination()
        } catch (e: Exception) {
            log.error("Spark streaming error: ${e.message}", e)
        }
    }

    // Корректное завершение Spark при остановке Ktor
    environment.monitor.subscribe(ApplicationStopped) {
        streamingQuery?.stop()
        sparkSession?.stop()
    }
}

