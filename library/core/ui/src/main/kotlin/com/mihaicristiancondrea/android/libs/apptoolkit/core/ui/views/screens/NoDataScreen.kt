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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.icons.IconFromSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.componentEntrance
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.slots.NoDataAdContent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeVerticalSpacer
import org.koin.compose.getKoin

/**
 * Displays a placeholder screen when no data is available.
 *
 * A progress indicator with an optional [icon] is shown in the center of the
 * screen. A retry button and an ad can be toggled through [showRetry] and [showAd]
 * respectively. When [isError] is true error colors are used.
 *
 * @param text Label for the retry action button.
 * @param textMessage Message describing the empty state.
 * @param icon Icon rendered at the center of the indicator: any [IconSource], such as a drawable
 * or an animated icon. An overload takes an [ImageVector].
 * @param showRetry Whether to display the retry button.
 * @param onRetry Callback invoked when the retry button is pressed.
 * @param showAd Whether to show an ad. The bound [NoDataAdContent] decides whether one may show;
 * without a binding none does.
 * @param adContent This screen's own ad, drawn by the bound [NoDataAdContent] in place of the
 * default one and under the same rules. Null keeps the default ad.
 * @param isError Shows the indicator with error styling when true.
 * @param message The message as text, for one that is not a string resource, such as a
 * `Loadable.Failed` message. Shown instead of [textMessage] when given.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NoDataScreen(
    text: Int = R.string.try_again,
    textMessage: Int = R.string.try_again,
    icon: IconSource = IconSource.Vector(Icons.Default.Info),
    showRetry: Boolean = false,
    onRetry: () -> Unit = {},
    showAd: Boolean = true,
    isError: Boolean = false,
    paddingValues: PaddingValues = PaddingValues(),
    message: String? = null,
    adContent: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .componentEntrance()
            .padding(paddingValues)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LargeVerticalSpacer()
        Box(
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator(
                modifier = Modifier.size(size = 144.dp),
                color = if (isError) MaterialTheme.colorScheme.errorContainer else LoadingIndicatorDefaults.indicatorColor
            )

            IconFromSource(
                icon = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(size = 58.dp),
                tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer
            )
        }

        Text(
            text = message ?: stringResource(id = textMessage),
            style = MaterialTheme.typography.displaySmall.copy(textAlign = TextAlign.Center),
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
        )
        if (showRetry) {
            LargeVerticalSpacer()
            GeneralButton(
                onClick = onRetry,
                icon = IconSource.Vector(imageVector = Icons.Filled.Refresh),
                label = stringResource(id = text)
            )
        }

        LargeVerticalSpacer()

        // Only an ad that shows looks up its content, so without one this renders without Koin.
        if (showAd) {
            getKoin().getOrNull<NoDataAdContent>()?.Content(
                modifier = Modifier
                    .padding(all = MaterialTheme.spacing.medium),
                adContent = adContent,
            )
        }

        LargeVerticalSpacer()
    }
}

/** [NoDataScreen] with an [ImageVector] [icon]. */
@Composable
fun NoDataScreen(
    icon: ImageVector,
    text: Int = R.string.try_again,
    textMessage: Int = R.string.try_again,
    showRetry: Boolean = false,
    onRetry: () -> Unit = {},
    showAd: Boolean = true,
    isError: Boolean = false,
    paddingValues: PaddingValues = PaddingValues(),
    message: String? = null,
    adContent: (@Composable () -> Unit)? = null,
) {
    NoDataScreen(
        text = text,
        textMessage = textMessage,
        icon = IconSource.Vector(icon),
        showRetry = showRetry,
        onRetry = onRetry,
        showAd = showAd,
        isError = isError,
        paddingValues = paddingValues,
        message = message,
        adContent = adContent,
    )
}
