package com.example.newflashlight

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.widget.RemoteViews

/**
 * App widget provider for the flashlight.
 * Allows the user to toggle the flashlight directly from the home screen.
 */
class FlashlightWidget : AppWidgetProvider() {

    companion object {
        // Intent action string used to identify the toggle request from the widget
        const val ACTION_TOGGLE = "com.example.newflashlight.TOGGLE"

        /**
         * Updates the UI of all placed widgets on the home screen.
         * Called when the flashlight state changes.
         */

        fun updateAllWidgets(context: Context) {
            val widgetManager = AppWidgetManager.getInstance(context)
            val ids = widgetManager.getAppWidgetIds(
                ComponentName(context, FlashlightWidget::class.java)
            )
            for (id in ids) {
                updateWidget(context, widgetManager, id)
            }
        }

        /**
         * Updates a single widget instance.
         * Changes the visual state (on/off) and attaches a click listener.
         */
        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            // Retrieve the current flashlight state from shared preferences
            val prefs = context.getSharedPreferences(
                MainActivity.PREFS_NAME, Context.MODE_PRIVATE
            )
            val isOn = prefs.getBoolean(MainActivity.KEY_FLASH_STATE, false)

            val views = RemoteViews(context.packageName, R.layout.widget_flashlight)

            // Change widget appearance based on the flashlight state
            if (isOn) {
                views.setImageViewResource(R.id.widget_btn, R.drawable.btn_on)
                views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_on)
            } else {
                views.setImageViewResource(R.id.widget_btn, R.drawable.btn_off)
                views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_off)
            }

            // Create a PendingIntent that sends a broadcast to this widget when clicked
            val toggleIntent = Intent(context, FlashlightWidget::class.java).apply {
                action = ACTION_TOGGLE
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, 0, toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Apply the click listener to both the button and the root layout for a larger tap area

            views.setOnClickPendingIntent(R.id.widget_btn, pendingIntent)
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    /**
     * Called when the widget is first added to the home screen or needs an update.
     */
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    /**
     * Handles incoming broadcast intents.
     * Listens for the toggle action to switch the flashlight state.
     */
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (intent.action == ACTION_TOGGLE) {
            toggleFlash(context)
            updateAllWidgets(context)
        }
    }

    /**
     * Toggles the device flashlight hardware on or off.
     * Saves the new state to SharedPreferences so the main app stays in sync.
     */
    private fun toggleFlash(context: Context) {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val prefs = context.getSharedPreferences(
            MainActivity.PREFS_NAME, Context.MODE_PRIVATE
        )
        val currentState = prefs.getBoolean(MainActivity.KEY_FLASH_STATE, false)
        val newState = !currentState

        try {
            val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }

            if (cameraId != null) {
                cameraManager.setTorchMode(cameraId, newState)
                prefs.edit().putBoolean(MainActivity.KEY_FLASH_STATE, newState).apply()
            }
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }
}