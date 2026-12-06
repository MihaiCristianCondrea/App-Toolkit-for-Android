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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.transformers

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Share
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconLoopTrigger
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconReplayMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class IconSourceTransformerTest {

    private val shareVector = IconSource.Vector(Icons.Rounded.Share)
    private val shareAnimated = IconSource.AnimatedVector(resId = 1)
    private val settingsResource = IconSource.Resource(resId = 2)
    private val settingsVector = IconSource.Vector(Icons.Outlined.Settings)

    @Test
    fun `vector icon with animated selected icon stays static until it is clicked`() {
        assertEquals(
            shareVector,
            resolveIconSource(
                icon = shareVector,
                selectedIcon = shareAnimated,
                selected = false,
                interacted = false,
            )
        )
        assertEquals(
            shareAnimated,
            resolveIconSource(
                icon = shareVector,
                selectedIcon = shareAnimated,
                selected = false,
                interacted = true,
            )
        )
    }

    @Test
    fun `animated only icon is used for both states`() {
        assertEquals(
            shareAnimated,
            resolveIconSource(
                icon = shareAnimated,
                selectedIcon = shareAnimated,
                selected = false,
            )
        )
        assertEquals(
            shareAnimated,
            resolveIconSource(
                icon = shareAnimated,
                selectedIcon = shareAnimated,
                selected = true,
            )
        )
    }

    @Test
    fun `static icons are swapped on selection only`() {
        assertEquals(
            settingsResource,
            resolveIconSource(
                icon = settingsResource,
                selectedIcon = settingsVector,
                selected = false,
                interacted = true,
            )
        )
        assertEquals(
            settingsVector,
            resolveIconSource(
                icon = settingsResource,
                selectedIcon = settingsVector,
                selected = true,
            )
        )
    }

    @Test
    fun `animations do not loop unless a caller opts in`() {
        assertFalse(shareAnimated.loop)
        assertFalse(IconSource.Lottie(resId = 3).loop)
        assertFalse(IconSource.animated(resId = 3).loop)
    }

    @Test
    fun `looping is independent from the replay mode`() {
        val restartLoop = IconSource.AnimatedVector(resId = 3, loop = true)
        val reverseLoop = IconSource.AnimatedVector(
            resId = 3,
            replayMode = IconReplayMode.Reverse,
            loop = true,
        )

        assertTrue(restartLoop.loop)
        assertEquals(IconReplayMode.Restart, restartLoop.replayMode)
        assertTrue(reverseLoop.loop)
        assertEquals(IconReplayMode.Reverse, reverseLoop.replayMode)
        assertTrue(IconSource.animated(resId = 3, loop = true).loop)
        assertTrue(
            IconSource.Lottie(
                resId = 3,
                replayMode = IconReplayMode.Reverse,
                loop = true,
            ).loop
        )
    }

    @Test
    fun `a loop starts as soon as it is composed unless it waits for an interaction`() {
        val immediate = IconSource.AnimatedVector(resId = 3, loop = true)
        val onInteraction = IconSource.Lottie(
            resId = 3,
            loop = true,
            loopTrigger = IconLoopTrigger.OnInteraction,
        )

        assertEquals(IconLoopTrigger.Immediately, immediate.loopTrigger)
        assertTrue(shouldLoopIcon(icon = immediate, interacted = false))
        assertTrue(shouldLoopIcon(icon = immediate, interacted = true))
        assertFalse(shouldLoopIcon(icon = onInteraction, interacted = false))
        assertTrue(shouldLoopIcon(icon = onInteraction, interacted = true))
    }

    @Test
    fun `an icon that does not loop never loops, whatever its trigger says`() {
        val notLooping = IconSource.AnimatedVector(
            resId = 3,
            loopTrigger = IconLoopTrigger.OnInteraction,
        )

        assertFalse(shouldLoopIcon(icon = notLooping, interacted = true))
        assertFalse(shouldLoopIcon(icon = shareAnimated, interacted = true))
        assertFalse(shouldLoopIcon(icon = shareVector, interacted = true))
        assertFalse(shouldLoopIcon(icon = settingsResource, interacted = true))
    }

    @Test
    fun `a looping icon is still resolved by selection and interaction`() {
        val looping = IconSource.AnimatedVector(resId = 3, loop = true)

        assertEquals(
            shareVector,
            resolveIconSource(
                icon = shareVector,
                selectedIcon = looping,
                selected = false,
                interacted = false,
            )
        )
        assertEquals(
            looping,
            resolveIconSource(
                icon = shareVector,
                selectedIcon = looping,
                selected = true,
            )
        )
    }

    @Test
    fun `animated icons restart their animation on a repeated click by default`() {
        assertEquals(IconReplayMode.Restart, shareAnimated.replayMode)
        assertEquals(
            IconReplayMode.Restart,
            IconSource.animated(resId = 3).replayMode,
        )
        assertEquals(
            IconReplayMode.Reverse,
            IconSource.AnimatedVector(
                resId = 3,
                replayMode = IconReplayMode.Reverse,
            ).replayMode,
        )
    }
}
