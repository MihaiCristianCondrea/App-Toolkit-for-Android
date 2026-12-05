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

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.R
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppDetails
import com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog.data.models.AppSummary
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.adapters.AppActionLauncher
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.models.AppInfoChipUi
import com.mihaicristiancondrea.android.apps.apptoolkit.feature.apps.ui.transformers.toDisplayRatio
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.AppVersionMetadata
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.views.modifiers.bounceClick
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.size.size
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButton
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.ExtraSmallVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.LargeVerticalSpacer
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.spacers.MediumHorizontalSpacer
import kotlinx.coroutines.launch

/**
 * Content of the app details sheet: header, install actions, metadata chips, the quick-action grid
 * (which owns the sheet's ad placement), then the description and screenshots once [appDetails]
 * has loaded. `AppDetails.links` is parsed but not shown.
 *
 * @param appDetails the loaded details, or null while they load or after they fail.
 * @param isAppInstalled whether the app is installed; null while that is still being checked.
 * @param installedVersionInfo the installed version, shown beside the latest one.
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
    installedVersionInfo: AppVersionMetadata?,
    actionLauncher: AppActionLauncher,
    onOpenAppClick: () -> Unit,
    onPlayStoreClick: () -> Unit,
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
            appInfo = appInfo,
            isAppInstalled = isAppInstalled,
            actionLauncher = actionLauncher,
            onOpenAppClick = onOpenAppClick,
            onPlayStoreClick = onPlayStoreClick,
        )
        LargeVerticalSpacer()
        AppMetadataChips(
            appInfo = appInfo,
            appDetails = appDetails,
            isAppInstalled = isAppInstalled,
            installedVersionInfo = installedVersionInfo,
        )
        LargeVerticalSpacer()
        AppDetailsQuickActions(
            appInfo = appInfo,
            isFavorite = isFavorite,
            isAppInstalled = isAppInstalled,
            actionLauncher = actionLauncher,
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

@Composable
private fun AppDetailsHeader(
    appInfo: AppSummary,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        Card(shape = MaterialTheme.shapes.large) {
            AsyncImage(
                model = appInfo.iconUrl,
                contentDescription = appInfo.name,
                modifier = Modifier.size(96.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = appInfo.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = appInfo.packageName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            appInfo.shortDescription.takeIf(String::isNotBlank)?.let { shortDescription ->
                Text(
                    text = shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AppDetailsActions(
    appInfo: AppSummary,
    isAppInstalled: Boolean?,
    actionLauncher: AppActionLauncher,
    onOpenAppClick: () -> Unit,
    onPlayStoreClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.large),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (isAppInstalled) {
            true -> {
                GeneralButton(
                    style = GeneralButtonStyle.Outlined,
                    onClick = { actionLauncher.shareApp(appInfo.packageName, appInfo.name) },
                    icon = IconSource.Vector(imageVector = Icons.Outlined.Share),
                    label = stringResource(id = R.string.app_details_share),
                    modifier = Modifier.weight(1f),
                )
                GeneralButton(
                    onClick = {
                        onOpenAppClick()
                        scope.launch { actionLauncher.openApp(appInfo.packageName) }
                    },
                    icon = IconSource.Vector(imageVector = Icons.AutoMirrored.Outlined.OpenInNew),
                    label = stringResource(id = R.string.app_details_open_app),
                    modifier = Modifier.weight(1f),
                )
            }

            false -> {
                Spacer(modifier = Modifier.weight(1f))
                Image(
                    painter = painterResource(id = R.drawable.get_it_on_google_play),
                    contentDescription = stringResource(R.string.app_details_view_on_play_store),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(MaterialTheme.size.extraExtraLarge)
                        .bounceClick()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            onPlayStoreClick()
                            actionLauncher.openPlayStore(appInfo.packageName)
                        },
                )
            }

            null -> {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularWavyProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun AppMetadataChips(
    appInfo: AppSummary,
    appDetails: AppDetails?,
    isAppInstalled: Boolean?,
    installedVersionInfo: AppVersionMetadata?,
) {
    val chipItems = listOfNotNull(
        AppInfoChipUi(
            icon = Icons.Outlined.CheckBox,
            label = when (isAppInstalled) {
                true -> stringResource(id = R.string.app_details_installed)
                false -> stringResource(id = R.string.app_details_not_installed)
                null -> stringResource(id = R.string.app_details_checking_install_state)
            },
        ),
        appInfo.category?.label?.takeIf { it.isNotBlank() }?.let { category ->
            AppInfoChipUi(icon = Icons.Outlined.Category, label = category)
        },
        installedVersionInfo?.versionName?.takeIf { it.isNotBlank() }?.let { versionName ->
            AppInfoChipUi(
                icon = Icons.Outlined.Verified,
                label = stringResource(id = R.string.app_details_version, versionName),
            )
        },
        appDetails?.latestVersion?.versionName?.takeIf { it.isNotBlank() }?.let { versionName ->
            AppInfoChipUi(icon = Icons.Outlined.Verified, label = versionName)
        },
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.large),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        items(chipItems) { chipItem ->
            AppInfoChip(icon = chipItem.icon, label = chipItem.label)
        }
    }
}

@Composable
private fun AppInfoChip(
    icon: ImageVector,
    label: String,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = MaterialTheme.spacing.medium,
                vertical = MaterialTheme.spacing.small,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AppSection(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    LargeVerticalSpacer()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.large),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null)
            MediumHorizontalSpacer()
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        ExtraSmallVerticalSpacer()
        content()
    }
}
