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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPage
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.states.OnboardingUiState
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentListOf

@Preview(showBackground = true)
@Composable
private fun OnboardingScreenContentPreview() {
    val pages = persistentListOf<OnboardingPage>(
        OnboardingPage.Info(
            key = "welcome",
            title = R.string.onboarding_theme_title,
            description = R.string.onboarding_theme_subtitle,
            icon = android.R.drawable.ic_dialog_info,
        ),
        OnboardingPage.Info(
            key = "final",
            title = R.string.onboarding_final_title,
            description = R.string.onboarding_final_description,
            icon = android.R.drawable.ic_dialog_info,
        ),
    )
    MaterialTheme {
        OnboardingScreenContent(
            state = OnboardingUiState(pages = pages),
            pages = pages,
            renderers = persistentMapOf(),
            onEvent = {},
        )
    }
}
