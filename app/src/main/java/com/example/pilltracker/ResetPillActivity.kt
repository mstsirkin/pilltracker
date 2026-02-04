package com.example.pilltracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.wear.tiles.TileService

class ResetPillActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LastPillStore.write(this, System.currentTimeMillis())

        val updater = TileService.getUpdater(this)
        updater.requestUpdate(PillTileService::class.java)

        finish()
    }
}
