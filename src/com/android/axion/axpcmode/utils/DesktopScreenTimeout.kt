/*
 * SPDX-FileCopyrightText: 2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axpcmode.utils

import android.content.Context
import android.os.UserHandle
import android.provider.Settings

/** Monitor screen-off timeout, read by PowerManagerService for the monitor's power group. */
object DesktopScreenTimeout {
    private const val KEY = "desktop_screen_off_timeout"

    const val FOLLOW_PHONE = 0
    const val NEVER = Int.MAX_VALUE

    val OPTIONS = listOf(FOLLOW_PHONE, 300_000, 600_000, 1_800_000, 3_600_000, NEVER)

    fun get(context: Context): Int = Settings.Secure.getIntForUser(
        context.contentResolver, KEY, FOLLOW_PHONE, UserHandle.USER_CURRENT)

    fun set(context: Context, timeoutMs: Int) {
        Settings.Secure.putIntForUser(context.contentResolver, KEY, timeoutMs, UserHandle.USER_CURRENT)
    }
}
