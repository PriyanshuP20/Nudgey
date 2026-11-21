package com.littlebridge.nudgey.core.data.backup

import com.littlebridge.nudgey.core.domain.backup.CsvBackupSession
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CsvBackupCodecTest {

    @Test
    fun `round trip preserves ids timestamps and reflection text`() {
        val original = CsvBackupSession(
            id = "session,1",
            durationMillis = 1_500_000,
            startedAtEpochMillis = 100,
            completedAtEpochMillis = 1_500_100,
            completedEpochDay = 20_756,
            acknowledged = true,
            intention = "Write \"one\" page\nand pause",
            energy = "STEADY",
            mood = "FOCUSED",
            tag = "creative",
        )
        val parsed = CsvBackupCodec.parse(CsvBackupCodec.encode(listOf(original)))
        assertEquals(emptyList(), parsed.issues)
        assertEquals(listOf(original), parsed.rows)
    }

    @Test
    fun `invalid rows are reported and skipped`() {
        val csv = """
            schema_version,record_type,session_id,duration_ms,started_at_epoch_ms,completed_at_epoch_ms,completed_epoch_day,acknowledged,intention,energy,mood,tag
            1,focus_session,ok,60000,0,60000,100,1,,,,
            1,focus_session,bad,-1,0,60000,100,1,,,,
            1,focus_session,bad2,60000,0,100,100,1,,BOGUS,,
        """.trimIndent()
        val parsed = CsvBackupCodec.parse(csv)
        assertEquals(1, parsed.rows.size)
        assertEquals(2, parsed.invalid)
        assertEquals(2, parsed.issues.size)
        assertTrue(parsed.issues.all { it.message.isNotBlank() })
    }

    @Test
    fun `unknown header is rejected`() {
        val parsed = CsvBackupCodec.parse("id,value\n1,2")
        assertEquals(0, parsed.rows.size)
        assertTrue(parsed.issues.single().message.contains("header"))
    }
}
