package com.volumecontrol.oppo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager

class VolumeActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_VOL_DOWN = "com.volumecontrol.oppo.ACTION_VOL_DOWN"
        const val ACTION_VOL_UP = "com.volumecontrol.oppo.ACTION_VOL_UP"
        const val ACTION_TOGGLE_MUTE = "com.volumecontrol.oppo.ACTION_TOGGLE_MUTE"
        const val ACTION_SHOW_PANEL = "com.volumecontrol.oppo.ACTION_SHOW_PANEL"
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_VOL_DOWN -> VolumeHelper.adjustMedia(context, AudioManager.ADJUST_LOWER, showUi = true)
            ACTION_VOL_UP -> VolumeHelper.adjustMedia(context, AudioManager.ADJUST_RAISE, showUi = true)
            ACTION_TOGGLE_MUTE -> VolumeHelper.toggleMediaMute(context, showUi = true)
            ACTION_SHOW_PANEL -> VolumeHelper.showSystemVolumePanel(context)
        }

        // Refresh the persistent notification if it is active
        if (VolumePrefs.isNotificationEnabled(context)) {
            val refreshIntent = Intent(context, VolumeNotificationService::class.java).apply {
                action = VolumeNotificationService.ACTION_REFRESH
            }
            context.startService(refreshIntent)
        }
    }
}
