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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.data.local

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPage
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AppOnboardingPagesDataSourceTest {
    @Test
    fun `consent is shown after quick settings and before completion`() {
        val pages = AppOnboardingPagesDataSource().pages().pages
        val keys = pages.map { page -> page.key }
        assertEquals(listOf("welcome", "theme_options", "quick_settings", "crashlytics_options", "onboarding_complete"), keys)
        assertIs<OnboardingPage.Custom>(pages[3])
    }

    @Test
    fun `welcome and quick settings are drawn by the toolkit and the rest are custom`() {
        val pages = AppOnboardingPagesDataSource().pages().pages
        assertEquals(
            listOf(true, false, true, false, false),
            pages.map { page -> page is OnboardingPage.Info },
        )
    }
}
