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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.preferences

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalInsideEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.componentEntrance

/**
 * A row for what the other preference rows have no slot for, such as a slider or a line of buttons, on
 * the same surface as theirs. The row itself is not clickable; its content is, and enters with it. Start
 * it with [PreferenceCopy].
 */
@Composable
fun PreferenceSurface(
    modifier: Modifier = Modifier,
    shapes: ListItemShapes = PreferenceItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = PreferenceItemDefaults.colors(),
    contentPadding: PaddingValues = PaddingValues(all = MaterialTheme.spacing.large),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .componentEntrance()
            .fillMaxWidth(),
        shape = shapes.shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
    ) {
        CompositionLocalProvider(LocalInsideEntrance provides true) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

/** The [title] of a preference and, under it, what it does, as the other rows write them. A long title wraps. */
@Composable
fun PreferenceCopy(title: String, modifier: Modifier = Modifier, summary: String? = null) {
    Column(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (summary != null) PreferenceSummaryText(text = summary)
    }
}
