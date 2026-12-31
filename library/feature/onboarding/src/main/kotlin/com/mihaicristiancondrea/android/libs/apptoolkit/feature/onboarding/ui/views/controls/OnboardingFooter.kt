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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.ui.views.controls

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects.TransparentNavigationBarEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.carousel.AospPageIndicator
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.onboarding.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * Bottom bar for the onboarding pager with Back, page indicator dots, and Next or Done.
 *
 * @param pagerState Active onboarding pager state.
 * @param pageCount Total number of onboarding pages.
 * @param onNextClicked Advances to the next page, or finishes onboarding on the last page.
 * @param onBackClicked Returns to the previous page.
 * @param enabled Whether the Back and Next/Done controls accept clicks.
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun OnboardingFooter(
    pagerState: PagerState,
    pageCount: Int,
    onNextClicked: () -> Unit,
    onBackClicked: () -> Unit,
    enabled: Boolean = true,
) {
    val motion = MaterialTheme.motionScheme
    TransparentNavigationBarEffect()
    FlexibleBottomAppBar(
        contentPadding = PaddingValues(
            horizontal = MaterialTheme.spacing.large,
            vertical = MaterialTheme.spacing.small,
        ),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart,
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = pagerState.currentPage > 0,
                enter = slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = motion.defaultSpatialSpec(),
                ) + fadeIn(animationSpec = motion.defaultEffectsSpec()),
                exit = slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = motion.defaultSpatialSpec(),
                ) + fadeOut(animationSpec = motion.fastEffectsSpec()),
            ) {
                GeneralButton(
                    style = GeneralButtonStyle.Outlined,
                    enabled = enabled,
                    onClick = onBackClicked,
                    icon = IconSource.Vector(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft),
                    contentDescription = stringResource(id = R.string.back_button_content_description),
                    label = stringResource(id = R.string.back_button_text),
                )
            }
        }

        Box(
            modifier = Modifier.weight(weight = 1f),
            contentAlignment = Alignment.Center,
        ) {
            AospPageIndicator(
                pagerState = pagerState,
                dotSize = 8.dp,
            )
        }

        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .animateContentSize(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            val isLastPage = pagerState.currentPage == pageCount - 1

            GeneralButton(
                onClick = onNextClicked,
                enabled = enabled,
                modifier = Modifier.animateContentSize(),
                icon = IconSource.Vector(
                    imageVector = if (isLastPage) {
                        Icons.Filled.Check
                    } else {
                        Icons.AutoMirrored.Filled.KeyboardArrowRight
                    },
                ),
                contentDescription = if (isLastPage) {
                    stringResource(id = CoreUiR.string.done_button_content_description)
                } else {
                    stringResource(id = R.string.next_button_content_description)
                },
                label = if (isLastPage) {
                    stringResource(id = R.string.done_button_text)
                } else {
                    stringResource(id = R.string.next_button_text)
                },
            )
        }
    }
}
