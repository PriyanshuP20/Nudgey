package com.littlebridge.nudgey.api.db

import com.littlebridge.nudgey.api.util.ApiTime
import org.postgresql.util.PGobject
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

fun Connection.jsonb(json: String): PGobject =
    PGobject().apply {
        type = "jsonb"
        value = json
    }

fun PreparedStatement.bind(vararg values: Any?): PreparedStatement {
    values.forEachIndexed { index, value ->
        val position = index + 1
        when (value) {
            null -> setObject(position, null)
            is UUID -> setObject(position, value)
            is OffsetDateTime -> setObject(position, value)
            is LocalDate -> setObject(position, value)
            is Int -> setInt(position, value)
            is Long -> setLong(position, value)
            is Boolean -> setBoolean(position, value)
            is String -> setString(position, value)
            is PGobject -> setObject(position, value)
            else -> error("Unsupported SQL parameter: ${value::class.qualifiedName}")
        }
    }
    return this
}

fun <T> PreparedStatement.queryList(map: (ResultSet) -> T): List<T> = use { statement ->
    statement.executeQuery().use { rs ->
        buildList {
            while (rs.next()) add(map(rs))
        }
    }
}

fun <T> PreparedStatement.queryOne(map: (ResultSet) -> T): T? = use { statement ->
    statement.executeQuery().use { rs ->
        if (rs.next()) map(rs) else null
    }
}

fun PreparedStatement.update(): Int = use { it.executeUpdate() }

fun ResultSet.uuid(column: String): UUID = getObject(column, UUID::class.java)

fun ResultSet.uuidOrNull(column: String): UUID? = getObject(column, UUID::class.java)

fun ResultSet.instant(column: String): java.time.Instant =
    getObject(column, OffsetDateTime::class.java).toInstant()

fun ResultSet.instantOrNull(column: String): java.time.Instant? =
    getObject(column, OffsetDateTime::class.java)?.toInstant()

fun ResultSet.epochMillis(column: String): Long = ApiTime.epochMillis(getObject(column, OffsetDateTime::class.java))

fun ResultSet.epochMillisOrNull(column: String): Long? =
    getObject(column, OffsetDateTime::class.java)?.let(ApiTime::epochMillis)

fun ResultSet.localDateOrNull(column: String): LocalDate? =
    getObject(column, LocalDate::class.java)

fun ResultSet.json(column: String): String = getString(column)

fun ResultSet.jsonOrNull(column: String): String? = getString(column)
