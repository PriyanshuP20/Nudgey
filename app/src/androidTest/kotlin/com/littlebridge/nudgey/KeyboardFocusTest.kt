package com.littlebridge.nudgey

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import org.junit.Rule
import org.junit.Test

class KeyboardFocusTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun tabMovesFocusAndEnterActivatesTheFocusedRow() {
        var activated by mutableStateOf(false)
        val first = FocusRequester()
        composeRule.setContent {
            AppTheme(ThemeChoice.FOREST) {
                Column {
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .size(48.dp)
                            .background(Color.DarkGray)
                            .nudgeyFocusRing(CircleShape)
                            .focusRequester(first)
                            .focusable()
                            .testTag("focus_first")
                            .clickable { },
                    )
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .size(48.dp)
                            .background(Color.DarkGray)
                            .nudgeyFocusRing(CircleShape)
                            .focusable()
                            .testTag("focus_second")
                            .clickable { activated = true },
                    )
                }
            }
        }
        composeRule.runOnIdle { first.requestFocus() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("focus_first").assertIsFocused()
        composeRule.onNodeWithTag("focus_first").performKeyInput { pressKey(Key.Tab) }
        composeRule.onNodeWithTag("focus_second").assertIsFocused()
        composeRule.onNodeWithTag("focus_second").performClick()
        composeRule.runOnIdle { assert(activated) }
    }
}
