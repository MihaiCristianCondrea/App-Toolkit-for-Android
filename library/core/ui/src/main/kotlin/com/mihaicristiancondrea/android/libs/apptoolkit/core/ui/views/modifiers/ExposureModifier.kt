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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.ItemListExposure
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.ItemListExposureConstants

/**
 * Counts this element as [item] of [exposure]'s list while at least half of it is on screen:
 * inside the window and not clipped away by a scrolling parent. Leaving the composition or the
 * screen counts as hidden. It measures only; it changes neither layout nor drawing.
 */
fun Modifier.trackExposure(exposure: ItemListExposure, item: AnalyticsItem): Modifier =
    this then ExposureElement(exposure = exposure, item = item)

private data class ExposureElement(
    val exposure: ItemListExposure,
    val item: AnalyticsItem,
) : ModifierNodeElement<ExposureNode>() {
    override fun create(): ExposureNode = ExposureNode(exposure = exposure, item = item)

    override fun update(node: ExposureNode) {
        if (node.exposure !== exposure || node.item.itemId != item.itemId) {
            node.exposure.update(item = node.item, isVisible = false)
        }
        node.exposure = exposure
        node.item = item
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "trackExposure"
        properties["itemId"] = item.itemId
    }
}

private class ExposureNode(
    var exposure: ItemListExposure,
    var item: AnalyticsItem,
) : Modifier.Node(), GlobalPositionAwareModifierNode {
    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        exposure.update(item = item, isVisible = coordinates.visibleFraction() >= ItemListExposureConstants.MIN_VISIBLE_FRACTION)
    }

    override fun onDetach() {
        exposure.update(item = item, isVisible = false)
    }
}

/** The share of this element's area that is on screen, after every parent's clipping. */
private fun LayoutCoordinates.visibleFraction(): Float {
    if (!isAttached) return 0f
    val area: Float = size.width.toFloat() * size.height.toFloat()
    if (area <= 0f) return 0f
    val shown: Rect = boundsInWindow()
    return (shown.width * shown.height) / area
}
