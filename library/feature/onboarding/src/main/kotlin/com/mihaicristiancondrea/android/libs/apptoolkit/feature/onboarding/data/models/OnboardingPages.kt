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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.models

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toPersistentList

/**
 * An immutable snapshot of the host's onboarding pages, in display order.
 *
 * [OnboardingPagesDataSource][com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.local.OnboardingPagesDataSource]
 * returns it and [OnboardingPagesRepository][com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.data.repositories.OnboardingPagesRepository]
 * serves it to the screen. A page the host does not list is not shown.
 *
 * @param pages Pages in display order.
 */
@Immutable
class OnboardingPages(pages: List<OnboardingPage>) {

    /** Pages in display order. */
    val pages: ImmutableList<OnboardingPage> = pages.toPersistentList()
}
