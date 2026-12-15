/*
 * SPDX-FileCopyrightText: 2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axpcmode.utils

import android.os.UserHandle
import android.util.Log
import android.view.WindowManagerGlobal
import kotlin.math.roundToInt

/** Per-display density, relative to the density the display came up with. WM persists it. */
object DisplayScale {
    private const val TAG = "AxPcMode/DisplayScale"

    val PERCENTS = listOf(100, 125, 150, 175, 200)

    fun getPercent(displayId: Int): Int = runCatching {
        val wm = WindowManagerGlobal.getWindowManagerService() ?: return 100
        val initial = wm.getInitialDisplayDensity(displayId)
        val base = wm.getBaseDisplayDensity(displayId)
        if (initial <= 0 || base <= 0) 100 else (base * 100f / initial).roundToInt()
    }.getOrDefault(100)

    fun setPercent(displayId: Int, percent: Int) {
        runCatching {
            val wm = WindowManagerGlobal.getWindowManagerService() ?: return
            if (percent == 100) {
                wm.clearForcedDisplayDensityForUser(displayId, UserHandle.USER_CURRENT)
            } else {
                // A ratio survives the monitor switching resolution, a fixed dpi would not.
                wm.setForcedDisplayDensityRatio(displayId, percent / 100f, UserHandle.USER_CURRENT)
            }
        }.onFailure { Log.w(TAG, "Failed to scale display $displayId to $percent%", it) }
    }
}
