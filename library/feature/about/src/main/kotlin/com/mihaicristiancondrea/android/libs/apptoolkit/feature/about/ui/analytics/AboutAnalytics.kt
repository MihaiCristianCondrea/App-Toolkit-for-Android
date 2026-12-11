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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.about.ui.analytics

import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen

/** Reported as `unlock_achievement` the first time the version-tap easter egg is found. */
internal const val SEASONAL_THEMES_ACHIEVEMENT: String = "seasonal_themes"

/**
 * About. Its rows open Licenses, whose own screen view counts the visit, or copy build details,
 * which says nothing about the app's use, so neither is reported.
 */
internal val ABOUT_SCREEN = TrackedScreen(name = "About", className = "AboutScreen")
