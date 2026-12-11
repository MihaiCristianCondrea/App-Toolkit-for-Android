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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.styles

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.features.reactiontest.states.ReactionTestPhase
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.models.ToolAccent
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.ToolCardDefaults
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.isDark
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.toolAccentScheme
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.ui.styles.toolColorScheme
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ReactionTestColorsTest {
    private val schemes = listOf(lightColorScheme(), darkColorScheme()).flatMap { host ->
        val tool = toolColorScheme(host)
        listOf(host, tool) + ToolAccent.entries.map {
            toolAccentScheme(host = tool, colors = ToolCardDefaults.colors(accent = it, dark = tool.isDark()))
        }
    }

    @Test fun signalStaysGreenInEveryThemeAndAccent() {
        for (scheme in schemes) {
            assertEquals(Color(0xFF2E7D32), reactionContainerColor(ReactionTestPhase.Signal, scheme))
            assertEquals(Color.White, reactionContentColor(ReactionTestPhase.Signal, scheme))
        }
    }

    @Test fun waitingAndFalseStartUseTheErrorRoles() {
        for (scheme in schemes) {
            assertEquals(scheme.errorContainer.copy(alpha = .3f), reactionContainerColor(ReactionTestPhase.Waiting, scheme))
            assertEquals(scheme.errorContainer, reactionContainerColor(ReactionTestPhase.FalseStart, scheme))
            assertEquals(scheme.onErrorContainer, reactionContentColor(ReactionTestPhase.FalseStart, scheme))
        }
    }

    @Test fun idleAndResultFollowTheScheme() {
        for (scheme in schemes) {
            assertEquals(scheme.surfaceContainerHigh, reactionContainerColor(ReactionTestPhase.Idle, scheme))
            assertEquals(scheme.primaryContainer, reactionContainerColor(ReactionTestPhase.Result, scheme))
            assertEquals(scheme.onPrimaryContainer, reactionContentColor(ReactionTestPhase.Result, scheme))
        }
    }
}
