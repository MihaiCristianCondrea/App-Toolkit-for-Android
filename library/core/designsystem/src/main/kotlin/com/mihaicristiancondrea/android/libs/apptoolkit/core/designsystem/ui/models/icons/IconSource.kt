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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Artwork for an icon slot.
 *
 * [Vector], [Resource], and [Bitmap] describe static artwork. [AnimatedVector] and [Lottie]
 * also describe playback. A selectable component can use a separate source for each state.
 */
@Immutable
sealed interface IconSource {

    /** Playback options shared by animated-vector and Lottie artwork. */
    sealed interface Animated : IconSource {
        /** Whether the icon initially rests on its last frame. */
        val atEnd: Boolean

        /** The playback direction and reset behavior for one replay or loop cycle. */
        val replayMode: IconReplayMode

        /** Whether playback repeats continuously after [loopTrigger]. */
        val loop: Boolean

        /** When continuous playback starts. Used when [loop] is enabled. */
        val loopTrigger: IconLoopTrigger
    }

    /**
     * Icon backed by a Compose [ImageVector], for example a Material icon.
     */
    @Immutable
    data class Vector(val imageVector: ImageVector) : IconSource

    /**
     * Icon backed by a static drawable or vector XML resource. Nothing about it animates.
     */
    @Immutable
    data class Resource(@param:DrawableRes val resId: Int) : IconSource

    /**
     * Icon backed by a runtime Compose [ImageBitmap]. Nothing about it animates.
     *
     * This source is intended for artwork that is not known as a compile-time drawable resource,
     * such as an application icon resolved at runtime. Artwork keeps its original colors by
     * default. Set [tintable] only for monochrome imagery that should follow the host component's
     * content color.
     *
     * Callers own creation and lifetime of the bitmap. Convert mutable Android objects such as a
     * `Drawable` at the application boundary instead of storing them in this immutable icon model.
     */
    @Immutable
    data class Bitmap(
        val imageBitmap: ImageBitmap,
        val tintable: Boolean = false,
    ) : IconSource

    /**
     * Icon backed by an Animated Vector Drawable.
     *
     * The drawable is expected to declare exactly two states, the first and the last frame, the way
     * `androidx.compose.animation.graphics` reads an `animated-vector`. Components play it forward
     * when they are clicked or become selected, and back to the first frame when they lose
     * selection.
     *
     * @property resId The `animated-vector` resource.
     * @property atEnd Frame the drawable rests on while the component is neither selected nor
     *   clicked. `false`, the default, rests on the first frame.
     * @property replayMode What a repeated click does once the animation already ran. Defaults to
     *   [IconReplayMode.Restart].
     * @property loop Whether the drawable animates continuously. Defaults to `false`, which keeps
     *   the click driven playback. The cycle follows [replayMode].
     * @property loopTrigger What starts a declared [loop]. Defaults to
     *   [IconLoopTrigger.Immediately], which plays as soon as the icon is composed.
     */
    @Immutable
    data class AnimatedVector(
        @param:DrawableRes val resId: Int,
        override val atEnd: Boolean = false,
        override val replayMode: IconReplayMode = IconReplayMode.Restart,
        override val loop: Boolean = false,
        override val loopTrigger: IconLoopTrigger = IconLoopTrigger.Immediately,
    ) : Animated

    /**
     * Bundled Lottie JSON in `res/raw`. Plays once per interaction unless [loop] is set, in which
     * case [loopTrigger] decides whether the loop starts on its own or on the first interaction.
     * Artwork retains its authored colors; the renderer's tint applies only when [tintable] is true.
     * Prefer small vector-only compositions for navigation and button icons.
     */
    @Immutable
    data class Lottie(
        @param:RawRes val resId: Int,
        override val atEnd: Boolean = false,
        override val replayMode: IconReplayMode = IconReplayMode.Restart,
        val tintable: Boolean = false,
        override val loop: Boolean = false,
        override val loopTrigger: IconLoopTrigger = IconLoopTrigger.Immediately,
    ) : Animated

    companion object {
        /** Creates a static Compose vector source. */
        fun of(imageVector: ImageVector): IconSource = Vector(imageVector = imageVector)

        /** Creates a static Android drawable source. */
        fun of(@DrawableRes resId: Int): IconSource = Resource(resId = resId)

        /** Creates a bitmap source. By default, the original colors are preserved. */
        fun of(imageBitmap: ImageBitmap, tintable: Boolean = false): IconSource =
            Bitmap(imageBitmap = imageBitmap, tintable = tintable)


        /** Creates an animated-vector source with optional continuous playback. */
        fun animated(
            @DrawableRes resId: Int,
            atEnd: Boolean = false,
            replayMode: IconReplayMode = IconReplayMode.Restart,
            loop: Boolean = false,
            loopTrigger: IconLoopTrigger = IconLoopTrigger.Immediately,
        ): AnimatedVector = AnimatedVector(
            resId = resId,
            atEnd = atEnd,
            replayMode = replayMode,
            loop = loop,
            loopTrigger = loopTrigger,
        )
    }
}
