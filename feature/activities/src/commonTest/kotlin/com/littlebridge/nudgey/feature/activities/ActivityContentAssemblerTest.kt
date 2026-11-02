package com.littlebridge.nudgey.feature.activities

import com.littlebridge.nudgey.core.domain.activity.ActivityContentSnapshot
import com.littlebridge.nudgey.core.domain.activity.ActivityContentSource
import com.littlebridge.nudgey.core.domain.activity.RemoteActivity
import com.littlebridge.nudgey.core.domain.activity.RemoteActivityCopy
import com.littlebridge.nudgey.core.domain.activity.RemoteActivityStep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ActivityContentAssemblerTest {

    private fun remote(
        id: String,
        title: String = id,
        popularity: Int = 50,
        artRef: String? = null,
    ) = RemoteActivity(
        id = id,
        category = "MOVE",
        energy = "LOW",
        bestTime = "ANY_TIME",
        durationMinutes = 10,
        popularity = popularity,
        addedOrder = 1,
        artRef = artRef,
        copy = mapOf(
            "en" to RemoteActivityCopy(
                title = title,
                shortDescription = "short",
                whyItHelps = "why",
                steps = listOf(RemoteActivityStep("Step", "Body")),
                tips = listOf("Tip"),
            ),
        ),
    )

    @Test
    fun noSnapshotUsesBundledCatalog() {
        val result = ActivityContentAssembler.assemble(ActivityContentSnapshot(), null)
        assertEquals(ActivityCatalog.activities.size, result.size)
    }

    @Test
    fun snapshotReplacesMembershipAndRemovalsStick() {
        val snapshot = ActivityContentSnapshot(
            revision = 2,
            items = listOf(remote("go-for-a-walk")),
            source = ActivityContentSource.REMOTE,
        )
        val result = ActivityContentAssembler.assemble(snapshot, "en")
        assertEquals(listOf("go-for-a-walk"), result.map { it.id })
    }

    @Test
    fun emptySnapshotMeansEverythingRemoved() {
        val snapshot = ActivityContentSnapshot(
            revision = 3,
            items = emptyList(),
            source = ActivityContentSource.REMOTE,
        )
        assertTrue(ActivityContentAssembler.assemble(snapshot, "en").isEmpty())
    }

    @Test
    fun bundledIdsKeepLocalizedResources() {
        val snapshot = ActivityContentSnapshot(
            revision = 1,
            items = listOf(remote("go-for-a-walk", title = "Server walk")),
            source = ActivityContentSource.REMOTE,
        )
        val walk = ActivityContentAssembler.assemble(snapshot, "en").single()
        assertIs<ActivityText.Bundled>(walk.title)
    }

    @Test
    fun newServerIdsUseServerCopy() {
        val snapshot = ActivityContentSnapshot(
            revision = 1,
            items = listOf(remote("drink-water", title = "Drink water")),
            source = ActivityContentSource.REMOTE,
        )
        val item = ActivityContentAssembler.assemble(snapshot, "en").single()
        assertEquals("drink-water", item.id)
        assertEquals("Drink water", (item.title as ActivityText.Remote).text)
        assertIs<ActivityText.Remote>(item.shortDescription)
    }

    @Test
    fun serverCopyFallsBackToEnglish() {
        val snapshot = ActivityContentSnapshot(
            revision = 1,
            items = listOf(remote("drink-water", title = "Drink water")),
            source = ActivityContentSource.REMOTE,
        )
        val item = ActivityContentAssembler.assemble(snapshot, "hi").single()
        assertEquals("Drink water", (item.title as ActivityText.Remote).text)
    }

    @Test
    fun findResolvesServerIdsOnlyFromSnapshot() {
        val snapshot = ActivityContentSnapshot(
            revision = 1,
            items = listOf(remote("drink-water")),
            source = ActivityContentSource.REMOTE,
        )
        assertEquals("drink-water", ActivityContentAssembler.find(snapshot, "drink-water", "en")?.id)
        assertEquals(null, ActivityContentAssembler.find(snapshot, "stretch", "en"))
    }
}
