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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.isSystemAnimationDisabled
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.StatusEntranceConstants
import kotlin.math.roundToInt

/** Brings the illustration of a status page in, once: it fades, grows and settles from just below. */
@Composable
fun Modifier.popEntrance(): Modifier {
    val progress by entranceProgress(
        tween(durationMillis = StatusEntranceConstants.POP_DURATION_MILLIS, easing = StatusEntranceConstants.OVERSHOOT_EASING),
    )
    return graphicsLayer {
        alpha = progress.coerceIn(0f, 1f)
        scaleX = 0.9f + 0.1f * progress
        scaleY = scaleX
        translationY = (1f - progress) * 10.dp.toPx()
    }
}

/** Lets a text, a card or a bar rise into place, once, after [delayMillis]. */
@Composable
fun Modifier.riseEntrance(delayMillis: Int = 0): Modifier {
    val progress by entranceProgress(
        tween(
            durationMillis = StatusEntranceConstants.RISE_DURATION_MILLIS,
            delayMillis = delayMillis,
            easing = StatusEntranceConstants.EMPHASIZED_EASING,
        ),
    )
    return graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * 18.dp.toPx()
    }
}

/** Lets the cards under the texts of a status page rise one after another, by their [order], once the texts are in. */
@Composable
fun Modifier.statusCardEntrance(order: Int): Modifier =
    riseEntrance(delayMillis = StatusEntranceConstants.CARDS_DELAY_MILLIS + order * StatusEntranceConstants.CARD_STAGGER_MILLIS)

/** Brings the main button of a status page in, once: it fades in place and settles to its size. */
@Composable
internal fun Modifier.actionEntrance(): Modifier {
    val motion = MaterialTheme.motionScheme
    val opacity by entranceProgress(motion.defaultEffectsSpec())
    val size by entranceProgress(motion.defaultSpatialSpec())
    return graphicsLayer {
        alpha = opacity
        scaleX = 0.94f + 0.06f * size
        scaleY = scaleX
    }
}

/**
 * Opens a card that arrives after its page, such as an ad, to its full height, so what is around it
 * glides away instead of jumping. Without [enabled] the card is there at once.
 */
@Composable
fun Modifier.openEntrance(enabled: Boolean): Modifier {
    if (!enabled) return this
    val progress by entranceProgress(
        tween(durationMillis = StatusEntranceConstants.RISE_DURATION_MILLIS, easing = StatusEntranceConstants.EMPHASIZED_EASING),
    )
    return graphicsLayer {
        alpha = progress
        clip = true
    }.layout { measurable, constraints ->
        val card = measurable.measure(constraints)
        layout(width = card.width, height = (card.height * progress).roundToInt()) { card.place(x = 0, y = 0) }
    }
}

/**
 * From 0 to 1 as the caller enters the composition, or 1 at once while the system's animations are
 * off. It is saved with the page, so rotating the phone or coming back does not play it again.
 */
@Composable
private fun entranceProgress(animationSpec: AnimationSpec<Float>): State<Float> {
    val animationsOff = LocalContext.current.isSystemAnimationDisabled()
    var entered by rememberSaveable(animationsOff) { mutableStateOf(animationsOff) }
    LaunchedEffect(animationsOff) { entered = true }
    return animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = if (animationsOff) snap() else animationSpec,
        label = "StatusEntrance",
    )
}
