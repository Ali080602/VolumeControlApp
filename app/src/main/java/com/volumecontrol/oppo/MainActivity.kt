package com.volumecontrol.oppo

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.materialswitch.MaterialSwitch

class MainActivity : AppCompatActivity() {

    private lateinit var audioManager: AudioManager

    private lateinit var switchNotification: MaterialSwitch
    private lateinit var btnMuteMedia: Button

    private lateinit var seekMedia: SeekBar
    private lateinit var tvMediaValue: TextView

    private lateinit var seekRing: SeekBar
    private lateinit var tvRingValue: TextView

    private lateinit var seekNotification: SeekBar
    private lateinit var tvNotificationValue: TextView

    private lateinit var seekAlarm: SeekBar
    private lateinit var tvAlarmValue: TextView

    private var isUpdatingUi = false

    private val volumeChangedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            syncAllSliders()
        }
    }

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            enableNotificationController()
        } else {
            switchNotification.isChecked = false
            VolumePrefs.setNotificationEnabled(this, false)
            Toast.makeText(
                this,
                "Notification permission is required to show the volume bar.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audioManager = VolumeHelper.getAudioManager(this)

        switchNotification = findViewById(R.id.switchNotificationBar)
        btnMuteMedia = findViewById(R.id.btnMuteMedia)

        seekMedia = findViewById(R.id.seekMedia)
        tvMediaValue = findViewById(R.id.tvMediaValue)

        seekRing = findViewById(R.id.seekRing)
        tvRingValue = findViewById(R.id.tvRingValue)

        seekNotification = findViewById(R.id.seekNotification)
        tvNotificationValue = findViewById(R.id.tvNotificationValue)

        seekAlarm = findViewById(R.id.seekAlarm)
        tvAlarmValue = findViewById(R.id.tvAlarmValue)

        setupStreamControls(
            streamType = AudioManager.STREAM_MUSIC,
            seekBar = seekMedia,
            valueLabel = tvMediaValue,
            minusBtnId = R.id.btnMediaMinus,
            plusBtnId = R.id.btnMediaPlus
        )
        setupStreamControls(
            streamType = AudioManager.STREAM_RING,
            seekBar = seekRing,
            valueLabel = tvRingValue,
            minusBtnId = R.id.btnRingMinus,
            plusBtnId = R.id.btnRingPlus
        )
        setupStreamControls(
            streamType = AudioManager.STREAM_NOTIFICATION,
            seekBar = seekNotification,
            valueLabel = tvNotificationValue,
            minusBtnId = R.id.btnNotificationMinus,
            plusBtnId = R.id.btnNotificationPlus
        )
        setupStreamControls(
            streamType = AudioManager.STREAM_ALARM,
            seekBar = seekAlarm,
            valueLabel = tvAlarmValue,
            minusBtnId = R.id.btnAlarmMinus,
            plusBtnId = R.id.btnAlarmPlus
        )

        findViewById<Button>(R.id.btnShowSystemPanel).setOnClickListener {
            VolumeHelper.showSystemVolumePanel(this)
        }

        btnMuteMedia.setOnClickListener {
            VolumeHelper.toggleMediaMute(this, showUi = true)
            syncAllSliders()
        }

        switchNotification.isChecked = VolumePrefs.isNotificationEnabled(this)
        if (switchNotification.isChecked && hasNotificationPermission()) {
            VolumeNotificationService.start(this)
        }

        switchNotification.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (hasNotificationPermission()) {
                    enableNotificationController()
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                VolumePrefs.setNotificationEnabled(this, false)
                VolumeNotificationService.stop(this)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        syncAllSliders()
        val filter = IntentFilter("android.media.VOLUME_CHANGED_ACTION")
        ContextCompat.registerReceiver(
            this,
            volumeChangedReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onPause() {
        try {
            unregisterReceiver(volumeChangedReceiver)
        } catch (_: IllegalArgumentException) {
            // Ignore
        }
        super.onPause()
    }

    private fun setupStreamControls(
        streamType: Int,
        seekBar: SeekBar,
        valueLabel: TextView,
        minusBtnId: Int,
        plusBtnId: Int
    ) {
        val max = audioManager.getStreamMaxVolume(streamType)
        seekBar.max = max

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && !isUpdatingUi) {
                    VolumeHelper.setStreamVolumeSafe(this@MainActivity, streamType, progress, showUi = false)
                    updateStreamLabel(streamType, valueLabel)
                    updateMuteButtonLabel()
                }
            }

            override fun onStartTrackingTouch(sb: SeekBar?) = Unit
            override fun onStopTrackingTouch(sb: SeekBar?) = Unit
        })

        findViewById<Button>(minusBtnId).setOnClickListener {
            val next = (audioManager.getStreamVolume(streamType) - 1).coerceAtLeast(0)
            VolumeHelper.setStreamVolumeSafe(this, streamType, next, showUi = false)
            syncAllSliders()
        }

        findViewById<Button>(plusBtnId).setOnClickListener {
            val next = (audioManager.getStreamVolume(streamType) + 1).coerceAtMost(max)
            VolumeHelper.setStreamVolumeSafe(this, streamType, next, showUi = false)
            syncAllSliders()
        }
    }

    private fun syncAllSliders() {
        isUpdatingUi = true
        updateSingleSlider(AudioManager.STREAM_MUSIC, seekMedia, tvMediaValue)
        updateSingleSlider(AudioManager.STREAM_RING, seekRing, tvRingValue)
        updateSingleSlider(AudioManager.STREAM_NOTIFICATION, seekNotification, tvNotificationValue)
        updateSingleSlider(AudioManager.STREAM_ALARM, seekAlarm, tvAlarmValue)
        updateMuteButtonLabel()
        isUpdatingUi = false
    }

    private fun updateSingleSlider(streamType: Int, seekBar: SeekBar, label: TextView) {
        val current = audioManager.getStreamVolume(streamType)
        seekBar.max = audioManager.getStreamMaxVolume(streamType)
        seekBar.progress = current
        updateStreamLabel(streamType, label)
    }

    private fun updateStreamLabel(streamType: Int, label: TextView) {
        val pct = VolumeHelper.getPercent(this, streamType)
        label.text = "$pct%"
    }

    private fun updateMuteButtonLabel() {
        btnMuteMedia.text = if (VolumeHelper.isMediaMuted(this)) "Unmute Media" else "Mute Media"
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun enableNotificationController() {
        VolumePrefs.setNotificationEnabled(this, true)
        VolumeNotificationService.start(this)
        Toast.makeText(this, "Volume controller added to notification bar.", Toast.LENGTH_SHORT).show()
    }
}
