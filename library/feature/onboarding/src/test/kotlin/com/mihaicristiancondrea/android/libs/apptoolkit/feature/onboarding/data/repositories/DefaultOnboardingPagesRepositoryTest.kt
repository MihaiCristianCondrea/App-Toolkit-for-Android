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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.OnboardingPagesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPage
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models.OnboardingPages
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class DefaultOnboardingPagesRepositoryTest {

    @Test
    fun `pages returns the pages of the data source unchanged`() {
        val pages = OnboardingPages(
            pages = listOf(
                OnboardingPage.Info(
                    key = "welcome",
                    title = 1,
                    description = 2,
                    icon = 3,
                ),
                OnboardingPage.Custom(key = "theme"),
            ),
        )
        val repository = DefaultOnboardingPagesRepository(
            dataSource = object : OnboardingPagesDataSource {
                override fun pages(): OnboardingPages = pages
            },
        )

        assertSame(pages, repository.pages())
        assertEquals(listOf("welcome", "theme"), repository.pages().pages.map { it.key })
    }
}
