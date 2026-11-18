/*
 * SPDX-FileCopyrightText: 2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.axion.axpcmode.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.android.axion.axpcmode.R

@Composable
fun CrDroidLogo(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.ic_crdroid_logo),
        contentDescription = null,
        modifier = modifier,
        tint = MaterialTheme.colorScheme.onSurface,
    )
}
