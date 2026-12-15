/*
 * SPDX-FileCopyrightText: 2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axpcmode.activities

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.android.axion.axpcmode.ui.PcModeLauncherViewModel
import com.android.axion.axpcmode.ui.WallpaperSettingsScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Desktop settings as an app, so a monitor shows them in an LMO window. */
@AndroidEntryPoint(ComponentActivity::class)
class DesktopSettingsActivity : Hilt_DesktopSettingsActivity() {

    @Inject lateinit var viewModel: PcModeLauncherViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // This runs on LMO's own display, so the monitor to configure is passed in.
        val monitorId = intent.getIntExtra(EXTRA_MONITOR_ID, Display.INVALID_DISPLAY)
        setContent {
            WallpaperSettingsScreen(
                viewModel = viewModel,
                monitorDisplayId = monitorId,
                onNavigateBack = ::finish,
            )
        }
    }

    companion object {
        private const val EXTRA_MONITOR_ID = "monitor_display_id"

        fun start(context: Context, monitorId: Int) {
            val intent = Intent(context, DesktopSettingsActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(EXTRA_MONITOR_ID, monitorId)
            val options = ActivityOptions.makeBasic().setLaunchDisplayId(monitorId)
            context.startActivity(intent, options.toBundle())
        }
    }
}
