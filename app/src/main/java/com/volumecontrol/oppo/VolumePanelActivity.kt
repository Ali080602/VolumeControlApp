package com.volumecontrol.oppo

import android.app.Activity
import android.os.Bundle

/**
 * Transparent, history-free activity used by the Quick Settings Tile and
 * Notification tap to collapse the shade and immediately pop up the native
 * Android / ColorOS volume slider overlay.
 */
class VolumePanelActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VolumeHelper.showSystemVolumePanel(this)
        finish()
        overridePendingTransition(0, 0)
    }
}
