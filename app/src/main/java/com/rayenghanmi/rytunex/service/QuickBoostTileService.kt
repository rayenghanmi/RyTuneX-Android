package com.rayenghanmi.rytunex.service

import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.rayenghanmi.rytunex.MainActivity
import com.rayenghanmi.rytunex.R
import com.rayenghanmi.rytunex.engine.RyTuneXDeepEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

@RequiresApi(Build.VERSION_CODES.N)
class QuickBoostTileService : TileService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onStartListening() {
        super.onStartListening()
        val isReady = isShizukuAuthorized()
        updateTile(
            state = Tile.STATE_INACTIVE,
            label = "Quick Boost",
            subtitle = if (isReady) "Tap to Boost" else "Needs Setup"
        )
    }

    override fun onClick() {
        super.onClick()

        if (!isShizukuAuthorized()) {
            // Shizuku is not running or not authorized; collapse shade and open app
            openAppForSetup()
            return
        }

        // Active state with immediate visual feedback
        updateTile(
            state = Tile.STATE_ACTIVE,
            label = "Quick Boost",
            subtitle = "Optimizing..."
        )

        serviceScope.launch {
            try {
                // Execute kernel memory compaction and storage cache trim
                val cacheResult = RyTuneXDeepEngine.deepStorageAndCacheClean()
                val memoryResult = RyTuneXDeepEngine.compactMemory()

                withContext(Dispatchers.Main) {
                    val isSuccess = cacheResult.isSuccess || memoryResult.isSuccess
                    updateTile(
                        state = Tile.STATE_ACTIVE,
                        label = "Quick Boost",
                        subtitle = if (isSuccess) "Boosted!" else "Failed"
                    )
                    showToast(
                        if (isSuccess) "RyTuneX: Background memory compacted & caches reclaimed"
                        else "RyTuneX: Boost failed — check Shizuku status"
                    )
                }

                // Reset back to idle button state after 2 seconds
                delay(2000L)
                withContext(Dispatchers.Main) {
                    updateTile(
                        state = Tile.STATE_INACTIVE,
                        label = "Quick Boost",
                        subtitle = "Tap to Boost"
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    updateTile(
                        state = Tile.STATE_INACTIVE,
                        label = "Quick Boost",
                        subtitle = "Tap to Boost"
                    )
                    showToast("RyTuneX: ${e.message}")
                }
            }
        }
    }

    private fun isShizukuAuthorized(): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    private fun openAppForSetup() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        showToast("Open RyTuneX to authorize Shizuku first")
        if (Build.VERSION.SDK_INT >= 34) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun updateTile(state: Int, label: String, subtitle: String) {
        val tile = qsTile ?: return
        tile.state = state
        tile.label = label
        tile.icon = Icon.createWithResource(this, R.drawable.ic_quick_boost)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = subtitle
        }
        tile.updateTile()
    }

    private fun showToast(message: String) {
        mainHandler.post {
            try {
                Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
            } catch (_: Throwable) {}
        }
    }
}
