package com.volumecontrol.oppo

import android.content.Context
import android.media.AudioManager
import android.widget.Toast

object VolumeHelper {

    fun getAudioManager(context: Context): AudioManager {
        return context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    fun getPercent(context: Context, streamType: Int): Int {
        val am = getAudioManager(context)
        val max = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
        val cur = am.getStreamVolume(streamType)
        return ((cur * 100f) / max).toInt()
    }

    fun isMediaMuted(context: Context): Boolean {
        val am = getAudioManager(context)
        return am.isStreamMute(AudioManager.STREAM_MUSIC) || am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
    }

    fun adjustMedia(context: Context, direction: Int, showUi: Boolean = true) {
        val am = getAudioManager(context)
        val flags = if (showUi) AudioManager.FLAG_SHOW_UI else 0
        try {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, flags)
        } catch (_: SecurityException) {
            Toast.makeText(context, "Unable to change volume (check DND permission)", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleMediaMute(context: Context, showUi: Boolean = true) {
        val am = getAudioManager(context)
        val flags = if (showUi) AudioManager.FLAG_SHOW_UI else 0
        val direction = if (isMediaMuted(context)) {
            AudioManager.ADJUST_UNMUTE
        } else {
            AudioManager.ADJUST_MUTE
        }
        try {
            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, flags)
        } catch (_: SecurityException) {
            Toast.makeText(context, "Unable to toggle mute", Toast.LENGTH_SHORT).show()
        }
    }

    fun showSystemVolumePanel(context: Context) {
        val am = getAudioManager(context)
        try {
            am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_SAME,
                AudioManager.FLAG_SHOW_UI
            )
        } catch (_: SecurityException) {
            // Fallback: no-op
        }
    }

    fun setStreamVolumeSafe(context: Context, streamType: Int, value: Int, showUi: Boolean = false): Boolean {
        val am = getAudioManager(context)
        val max = am.getStreamMaxVolume(streamType)
        val clamped = value.coerceIn(0, max)
        val flags = if (showUi) AudioManager.FLAG_SHOW_UI else 0
        return try {
            am.setStreamVolume(streamType, clamped, flags)
            true
        } catch (_: SecurityException) {
            Toast.makeText(
                context,
                "Do Not Disturb is active; ring/notification volume is locked.",
                Toast.LENGTH_SHORT
            ).show()
            false
        }
    }
}
