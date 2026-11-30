/*
 * Copyright (c) 2026 Mihai-Cristian Condrea
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.views.catalog

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** The existing widget typography, fitted to keep signed Long results inside their card. */
@Composable
internal fun AnimatedWidgetValue(value: String, modifier: Modifier = Modifier, size: Int = 28) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val fit = with(density) { (maxWidth.toPx() / (value.length.coerceAtLeast(1) * .75f)).toSp() }
        val fontSize = if (fit.value < size) fit else size.sp
        AnimatedToolNumber(
            value = value,
            textStyle = MaterialTheme.typography.headlineSmall.copy(
                fontSize = fontSize,
                lineHeight = (fontSize.value + 6).sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}
