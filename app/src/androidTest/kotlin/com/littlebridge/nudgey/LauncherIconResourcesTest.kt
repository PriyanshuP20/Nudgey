package com.littlebridge.nudgey

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Both launcher choices must resolve to adaptive icons on modern Android. */
@RunWith(AndroidJUnit4::class)
class LauncherIconResourcesTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun classicAndOceanLauncherIconsAreAdaptive() {
        val ids = listOf(
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher_round,
            R.mipmap.ic_launcher_ocean,
            R.mipmap.ic_launcher_ocean_round,
        )
        ids.forEach { id ->
            val drawable = ContextCompat.getDrawable(context, id)
            assertTrue("$id is not an adaptive icon", drawable is AdaptiveIconDrawable)
        }

        val classic = ContextCompat.getDrawable(context, R.mipmap.ic_launcher)!!
        val bitmap = Bitmap.createBitmap(432, 432, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        classic.setBounds(0, 0, bitmap.width, bitmap.height)
        classic.draw(canvas)
        FileOutputStream(File(context.filesDir, "classic_launcher.png")).use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }
}
