package com.volumecontrol.oppo

import android.content.Context

object VolumePrefs {
    private const val PREFS_NAME = "volume_control_prefs"
    private const val KEY_NOTIFICATION_ENABLED = "notification_enabled"

    fun isNotificationEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NOTIFICATION_ENABLED, false)
    }

    fun setNotificationEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NOTIFICATION_ENABLED, enabled)
            .apply()
    }
}
