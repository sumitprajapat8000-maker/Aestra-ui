package com.aestra.applier.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.widget.RemoteViews
import com.aestra.applier.MainActivity
import com.aestra.applier.R

/** Asks the launcher to pin a widget. Returns false if the launcher cannot do it (user adds it manually). */
fun pinWidget(ctx: Context, cls: Class<*>): Boolean {
    if (Build.VERSION.SDK_INT < 26) return false
    val m = AppWidgetManager.getInstance(ctx)
    return if (m.isRequestPinAppWidgetSupported) m.requestPinAppWidget(ComponentName(ctx, cls), null, null) else false
}

/** Refreshes widgets that show live data (battery) when the app comes to the foreground. */
fun refreshWidgets(ctx: Context) {
    val m = AppWidgetManager.getInstance(ctx)
    val ids = m.getAppWidgetIds(ComponentName(ctx, BatteryWidget::class.java))
    if (ids.isNotEmpty()) BatteryWidget().onUpdate(ctx, m, ids)
}

abstract class BaseWidget(private val layout: Int) : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            val rv = RemoteViews(context.packageName, layout)
            bind(context, rv)
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            rv.setOnClickPendingIntent(R.id.root, open)
            manager.updateAppWidget(id, rv)
        }
    }

    open fun bind(context: Context, rv: RemoteViews) {}
}

// Clock, analog clock and calendar are drawn by the system views (TextClock / AnalogClock), so they stay exact without a service.
class ClockWidget : BaseWidget(R.layout.widget_clock)
class AnalogWidget : BaseWidget(R.layout.widget_analog)
class CalendarWidget : BaseWidget(R.layout.widget_calendar)

class BatteryWidget : BaseWidget(R.layout.widget_battery) {
    // Best effort: power events refresh the widget between the system's 30 minute updates.
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED, Intent.ACTION_POWER_DISCONNECTED,
            Intent.ACTION_BATTERY_LOW, Intent.ACTION_BATTERY_OKAY -> {
                val m = AppWidgetManager.getInstance(context)
                onUpdate(context, m, m.getAppWidgetIds(ComponentName(context, BatteryWidget::class.java)))
            }
        }
    }

    override fun bind(context: Context, rv: RemoteViews) {
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else 0
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        rv.setTextViewText(R.id.pct, "$pct%")
        rv.setProgressBar(R.id.bar, 100, pct, false)
        rv.setTextViewText(R.id.state, context.getString(if (charging) R.string.battery_charging else R.string.battery_label))
    }
}
