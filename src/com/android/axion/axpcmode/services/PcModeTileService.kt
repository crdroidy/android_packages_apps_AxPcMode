/*
 * SPDX-FileCopyrightText: 2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.axion.axpcmode.services

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.UserHandle
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.Display
import com.android.axion.axpcmode.activities.PcModeAnimationActivity
import com.android.axion.axpcmode.activities.PcModeLauncherActivity
import com.android.axion.axpcmode.utils.TaskbarConstants

/** Runs the PC desktop on the device's own screen. Only offered on tablets and foldables. */
class PcModeTileService : TileService() {

    companion object {
        private const val KEY_PC_MODE = "ax_pc_mode"
        private const val LARGE_SCREEN_SW_DP = 600

        // A foldable's inner screen counts, so check every internal display, folded or not.
        fun hasLargeInternalDisplay(context: Context): Boolean {
            val dm = context.getSystemService(DisplayManager::class.java) ?: return false
            return dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_ALL_INCLUDING_DISABLED)
                .any { it.type == Display.TYPE_INTERNAL && it.minSizeDimensionDp >= LARGE_SCREEN_SW_DP }
        }

        fun updateEnabled(context: Context) {
            val state = if (hasLargeInternalDisplay(context))
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            context.packageManager.setComponentEnabledSetting(
                ComponentName(context, PcModeTileService::class.java), state,
                PackageManager.DONT_KILL_APP)
        }
    }

    private fun isPcModeOn() = Settings.Secure.getIntForUser(
        contentResolver, KEY_PC_MODE, 0, UserHandle.USER_CURRENT) == 1

    override fun onStartListening() {
        qsTile?.apply {
            state = if (isPcModeOn()) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
            updateTile()
        }
    }

    override fun onClick() {
        val intent = if (isPcModeOn()) {
            startService(Intent(this, TaskbarService::class.java)
                .setAction(TaskbarConstants.ACTION_STOP))
            Intent(this, PcModeAnimationActivity::class.java)
                .putExtra(PcModeAnimationActivity.EXTRA_EXIT_PC_MODE, true)
        } else {
            Settings.Secure.putIntForUser(contentResolver, KEY_PC_MODE, 1, UserHandle.USER_CURRENT)
            Intent(this, PcModeLauncherActivity::class.java)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
    }
}
