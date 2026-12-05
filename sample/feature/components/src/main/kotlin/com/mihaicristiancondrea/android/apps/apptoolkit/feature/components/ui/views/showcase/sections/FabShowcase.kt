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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseHeader
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseSection
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.views.showcase.ShowcaseSurface
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.analytics.Ga4EventData
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.R as DesignSystemR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.extensions.logGa4Event
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.AnimatedExtendedFloatingActionButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.AnimatedFloatingActionButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.fab.SmallFloatingActionButton

@Composable
fun FabShowcase(
    onLogEvent: (String, String?) -> Ga4EventData,
) {
    val telemetry = LocalTelemetry.current
    val iconContentDescription = stringResource(id = R.string.components_icon_content_description)

    ShowcaseHeader(
        title = stringResource(id = R.string.components_section_fabs),
        icon = Icons.Filled.AutoAwesome,
    )
    ShowcaseSection {
        ShowcaseSurface {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedExtendedFloatingActionButton(
                    onClick = {},
                    visible = true,
                    expanded = true,
                    icon = IconSource.Vector(imageVector = Icons.Filled.Add),
                    text = { Text(text = stringResource(id = R.string.components_fab_extended)) },
                    ga4Event = onLogEvent("fab", "extended"),
                )
                AnimatedFloatingActionButton(
                    isVisible = true,
                    icon = IconSource.Lottie(R.raw.toolkit_add_icon, tintable = true),
                    contentDescription = iconContentDescription,
                    onClick = {},
                    ga4Event = onLogEvent("fab", "animated"),
                )
                SmallFloatingActionButton(
                    isVisible = true,
                    isExtended = true,
                    icon = IconSource.AnimatedVector(resId = DesignSystemR.drawable.anim_edit),
                    contentDescription = iconContentDescription,
                    onClick = {},
                    onLogClick = {
                        telemetry.logGa4Event(
                            onLogEvent("fab", "small"),
                        )
                    },
                )
            }
        }
    }
}
