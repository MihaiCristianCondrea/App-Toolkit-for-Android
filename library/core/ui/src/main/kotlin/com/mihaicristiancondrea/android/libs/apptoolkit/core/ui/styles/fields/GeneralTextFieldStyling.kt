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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.fields

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.input.VisualTransformation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.GeneralTextFieldSkin
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.fields.markdown.rememberMarkdownVisualTransformation

/** Both outlined treatments are drawn by the same Material component. */
internal fun GeneralTextFieldStyle.isOutlined(): Boolean =
    this == GeneralTextFieldStyle.Outlined || this == GeneralTextFieldStyle.SearchOutlined

/**
 * Cuts the field, and the formatting bar under it, to the style they are drawn in.
 *
 * A grouped field that carries a bar hands the lower corners of its shape to the bar and cuts the
 * seam between them to `shapes.extraSmall`, so the pair still reads as one block.
 *
 * - Leave the bar unfilled beneath the field's existing outline.
 * - Search styles use the Material search input and have no formatting bar.
 * - Round the bar's lower corners to complete the filled field's container.
 */
@Composable
internal fun rememberGeneralTextFieldSkin(
    style: GeneralTextFieldStyle,
    hasFormattingBar: Boolean,
    shapeOverride: Shape?,
): GeneralTextFieldSkin {
    val filledShape: Shape = TextFieldDefaults.shape
    val outlinedShape: Shape = OutlinedTextFieldDefaults.shape
    val groupedShape: CornerBasedShape = MaterialTheme.shapes.largeIncreased
    val seamCorner: CornerSize = MaterialTheme.shapes.extraSmall.topStart
    val filledBarColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
    val filledBarShape: Shape = MaterialTheme.shapes.extraSmall.copy(
        topStart = ZeroCornerSize,
        topEnd = ZeroCornerSize,
    )

    return remember(
        style,
        hasFormattingBar,
        shapeOverride,
        filledShape,
        outlinedShape,
        groupedShape,
        seamCorner,
        filledBarColor,
        filledBarShape,
    ) {
        when (style) {
            GeneralTextFieldStyle.Grouped -> {
                val baseShape: Shape = shapeOverride ?: groupedShape
                val fieldShape: Shape = if (hasFormattingBar && baseShape is CornerBasedShape) {
                    baseShape.copy(bottomStart = seamCorner, bottomEnd = seamCorner)
                } else {
                    baseShape
                }
                val barBaseShape: CornerBasedShape = baseShape as? CornerBasedShape ?: groupedShape
                val formattingBarShape: Shape =
                    barBaseShape.copy(topStart = seamCorner, topEnd = seamCorner)
                GeneralTextFieldSkin(
                    fieldShape = fieldShape,
                    formattingBarShape = formattingBarShape,
                    formattingBarColor = filledBarColor,
                )
            }

            GeneralTextFieldStyle.SearchOutlined -> GeneralTextFieldSkin(
                fieldShape = shapeOverride ?: CircleShape,
                formattingBarShape = RectangleShape,
                formattingBarColor = Color.Transparent,
            )

            GeneralTextFieldStyle.Outlined -> GeneralTextFieldSkin(
                fieldShape = shapeOverride ?: outlinedShape,
                formattingBarShape = RectangleShape,
                formattingBarColor = Color.Transparent,
            )

            GeneralTextFieldStyle.Search -> GeneralTextFieldSkin(
                fieldShape = shapeOverride ?: CircleShape,
                formattingBarShape = RectangleShape,
                formattingBarColor = Color.Transparent,
            )

            GeneralTextFieldStyle.Filled -> GeneralTextFieldSkin(
                fieldShape = shapeOverride ?: filledShape,
                formattingBarShape = filledBarShape,
                formattingBarColor = filledBarColor,
            )
        }
    }
}

/** The indicator line is dropped for a grouped field: it would cut the block into strips. */
@Composable
internal fun generalTextFieldColors(style: GeneralTextFieldStyle): TextFieldColors = when (style) {
    GeneralTextFieldStyle.Outlined, GeneralTextFieldStyle.SearchOutlined ->
        OutlinedTextFieldDefaults.colors()
    GeneralTextFieldStyle.Search -> SearchBarDefaults.inputFieldColors()
    GeneralTextFieldStyle.Filled -> TextFieldDefaults.colors()
    GeneralTextFieldStyle.Grouped -> TextFieldDefaults.colors(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        errorIndicatorColor = Color.Transparent,
    )
}

/** Markdown owns the drawing of the source it highlights, so it replaces the caller's transformation. */
@Composable
internal fun rememberFieldTransformation(
    markdown: GeneralTextFieldMarkdown,
    visualTransformation: VisualTransformation,
): VisualTransformation {
    if (markdown == GeneralTextFieldMarkdown.None) return visualTransformation
    return rememberMarkdownVisualTransformation()
}
