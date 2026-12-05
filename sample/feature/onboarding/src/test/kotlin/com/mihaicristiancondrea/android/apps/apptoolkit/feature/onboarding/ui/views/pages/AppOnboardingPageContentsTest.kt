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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.ui.views.pages

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.onboarding.data.local.AppOnboardingPagesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPage
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class AppOnboardingPageContentsTest {
    @Test
    fun `every custom page has a renderer and no renderer is left over`() {
        val customKeys = AppOnboardingPagesDataSource().pages().pages
            .filterIsInstance<OnboardingPage.Custom>()
            .map { page -> page.key }
        val rendererKeys = appOnboardingPageContents.contents.map { content -> content.key }

        assertEquals(customKeys.toSet(), rendererKeys.toSet())
        assertEquals(rendererKeys.size, rendererKeys.toSet().size)
    }
}
