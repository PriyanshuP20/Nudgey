package com.littlebridge.nudgey

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.littlebridge.nudgey.widget.TideWidgetProvider
import com.littlebridge.nudgey.widget.TideWidgetSnapshot
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The widget must render today's tide, streak, and a bound Focus shortcut. */
@RunWith(AndroidJUnit4::class)
class TideWidgetTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun widgetRendersSessionsStreakAndRing() {
        val view = apply(TideWidgetSnapshot(sessionsToday = 2, dailyGoal = 4, streakDays = 3))

        assertEquals("2 / 4 sessions", view.findViewById<TextView>(R.id.widget_sessions).text.toString())
        assertTrue(view.findViewById<TextView>(R.id.widget_streak).text.toString().contains("3"))
        assertEquals("50%", view.findViewById<TextView>(R.id.widget_percent).text.toString())
        assertTrue("Widget has no measured height", view.measuredHeight > 0)

        val bitmap = Bitmap.createBitmap(
            view.measuredWidth.coerceAtLeast(1),
            view.measuredHeight.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        view.draw(Canvas(bitmap))
        FileOutputStream(File(context.filesDir, "tide_widget.png")).use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }

    @Test
    fun widgetRingClampsAtOneHundredPercent() {
        val view = apply(TideWidgetSnapshot(sessionsToday = 9, dailyGoal = 4, streakDays = 0))

        assertEquals("100%", view.findViewById<TextView>(R.id.widget_percent).text.toString())
    }

    private fun apply(snapshot: TideWidgetSnapshot): View {
        val views = TideWidgetProvider.buildViews(context, snapshot)
        val view = views.apply(context, FrameLayout(context))
        val width = (220 * context.resources.displayMetrics.density).toInt()
        val height = (120 * context.resources.displayMetrics.density).toInt()
        view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.AT_MOST),
        )
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        return view
    }
}
