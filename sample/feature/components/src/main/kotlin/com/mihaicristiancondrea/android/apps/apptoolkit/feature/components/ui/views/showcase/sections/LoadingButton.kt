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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.sections

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonLoadingStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton

/** A button that starts loading when it is pressed, and stops when it is pressed again. */
@Composable
internal fun LoadingButton(
    label: String?,
    loadingStyle: ButtonLoadingStyle,
    ga4Event: Ga4EventData,
) {
    var isLoading by rememberSaveable { mutableStateOf(true) }
    GeneralButton(
        style = GeneralButtonStyle.Tonal,
        label = label,
        icon = IconSource.Vector(imageVector = Icons.Outlined.Favorite),
        contentDescription = label ?: stringResource(id = R.string.components_icon_content_description),
        loading = isLoading,
        loadingStyle = loadingStyle,
        onClick = { isLoading = !isLoading },
        ga4Event = ga4Event,
    )
}
