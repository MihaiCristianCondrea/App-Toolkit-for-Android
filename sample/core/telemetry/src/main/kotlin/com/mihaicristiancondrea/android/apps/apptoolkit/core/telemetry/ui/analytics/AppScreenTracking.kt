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

package com.mihaicristiancondrea.android.apps.apptoolkit.core.telemetry.ui.analytics

/**
 * The name/class pair emitted with screen telemetry: App Toolkit's, so a screen passes its entry
 * here straight to `ScreenHost`.
 */
typealias TrackedScreen = com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.TrackedScreen

object AppScreenTracking {
    object Screens {
        val MAIN = TrackedScreen("Main", "MainScreen")
        /** The Quick Tools tab keeps its earlier name so its analytics history stays one series. */
        val QUICK_TOOLS = TrackedScreen("ToolkitTiles", "ToolkitTilesScreen")
        /** The Measure tab keeps its earlier name, Numbers, for the same reason. */
        val MEASURE = TrackedScreen("Numbers", "NumbersScreen")
        val PLAY = TrackedScreen("Play", "PlayScreen")
        val COMPONENTS = TrackedScreen("Components", "ComponentsScreen")
        val ARTICLE_DEMO = TrackedScreen("ArticleDemo", "ArticleDemoScreen")

        val all: List<TrackedScreen> = listOf(
            MAIN,
            QUICK_TOOLS,
            MEASURE,
            PLAY,
            COMPONENTS,
            ARTICLE_DEMO,
        )
    }
}
