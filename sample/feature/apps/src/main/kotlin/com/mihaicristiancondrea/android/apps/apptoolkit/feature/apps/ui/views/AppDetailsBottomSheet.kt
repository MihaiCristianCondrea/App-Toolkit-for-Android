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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppDetails
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.transformers.toDisplayRatio
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * Content of the app details sheet: header, install actions, metadata chips, the quick-action grid
 * (which owns the sheet's ad placement), then the description and screenshots once [appDetails]
 * has loaded. `AppDetails.links` is parsed but not shown.
 *
 * @param appDetails the loaded details, or null while they load or after they fail.
 * @param isAppInstalled whether the app is installed; null while that is still being checked.
 * @param installedVersionName the installed version, shown beside the latest one.
 * @param onRetryDetails called from the retry button shown when [hasDetailsError] is true.
 */
@Composable
fun AppDetailsBottomSheet(
    appInfo: AppSummary,
    appDetails: AppDetails?,
    isDetailsLoading: Boolean,
    hasDetailsError: Boolean,
    isFavorite: Boolean,
    isAppInstalled: Boolean?,
    installedVersionName: String?,
    onOpenAppClick: () -> Unit,
    onPlayStoreClick: () -> Unit,
    onShareClick: () -> Unit,
    onOpenNotificationsClick: () -> Unit,
    onOpenAppInfoClick: () -> Unit,
    onCopyPackageClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onRetryDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LargeVerticalSpacer()
        AppDetailsHeader(
            appInfo = appInfo,
        )
        LargeVerticalSpacer()
        AppDetailsActions(
            isAppInstalled = isAppInstalled,
            onShareClick = onShareClick,
            onOpenAppClick = onOpenAppClick,
            onPlayStoreClick = onPlayStoreClick,
        )
        LargeVerticalSpacer()
        AppMetadataChips(
            appInfo = appInfo,
            appDetails = appDetails,
            isAppInstalled = isAppInstalled,
            installedVersionName = installedVersionName,
        )
        LargeVerticalSpacer()
        AppDetailsQuickActions(
            isFavorite = isFavorite,
            isAppInstalled = isAppInstalled,
            onOpenNotificationsClick = onOpenNotificationsClick,
            onOpenAppInfoClick = onOpenAppInfoClick,
            onPlayStoreClick = onPlayStoreClick,
            onCopyPackageClick = onCopyPackageClick,
            onFavoriteClick = onFavoriteClick,
        )

        when {
            isDetailsLoading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.extraLarge),
                contentAlignment = Alignment.Center,
            ) {
                CircularWavyProgressIndicator()
            }

            hasDetailsError -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                Text(text = stringResource(id = R.string.error_failed_to_load_apps))
                GeneralButton(
                    onClick = onRetryDetails,
                    label = stringResource(id = CoreUiR.string.try_again),
                )
            }
        }
        if (appDetails?.description?.isNotEmpty() == true) {
            AppSection(
                title = stringResource(id = R.string.app_details_about_title),
                icon = Icons.Outlined.Info,
            ) {
                Text(
                    text = appDetails.description,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        if (!appDetails?.screenshots.isNullOrEmpty()) {
            LargeVerticalSpacer()
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(id = R.string.app_details_screenshots_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
                )
                LargeVerticalSpacer()
                LazyRow(
                    contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.large),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
                ) {
                    items(appDetails.screenshots) { screenshot ->
                        Card(shape = MaterialTheme.shapes.large) {
                            AsyncImage(
                                model = screenshot.url,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .height(240.dp)
                                    .aspectRatio(screenshot.aspectRatio.toDisplayRatio())
                                    .clip(MaterialTheme.shapes.large),
                            )
                        }
                    }
                }
            }
        }
        LargeVerticalSpacer()
    }
}
