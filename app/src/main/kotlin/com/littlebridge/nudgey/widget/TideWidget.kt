package com.littlebridge.nudgey.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.widget.RemoteViews
import com.littlebridge.nudgey.MainActivity
import com.littlebridge.nudgey.R
import kotlin.math.roundToInt

/** Small local snapshot the widget reads without opening the database. */
data class TideWidgetSnapshot(
    val sessionsToday: Int = 0,
    val dailyGoal: Int = 4,
    val streakDays: Int = 0,
    val focusMinutesToday: Int = 0,
)

object TideWidgetStore {
    private const val PREFS = "nudgey_tide_widget"
    private const val KEY_SESSIONS = "sessions_today"
    private const val KEY_GOAL = "daily_goal"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_MINUTES = "focus_minutes_today"

    fun save(context: Context, snapshot: TideWidgetSnapshot) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SESSIONS, snapshot.sessionsToday)
            .putInt(KEY_GOAL, snapshot.dailyGoal)
            .putInt(KEY_STREAK, snapshot.streakDays)
            .putInt(KEY_MINUTES, snapshot.focusMinutesToday)
            .apply()
    }

    fun load(context: Context): TideWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return TideWidgetSnapshot(
            sessionsToday = prefs.getInt(KEY_SESSIONS, 0),
            dailyGoal = prefs.getInt(KEY_GOAL, 4).coerceAtLeast(1),
            streakDays = prefs.getInt(KEY_STREAK, 0),
            focusMinutesToday = prefs.getInt(KEY_MINUTES, 0),
        )
    }
}

/**
 * Home-screen tide widget: today's focus ring, session count, streak, and a
 * shortcut into the Focus ready screen. Data is a local snapshot refreshed by
 * the app as sessions complete; the widget itself never opens the database.
 */
class TideWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val snapshot = TideWidgetStore.load(context)
        appWidgetIds.forEach { id ->
            appWidgetManager.updateAppWidget(id, buildViews(context, snapshot))
        }
    }

    companion object {
        /** Refreshes every placed widget; no-op when none exist. */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, TideWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            val snapshot = TideWidgetStore.load(context)
            ids.forEach { id ->
                manager.updateAppWidget(id, buildViews(context, snapshot))
            }
        }

        internal fun buildViews(
            context: Context,
            snapshot: TideWidgetSnapshot,
        ): RemoteViews {
            val goal = snapshot.dailyGoal.coerceAtLeast(1)
            val progress = (snapshot.sessionsToday.toFloat() / goal).coerceIn(0f, 1f)
            val density = context.resources.displayMetrics.density
            val ringSize = (84 * density).roundToInt()
            return RemoteViews(context.packageName, R.layout.widget_tide).apply {
                setImageViewBitmap(R.id.widget_ring, ringBitmap(ringSize, progress))
                setTextViewText(R.id.widget_percent, "${(progress * 100).roundToInt()}%")
                setTextViewText(
                    R.id.widget_sessions,
                    context.getString(
                        R.string.widget_sessions,
                        snapshot.sessionsToday,
                        goal,
                    ),
                )
                setTextViewText(
                    R.id.widget_streak,
                    context.resources.getQuantityString(
                        R.plurals.widget_streak_days,
                        snapshot.streakDays,
                        snapshot.streakDays,
                    ),
                )
                setOnClickPendingIntent(
                    R.id.widget_start,
                    openIntent(context, "nudgey://focus", 3201),
                )
                setOnClickPendingIntent(
                    R.id.widget_root,
                    openIntent(context, "nudgey://home", 3202),
                )
            }
        }

        private fun openIntent(context: Context, uri: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse(uri)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun ringBitmap(sizePx: Int, progress: Float): Bitmap {
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val stroke = sizePx * 0.085f
            val inset = stroke / 2f
            val rect = RectF(inset, inset, sizePx - inset, sizePx - inset)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.ROUND
            }
            paint.color = 0x334FE3D0
            canvas.drawArc(rect, -90f, 360f, false, paint)
            paint.color = 0xFF4FE3D0.toInt()
            canvas.drawArc(rect, -90f, 360f * progress, false, paint)
            return bitmap
        }
    }
}
