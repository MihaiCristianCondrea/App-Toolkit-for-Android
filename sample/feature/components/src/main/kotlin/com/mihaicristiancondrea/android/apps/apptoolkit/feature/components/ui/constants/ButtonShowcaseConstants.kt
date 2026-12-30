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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.ui.constants

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.components.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.ButtonMeasurements
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** What the button showcase lists. */
internal object ButtonShowcaseConstants {
    /** Every expressive size class, in ascending order, paired with its label. */
    val SIZES: ImmutableList<Pair<ButtonMeasurements, Int>> = persistentListOf(
        ButtonMeasurements.ExtraSmall to R.string.components_button_size_extra_small,
        ButtonMeasurements.Small to R.string.components_button_size_small,
        ButtonMeasurements.Medium to R.string.components_button_size_medium,
        ButtonMeasurements.Large to R.string.components_button_size_large,
        ButtonMeasurements.ExtraLarge to R.string.components_button_size_extra_large,
    )
}
