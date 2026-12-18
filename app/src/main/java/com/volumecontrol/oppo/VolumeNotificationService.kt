package com.volumecontrol.oppo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

class VolumeNotificationService : Service() {

    companion object {
        const val CHANNEL_ID = "volume_control_persistent_channel"
        const val NOTIFICATION_ID = 4041
        const val ACTION_REFRESH = "com.volumecontrol.oppo.ACTION_REFRESH_NOTIFICATION"

        fun start(context: Context) {
            val intent = Intent(context, VolumeNotificationService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, VolumeNotificationService::class.java)
            context.stopService(intent)
        }
    }

    private val systemVolumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateNotification()
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        ContextCompat.registerReceiver(
            this,
            systemVolumeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        updateNotification()
        return START_STICKY
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(systemVolumeReceiver)
        } catch (_: IllegalArgumentException) {
            // Already unregistered
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun updateNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val mediaPct = VolumeHelper.getPercent(this, AudioManager.STREAM_MUSIC)
        val ringPct = VolumeHelper.getPercent(this, AudioManager.STREAM_RING)
        val isMuted = VolumeHelper.isMediaMuted(this)

        val statusText = if (isMuted) {
            "Media: Muted  •  Ring: $ringPct%  •  Tap for sliders"
        } else {
            "Media: $mediaPct%  •  Ring: $ringPct%  •  Tap for sliders"
        }

        val openPanelIntent = Intent(this, VolumePanelActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            2000,
            openPanelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val volDownPending = broadcastPendingIntent(2001, VolumeActionReceiver.ACTION_VOL_DOWN)
        val volUpPending = broadcastPendingIntent(2002, VolumeActionReceiver.ACTION_VOL_UP)
        val mutePending = broadcastPendingIntent(2003, VolumeActionReceiver.ACTION_TOGGLE_MUTE)
        val muteLabel = if (isMuted) "Unmute" else "Mute"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_volume_tile)
            .setContentTitle("Volume Control")
            .setContentText(statusText)
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(R.drawable.ic_volume_down, "Vol −", volDownPending)
            .addAction(R.drawable.ic_volume_up, "Vol +", volUpPending)
            .addAction(R.drawable.ic_volume_mute, muteLabel, mutePending)
            .build()
    }

    private fun broadcastPendingIntent(requestCode: Int, action: String): PendingIntent {
        val intent = Intent(this, VolumeActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Volume Control Bar",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Persistent volume buttons in your notification shade"
            setShowBadge(false)
        }
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}
