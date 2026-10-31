package com.littlebridge.nudgey.api.db

import com.littlebridge.nudgey.api.config.AppConfig
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.flywaydb.core.Flyway
import org.slf4j.LoggerFactory
import java.sql.Connection

class Database(private val config: AppConfig) : AutoCloseable {
    private val log = LoggerFactory.getLogger(Database::class.java)
    private val dataSource: HikariDataSource? = if (config.databaseConfigured) {
        HikariDataSource(
            HikariConfig().apply {
                jdbcUrl = withSslIfNeeded(config.databaseUrl!!)
                username = config.databaseUser
                password = config.databasePassword
                maximumPoolSize = config.databaseMaxPoolSize
                minimumIdle = 1
                connectionTimeout = 10_000
                validationTimeout = 5_000
                idleTimeout = 60_000
                maxLifetime = 10 * 60_000
                poolName = "nudgey-api"
                isAutoCommit = true
            },
        )
    } else {
        null
    }

    @Volatile
    var schemaReady: Boolean = false
        private set

    val configured: Boolean get() = dataSource != null

    val operational: Boolean get() = configured && schemaReady

    fun requireOperational() {
        if (!operational) {
            com.littlebridge.nudgey.api.http.serviceUnavailable("Database is not configured or migrated")
        }
    }

    fun initialize() {
        val ds = dataSource ?: run {
            log.warn("DATABASE_URL is not set; /v1/readyz will report not_configured")
            return
        }
        try {
            val flyway = Flyway.configure()
                .dataSource(ds)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load()
            if (config.dbMigrateOnStart) {
                val result = flyway.migrate()
                log.info("Flyway migrated {} migration(s); schema now at {}", result.migrationsExecuted, result.targetSchemaVersion)
            } else {
                flyway.validate()
                log.info("Flyway validation passed")
            }
            schemaReady = true
        } catch (t: Throwable) {
            schemaReady = false
            log.error("Database migration/validation failed: {}", t.message)
        }
    }

    fun ping(): Boolean {
        val ds = dataSource ?: return false
        return try {
            ds.connection.use { connection ->
                connection.prepareStatement("SELECT 1").use { statement ->
                    statement.executeQuery().use { it.next() }
                }
            }
        } catch (t: Throwable) {
            log.warn("Database ping failed: {}", t.message)
            false
        }
    }

    fun ready(): Boolean = configured && schemaReady && ping()

    fun <T> withConnection(block: (Connection) -> T): T {
        val ds = dataSource ?: error("Database is not configured")
        return ds.connection.use(block)
    }

    fun <T> transaction(block: (Connection) -> T): T {
        val ds = dataSource ?: error("Database is not configured")
        return ds.connection.use { connection ->
            connection.autoCommit = false
            try {
                val result = block(connection)
                connection.commit()
                result
            } catch (t: Throwable) {
                runCatching { connection.rollback() }
                throw t
            } finally {
                runCatching { connection.autoCommit = true }
            }
        }
    }

    override fun close() {
        dataSource?.close()
    }

    private fun withSslIfNeeded(url: String): String {
        if (url.contains("sslmode=", ignoreCase = true)) return url
        if (url.contains("localhost") || url.contains("127.0.0.1")) return url
        return if (url.contains('?')) "$url&sslmode=require" else "$url?sslmode=require"
    }
}
