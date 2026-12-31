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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.carousel

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.constants.PageIndicatorConstants
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.transformers.pageIndicatorPosition
import kotlin.math.abs

/**
 * An Android 10 Quick Settings-inspired page indicator that tracks a [PagerState] continuously.
 *
 * Unlike the original SystemUI implementation, this indicator reads the pager's continuous scroll
 * offset during the draw phase instead of maintaining a pending-transition queue, preventing stale
 * target desynchronization under rapid swipes or button jumps.
 *
 * State ownership:
 * - Callers own [pagerState], sizing, colors, and [pageDescription].
 * - Nothing is rendered when `pagerState.pageCount <= 1`.
 * - For page counts above [maxVisibleDots], the visible dots form a continuous sliding window.
 *
 * @param pagerState Shared pager state providing `pageCount`, `currentPage`, and `currentPageOffsetFraction`.
 * @param modifier Modifier applied to the indicator canvas.
 * @param dotSize Diameter of each circular dot (`> 0.dp`).
 * @param dotSpacing Horizontal gap between adjacent dots (`>= 0.dp`).
 * @param maxVisibleDots Maximum number of dots visible at once before sliding-window scrolling begins (`>= 2`).
 * @param selectedColor Fill color of the active capsule.
 * @param unselectedColor Fill color of inactive dots, defaulting to 42% of [selectedColor]'s alpha.
 * @param pageDescription Optional localized accessibility state description overriding the default English label.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AospPageIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    dotSize: Dp = 6.4.dp,
    dotSpacing: Dp = 3.2.dp,
    maxVisibleDots: Int = 7,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = selectedColor.copy(
        alpha = selectedColor.alpha * PageIndicatorConstants.AOSP_INACTIVE_ALPHA
    ),
    pageDescription: String? = null,
) {
    val pageCount = pagerState.pageCount
    if (pageCount <= 1) return

    PageIndicatorCanvas(
        pageCount = pageCount,
        selectedIndex = pagerState.currentPage,
        positionProvider = {
            pageIndicatorPosition(
                currentPage = pagerState.currentPage,
                offsetFraction = pagerState.currentPageOffsetFraction,
                pageCount = pageCount,
            )
        },
        modifier = modifier,
        dotSize = dotSize,
        dotSpacing = dotSpacing,
        maxVisibleDots = maxVisibleDots,
        selectedColor = selectedColor,
        unselectedColor = unselectedColor,
        pageDescription = pageDescription,
    )
}

/**
 * An Android 10 Quick Settings-inspired page indicator for components that manage an integer
 * [selectedIndex] rather than a [PagerState].
 *
 * State ownership:
 * - Callers own [pageCount] and [selectedIndex].
 * - Single-step transitions animate over [animationDurationMillis]; new targets interrupt in-flight
 *   animations, and multi-page jumps (`abs(delta) > 1`) snap directly to the destination.
 *
 * @param pageCount Total number of pages. Nothing is rendered when `pageCount <= 1`.
 * @param selectedIndex Zero-based active page index, clamped to `0 until pageCount`.
 * @param modifier Modifier applied to the indicator canvas.
 * @param dotSize Diameter of each circular dot (`> 0.dp`).
 * @param dotSpacing Horizontal gap between adjacent dots (`>= 0.dp`).
 * @param maxVisibleDots Maximum number of dots visible at once before sliding-window scrolling begins (`>= 2`).
 * @param animationDurationMillis Duration in milliseconds for single-step page transitions (`>= 0`).
 * @param selectedColor Fill color of the active capsule.
 * @param unselectedColor Fill color of inactive dots, defaulting to 42% of [selectedColor]'s alpha.
 * @param pageDescription Optional localized accessibility state description overriding the default English label.
 */
@Composable
fun AospPageIndicator(
    pageCount: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    dotSize: Dp = 6.4.dp,
    dotSpacing: Dp = 3.2.dp,
    maxVisibleDots: Int = 7,
    animationDurationMillis: Int = PageIndicatorConstants.AOSP_ANIMATION_DURATION,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = selectedColor.copy(
        alpha = selectedColor.alpha * PageIndicatorConstants.AOSP_INACTIVE_ALPHA
    ),
    pageDescription: String? = null,
) {
    if (pageCount <= 1) return

    require(animationDurationMillis >= 0)

    val selectedPage = selectedIndex.coerceIn(0, pageCount - 1)

    key(pageCount) {
        val animatedPosition = remember {
            Animatable(selectedPage.toFloat())
        }

        var previousTarget by remember {
            mutableIntStateOf(selectedPage)
        }

        LaunchedEffect(selectedPage, animationDurationMillis) {
            val isLargeJump = abs(selectedPage - previousTarget) > 1
            previousTarget = selectedPage

            if (isLargeJump || animationDurationMillis == 0) {
                animatedPosition.snapTo(selectedPage.toFloat())
            } else {
                animatedPosition.animateTo(
                    targetValue = selectedPage.toFloat(),
                    animationSpec = tween(
                        durationMillis = animationDurationMillis,
                        easing = FastOutSlowInEasing,
                    ),
                )
            }
        }

        PageIndicatorCanvas(
            pageCount = pageCount,
            selectedIndex = selectedPage,
            positionProvider = { animatedPosition.value },
            modifier = modifier,
            dotSize = dotSize,
            dotSpacing = dotSpacing,
            maxVisibleDots = maxVisibleDots,
            selectedColor = selectedColor,
            unselectedColor = unselectedColor,
            pageDescription = pageDescription,
        )
    }
}
