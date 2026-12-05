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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.isSystemAnimationDisabled
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.rememberPrivacySettingsProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.providers.PrivacySettingsProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.sections.InfoMessageSection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.lists.animatedItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.startup.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * The animation behind a column of the illustration and the terms. On a large window the column
 * keeps a readable width, as onboarding's pages do, centred in the rest.
 */
@Composable
internal fun StartupWelcome(
    paddingValues: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val privacySettings: PrivacySettingsProvider = rememberPrivacySettingsProvider()
    val animationsDisabled: Boolean = remember(context) { context.isSystemAnimationDisabled() }
    val layoutDirection = LocalLayoutDirection.current
    val sectionMargin: Dp = MaterialTheme.spacing.extraLargeCompact
    val listPadding = PaddingValues(
        start = paddingValues.calculateStartPadding(layoutDirection) + sectionMargin,
        top = paddingValues.calculateTopPadding() + sectionMargin,
        end = paddingValues.calculateEndPadding(layoutDirection) + sectionMargin,
        // Keeps the last item reachable above the extended Agree button.
        bottom = paddingValues.calculateBottomPadding() + sectionMargin + 88.dp,
    )
    val composition by rememberLottieComposition(
        spec = LottieCompositionSpec.RawRes(R.raw.anim_startup),
    )

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        LottieAnimation(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
            composition = composition,
            isPlaying = !animationsDisabled,
            restartOnPlay = true,
            iterations = LottieConstants.IterateForever,
            contentScale = ContentScale.Crop,
            speed = 1.2f,
        )

        LazyColumn(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxHeight()
                .widthIn(max = 640.dp),
            contentPadding = listPadding,
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            animatedItem(key = "startup_illustration") {
                AsyncImage(
                    model = R.drawable.il_startup,
                    contentDescription = null,
                )
            }
            animatedItem(key = "startup_terms") {
                InfoMessageSection(
                    message = stringResource(id = R.string.summary_browse_terms_of_service_and_privacy_policy),
                    learnMoreText = stringResource(id = CoreUiR.string.learn_more),
                    learnMoreUrl = privacySettings.privacyPolicyUrl,
                )
            }
        }
    }
}
