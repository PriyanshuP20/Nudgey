package com.littlebridge.nudgey.update

import com.littlebridge.nudgey.core.domain.content.AppUpdatePolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateDecisionTest {

    @Test
    fun `version codes force an update below the minimum`() {
        val decision = evaluateUpdate(policy(minCode = 5, softCode = 7), "1.0.0", currentVersionCode = 4)

        assertTrue(decision.force)
        assertFalse(decision.soft)
    }

    @Test
    fun `soft prompt applies between minimum and soft thresholds`() {
        val decision = evaluateUpdate(policy(minCode = 5, softCode = 7), "1.0.0", currentVersionCode = 6)

        assertFalse(decision.force)
        assertTrue(decision.soft)
    }

    @Test
    fun `version codes are authoritative even when the name looks older`() {
        val decision = evaluateUpdate(
            policy(minCode = 5, softCode = 7, minName = "99.0.0", softName = "99.0.0"),
            currentVersionName = "1.0.0",
            currentVersionCode = 5,
        )

        assertFalse(decision.force)
        assertTrue(decision.soft)
    }

    @Test
    fun `legacy policies fall back to dotted version names`() {
        val decision = evaluateUpdate(
            policy(minCode = null, softCode = null, minName = "1.2.0", softName = "1.3.0"),
            currentVersionName = "1.1.0",
            currentVersionCode = 3,
        )

        assertTrue(decision.force)
        assertFalse(decision.soft)
    }

    @Test
    fun `force disabled downgrades to the soft prompt`() {
        val decision = evaluateUpdate(
            policy(minCode = 5, softCode = 7, forceEnabled = false),
            "1.0.0",
            currentVersionCode = 4,
        )

        assertFalse(decision.force)
        assertTrue(decision.soft)
    }

    @Test
    fun `soft disabled yields no prompt`() {
        val decision = evaluateUpdate(
            policy(minCode = 5, softCode = 7, softEnabled = false),
            "1.0.0",
            currentVersionCode = 4,
        )

        assertTrue(decision.force)
        assertFalse(decision.soft)

        val above = evaluateUpdate(
            policy(minCode = 1, softCode = 2, softEnabled = false),
            "1.0.0",
            currentVersionCode = 1,
        )
        assertFalse(above.force)
        assertFalse(above.soft)
    }

    private fun policy(
        minCode: Int? = null,
        softCode: Int? = null,
        minName: String = "0.0.0",
        softName: String = "0.0.0",
        forceEnabled: Boolean = true,
        softEnabled: Boolean = true,
    ) = AppUpdatePolicy(
        minSupportedVersion = minName,
        softPromptVersion = softName,
        latestVersion = "0.0.0",
        storeUrl = "",
        releaseNotes = emptyList(),
        minSupportedVersionCode = minCode,
        softPromptVersionCode = softCode,
        forceUpdateEnabled = forceEnabled,
        softUpdateEnabled = softEnabled,
    )
}
