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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.transformers

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.settings.ui.features.search.constants.SettingsSearchConstants
import java.text.Normalizer
import java.util.Locale

/**
 * Lower case, without accents, so "ecran" finds "Écran". Uses [Locale.ROOT] after NFD
 * decomposition so uppercase `I` folds consistently across locales such as Turkish.
 */
internal fun String.normalizedForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(regex = SettingsSearchConstants.COMBINING_MARKS, replacement = "")
        .lowercase(locale = Locale.ROOT)
        .trim()
