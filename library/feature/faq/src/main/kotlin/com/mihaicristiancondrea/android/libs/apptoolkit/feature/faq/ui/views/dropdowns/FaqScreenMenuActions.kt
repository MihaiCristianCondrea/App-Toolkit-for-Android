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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.views.dropdowns

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shop
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.constants.links.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.extensions.context.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.IconSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.rememberPrivacySettingsProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.providers.PrivacySettingsProvider
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.CommonDropdownMenuItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.analytics.FaqActionNames
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.analytics.faqActionEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.models.AppVersionInfo
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.views.dialogs.VersionInfoAlertDialog
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.keys.LicensesScreen
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R as CoreUiR

/**
 * Displays the help overflow actions and version dialog.
 *
 * @param config Version shown in the dialog.
 * @param showDialog Whether the version dialog is currently shown.
 * @param onShowDialogChange Requests a change to the version dialog's visibility.
 * @param style Button style for the overflow trigger; defaults to standard icon button ([GeneralButtonStyle.Text]).
 */
@Composable
fun FaqScreenMenuActions(
    config: AppVersionInfo,
    showDialog: Boolean,
    onShowDialogChange: (Boolean) -> Unit,
    style: GeneralButtonStyle = GeneralButtonStyle.Text,
) {
    val telemetry = LocalTelemetry.current
    val context = LocalContext.current
    val privacySettings: PrivacySettingsProvider = rememberPrivacySettingsProvider()
    val navigator = LocalShellNavigator.current
    val showMenu = rememberSaveable { mutableStateOf(value = false) }

    val rotation by animateFloatAsState(
        targetValue = if (showMenu.value) 90f else 0f,
        label = "FaqScreenMenuRotation",
    )

    AnimatedIconButtonDirection(
        modifier = Modifier.graphicsLayer { rotationZ = rotation },
        fromRight = true,
        contentDescription = stringResource(id = CoreUiR.string.content_description_more_options),
        icon = IconSource.Vector(imageVector = Icons.Rounded.MoreVert),
        style = style,
        containerColor = if (style == GeneralButtonStyle.Tonal) {
            MaterialTheme.colorScheme.surfaceContainerHighest
        } else {
            null
        },
        onClick = { showMenu.value = true },
    )

    DropdownMenu(
        expanded = showMenu.value,
        shape = MaterialTheme.shapes.largeIncreased,
        onDismissRequest = { showMenu.value = false },
    ) {
        fun closeMenu() {
            showMenu.value = false
        }

        CommonDropdownMenuItem(
            textResId = R.string.view_in_google_play_store,
            icon = Icons.Outlined.Shop,
            onClick = {
                closeMenu()
                telemetry.logEvent(event = faqActionEvent(actionName = FaqActionNames.MENU_PLAY_STORE))
                context.openUrl(
                    url = "${AppLinks.PLAY_STORE_APP}${context.packageName}"
                )
            }
        )

        CommonDropdownMenuItem(
            textResId = R.string.version_info,
            icon = Icons.Outlined.Info,
            onClick = {
                closeMenu()
                telemetry.logEvent(event = faqActionEvent(actionName = FaqActionNames.MENU_VERSION_INFO))
                onShowDialogChange(true)
            }
        )

        CommonDropdownMenuItem(
            textResId = R.string.beta_program,
            icon = Icons.Outlined.Science,
            onClick = {
                closeMenu()
                telemetry.logEvent(event = faqActionEvent(actionName = FaqActionNames.MENU_BETA_PROGRAM))
                context.openUrl(
                    url = "${AppLinks.PLAY_STORE_BETA}${context.packageName}"
                )
            }
        )

        CommonDropdownMenuItem(
            textResId = R.string.terms_of_service,
            icon = Icons.Outlined.Description,
            onClick = {
                closeMenu()
                telemetry.logEvent(event = faqActionEvent(actionName = FaqActionNames.MENU_TERMS_OF_SERVICE))
                context.openUrl(url = privacySettings.termsOfServiceUrl)
            }
        )

        CommonDropdownMenuItem(
            textResId = R.string.privacy_policy,
            icon = Icons.Outlined.PrivacyTip,
            onClick = {
                closeMenu()
                telemetry.logEvent(event = faqActionEvent(actionName = FaqActionNames.MENU_PRIVACY_POLICY))
                context.openUrl(url = privacySettings.privacyPolicyUrl)
            }
        )

        CommonDropdownMenuItem(
            textResId = R.string.oss_license_title,
            icon = Icons.Outlined.Balance,
            onClick = {
                closeMenu()
                telemetry.logEvent(event = faqActionEvent(actionName = FaqActionNames.MENU_LICENSES))
                navigator.navigate(key = LicensesScreen)
            }
        )
    }

    if (showDialog) {
        VersionInfoAlertDialog(
            onDismiss = { onShowDialogChange(false) },
            copyrightString = CommonR.string.copyright,
            appName = CommonR.string.app_full_name,
            versionName = config.versionName.orEmpty(),
            versionString = R.string.version
        )
    }
}

