/*
 * Copyright (©) 2026 Mihai-Cristian Condrea
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.flashdimmer.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
internal fun SegmentedLevelControl(
    currentLevel: Int,
    maximumLevel: Int,
    stateDescription: String,
    onLevelChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Canvas(
        modifier = modifier
            .semantics {
                this.stateDescription = stateDescription
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = currentLevel.toFloat(),
                    range = 0f..maximumLevel.toFloat(),
                    steps = (maximumLevel - 1).coerceAtLeast(0),
                )
                setProgress { targetLevel ->
                    onLevelChanged(targetLevel.roundToInt().coerceIn(0, maximumLevel))
                    true
                }
            }
            .pointerInput(maximumLevel, onLevelChanged) {
                awaitEachGesture {
                    var lastRequestedLevel = Int.MIN_VALUE
                    fun updateLevel(y: Float) {
                        val selectedLevel = (
                                maximumLevel *
                                        (1f - y.coerceIn(0f, size.height.toFloat()) / size.height)
                                ).roundToInt().coerceIn(0, maximumLevel)
                        if (selectedLevel != lastRequestedLevel) {
                            lastRequestedLevel = selectedLevel
                            onLevelChanged(selectedLevel)
                        }
                    }

                    var change = awaitFirstDown()
                    updateLevel(change.position.y)
                    while (change.pressed) {
                        val event = awaitPointerEvent()
                        change = event.changes.first()
                        updateLevel(change.position.y)
                        change.consume()
                    }
                }
            },
    ) {
        val segmentGap = minOf(3.dp.toPx(), size.height / maximumLevel * 0.3f)
        val segmentHeight = (
                (size.height - segmentGap * (maximumLevel - 1)) / maximumLevel
                ).coerceAtLeast(1f)
        val cornerRadius = CornerRadius(8.dp.toPx())

        repeat(maximumLevel) { index ->
            val representedLevel = maximumLevel - index
            val top = index * (segmentHeight + segmentGap)
            drawRoundRect(
                color = when {
                    currentLevel >= representedLevel -> activeColor
                    else -> inactiveColor
                },
                topLeft = Offset(x = 0f, y = top),
                size = Size(width = size.width, height = segmentHeight),
                cornerRadius = cornerRadius,
            )
        }
    }
}
