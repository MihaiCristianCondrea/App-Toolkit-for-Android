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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.preferences.PreferenceItemDefaults
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.SmallVerticalSpacer

/**
 * A titled group of preferences for a page that is not a lazy list. The group rounds its own outer
 * corners, so rows can come and go without counting their position: give each row
 * [PreferenceItemDefaults.sectionShapes] instead of its place in the group.
 *
 * ```
 * PreferenceSection(title = stringResource(R.string.reminders)) {
 *     SwitchPreferenceItem(…, shapes = PreferenceItemDefaults.sectionShapes())
 *     if (enabled) TimePreference(…, shapes = PreferenceItemDefaults.sectionShapes())
 * }
 * ```
 */
@Composable
fun PreferenceSection(
    title: String?,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.largeIncreased,
    rows: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier) {
        if (title != null) {
            PreferenceCategoryItem(title = title)
            SmallVerticalSpacer()
        }
        Column(
            modifier = Modifier
                .padding(horizontal = MaterialTheme.spacing.large)
                .clip(shape),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            content = rows,
        )
    }
}
