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
package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.providers.PrivacySettingsProvider
import org.koin.compose.getKoin
import org.koin.core.Koin

/**
 * Returns the app's bound [PrivacySettingsProvider], or one with the default links when the app
 * binds none, so screens outside `:library:feature:privacy` open the same legal URLs.
 */
@Composable
fun rememberPrivacySettingsProvider(): PrivacySettingsProvider {
    val koin: Koin = getKoin()
    return remember(koin) {
        koin.getOrNull<PrivacySettingsProvider>() ?: object : PrivacySettingsProvider {}
    }
}
