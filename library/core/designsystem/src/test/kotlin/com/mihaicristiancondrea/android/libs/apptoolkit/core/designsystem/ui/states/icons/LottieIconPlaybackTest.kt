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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.states.icons

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconReplayMode
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers.resolveIconSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LottieIconPlaybackTest {
    @Test
    fun `restart always targets forward including rapid clicks`() {
        val state = LottieIconPlayback(false)
        assertEquals(
            LottiePlaybackTarget(0f, false),
            state.target(false, 0, IconReplayMode.Restart)
        )
        for (click in 1..3) {
            assertEquals(
                LottiePlaybackTarget(1f, true),
                state.target(false, click, IconReplayMode.Restart)
            )
        }
        assertEquals(
            LottiePlaybackTarget(1f, false),
            state.target(false, 3, IconReplayMode.Restart)
        )
    }

    @Test
    fun `reverse is opt in and alternates direction`() {
        val state = LottieIconPlayback(false)
        assertEquals(
            LottiePlaybackTarget(1f, false),
            state.target(false, 1, IconReplayMode.Reverse)
        )
        assertEquals(
            LottiePlaybackTarget(0f, false),
            state.target(false, 2, IconReplayMode.Reverse)
        )
    }

    @Test
    fun `selection changes restore endpoint without replay`() {
        val state = LottieIconPlayback(false)
        state.target(true, 1, IconReplayMode.Restart)
        assertEquals(
            LottiePlaybackTarget(0f, false),
            state.target(false, 1, IconReplayMode.Restart)
        )
        assertEquals(
            LottiePlaybackTarget(1f, false),
            state.target(true, 1, IconReplayMode.Restart)
        )
    }

    @Test
    fun `loading after clicks starts latest replay and initial selection rests`() {
        val state = LottieIconPlayback(true)
        assertEquals(
            LottiePlaybackTarget(1f, false),
            state.target(true, 0, IconReplayMode.Restart)
        )
        assertEquals(
            LottiePlaybackTarget(1f, true),
            state.target(true, 3, IconReplayMode.Restart)
        )
    }

    @Test
    fun `lottie selected icon is resolved after interaction and defaults to restart`() {
        val static = IconSource.Resource(1)
        val animated = IconSource.Lottie(2)
        assertEquals(IconReplayMode.Restart, animated.replayMode)
        assertEquals(static, resolveIconSource(static, animated, false))
        assertEquals(
            animated, resolveIconSource(
                static, animated,
                selected = false,
                interacted = true
            )
        )
        assertEquals(animated, resolveIconSource(static, animated, true))
    }
}
