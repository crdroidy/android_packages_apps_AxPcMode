/*
 * SPDX-FileCopyrightText: 2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axpcmode.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Mouse right-click. Initial pass beats a clickable later in the same chain; a container
 * passes Main so children that handled the click win.
 */
fun Modifier.onRightClick(
    key: Any? = Unit,
    pass: PointerEventPass = PointerEventPass.Initial,
    onClick: (Offset) -> Unit,
): Modifier =
    pointerInput(key) {
        awaitEachGesture {
            val event = awaitPointerEvent(pass)
            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed &&
                    event.changes.none { it.isConsumed }) {
                event.changes.forEach { it.consume() }
                onClick(event.changes.first().position)
            }
        }
    }
