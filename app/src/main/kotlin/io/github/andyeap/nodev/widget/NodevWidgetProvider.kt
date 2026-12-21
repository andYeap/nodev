package io.github.andyeap.nodev.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import android.widget.Toast
import androidx.annotation.LayoutRes
import io.github.andyeap.nodev.MainActivity
import io.github.andyeap.nodev.R
import io.github.andyeap.nodev.platform.AndroidPlatformGateway

/** Dasar ketiga widget: `RemoteViews` murni tanpa polling; diperbarui saat ada pemicu (toggle, app dibuka, tile, boot). */
abstract class NodevWidgetProvider(@LayoutRes private val layout: Int) : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val model = WidgetLogic(AndroidPlatformGateway(context)).model()
        appWidgetIds.forEach { manager.updateAppWidget(it, buildViews(context, layout, model, javaClass)) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_TOGGLE -> handleTap(context)
            Intent.ACTION_BOOT_COMPLETED -> updateAll(context)
            else -> super.onReceive(context, intent)
        }
    }

    private fun handleTap(context: Context) {
        val gateway = AndroidPlatformGateway(context)
        when (val feedback = WidgetLogic(gateway).onTap()) {
            is TapFeedback.Toggled -> toast(context, if (feedback.on) R.string.widget_toast_on else R.string.widget_toast_off)
            TapFeedback.Failed -> toast(context, R.string.widget_toast_failed)
            TapFeedback.NeedsSetup -> {
                toast(context, R.string.widget_toast_setup)
                context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
        updateAll(context)
    }

    private fun toast(context: Context, message: Int) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    companion object {
        const val ACTION_TOGGLE = "io.github.andyeap.nodev.action.WIDGET_TOGGLE"

        private val providers = listOf(
            CircleWidgetProvider::class.java to R.layout.widget_circle,
            CapsuleWidgetProvider::class.java to R.layout.widget_capsule,
            DialWidgetProvider::class.java to R.layout.widget_dial,
        )

        /** Memperbarui semua widget yang terpasang dengan state aktual. */
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val model = WidgetLogic(AndroidPlatformGateway(context)).model()
            providers.forEach { (provider, layout) ->
                val ids = manager.getAppWidgetIds(ComponentName(context, provider))
                if (ids.isNotEmpty()) {
                    ids.forEach { manager.updateAppWidget(it, buildViews(context, layout, model, provider)) }
                }
            }
        }

        private fun buildViews(context: Context, layout: Int, model: WidgetModel, provider: Class<*>): RemoteViews {
            val on = model.visual == WidgetVisual.On
            val views = RemoteViews(context.packageName, layout)
            views.setViewVisibility(R.id.on_group, if (on) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.off_group, if (on) View.GONE else View.VISIBLE)
            views.setTextViewText(R.id.on_status, context.getString(R.string.dial_status_on))
            views.setTextViewText(
                R.id.off_status,
                context.getString(if (model.visual == WidgetVisual.Setup) R.string.dial_status_setup else R.string.dial_status_off),
            )
            val meta = context.getString(if (model.adbOn) R.string.widget_meta_adb_on else R.string.widget_meta_adb_off)
            views.setTextViewText(R.id.on_meta, meta)
            views.setTextViewText(R.id.off_meta, meta)
            views.setOnClickPendingIntent(R.id.widget_root, tapIntent(context, model, provider))
            return views
        }

        /** Tanpa Setup Grant, ketukan langsung membuka aplikasi; selain itu memicu toggle. */
        private fun tapIntent(context: Context, model: WidgetModel, provider: Class<*>): PendingIntent {
            val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            return if (model.visual == WidgetVisual.Setup) {
                PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), flags)
            } else {
                val intent = Intent(context, provider).setAction(ACTION_TOGGLE)
                PendingIntent.getBroadcast(context, provider.hashCode(), intent, flags)
            }
        }
    }
}

class CircleWidgetProvider : NodevWidgetProvider(R.layout.widget_circle)

class CapsuleWidgetProvider : NodevWidgetProvider(R.layout.widget_capsule)

class DialWidgetProvider : NodevWidgetProvider(R.layout.widget_dial)
