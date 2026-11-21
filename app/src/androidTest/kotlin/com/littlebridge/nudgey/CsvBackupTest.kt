package com.littlebridge.nudgey

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class CsvBackupTest {

    private fun csv(): String {
        val id = "e2e-${System.nanoTime()}"
        return """
            schema_version,record_type,session_id,duration_ms,started_at_epoch_ms,completed_at_epoch_ms,completed_epoch_day,acknowledged,intention,energy,mood,tag
            1,focus_session,$id-a,900000,1000,901000,20756,0,Write the journal,STEADY,FOCUSED,creative
            1,focus_session,$id-b,1500000,2000,1502000,20755,1,Plan the week,,,
        """.trimIndent().also { sessionA = "$id-a"; sessionB = "$id-b" }
    }

    private var sessionA: String = ""
    private var sessionB: String = ""

    @Test
    fun csvPreviewImportIsIdempotentAndRestoresReflections() = runBlocking {
        val koin = GlobalContext.get()
        val userData = koin.get<UserDataManager>()
        val focus = koin.get<FocusRepository>()

        val content = csv()
        val preview = userData.previewImport(content)
        assertTrue(preview.sessions >= 0)
        assertEquals("CSV", preview.format)
        assertEquals(0, preview.invalid)

        val first = userData.importData(content)
        assertEquals(2, first.importedSessions)
        assertEquals(2, first.importedReflections)

        val second = userData.importData(content)
        assertEquals(0, second.importedSessions)
        assertEquals(2, second.skippedDuplicates)

        val ids = focus.observeCompletedSessions().first().map { it.id }
        assertTrue(sessionA in ids)
        assertTrue(sessionB in ids)
        val journal = focus.observeJournal().first()
        assertTrue(journal.any { it.sessionId == sessionA && it.tag == "creative" })
    }
}
