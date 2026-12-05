package com.littlebridge.nudgey

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpirit
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberSpiritVariant
import com.littlebridge.nudgey.core.designsystem.component.emberlands.PhoenixCompanion
import com.littlebridge.nudgey.core.designsystem.component.emberlands.PhoenixStage
import com.littlebridge.nudgey.core.designsystem.theme.AppTheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/** Captures the full Emberlands cast for visual review on the physical device. */
@RunWith(AndroidJUnit4::class)
class EmberlandsGalleryCaptureTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun captureEmberlandsCast() {
        composeRule.setContent {
            AppTheme(choice = ThemeChoice.FIRE) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF140D0B))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EmberSpiritVariant.entries.forEach { variant ->
                            EmberSpirit(
                                variant = variant,
                                size = 68.dp,
                                animate = false,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PhoenixStage.entries.forEach { stage ->
                            PhoenixCompanion(
                                stage = stage,
                                size = 70.dp,
                                animate = false,
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        val context: Context = ApplicationProvider.getApplicationContext()
        val target = File(context.filesDir, "emberlands_gallery.png")
        FileOutputStream(target).use { output ->
            composeRule.onRoot().captureToImage().asAndroidBitmap()
                .compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }
}
