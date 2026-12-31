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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.extensions.openUrl
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.SettingsAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.logExternalLink
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalTelemetry
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.LegalLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.styles.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.CommonDropdownMenuItem
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.dropdowns.MoreOptionsMenu
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.analytics.FAQ_SCREEN_NAME
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.faq.ui.views.dialogs.VersionInfoAlertDialog
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.compositions.LocalShellNavigator
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.keys.LicensesScreen
import org.koin.compose.koinInject
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.R as CommonR

/**
 * Displays the help overflow actions and version dialog.
 *
 * @param versionName Host application version shown in the dialog.
 * @param showDialog Whether the version dialog is currently shown.
 * @param onShowDialogChange Requests a change to the version dialog's visibility.
 * @param style Button style for the overflow trigger.
 * @param legalLinks Terms of service and privacy policy URLs, resolved from the host graph by default.
 */
@Composable
fun FaqScreenMenuActions(
    versionName: String,
    showDialog: Boolean,
    onShowDialogChange: (Boolean) -> Unit,
    style: GeneralButtonStyle = GeneralButtonStyle.Text,
    legalLinks: LegalLinks = koinInject(),
) {
    val telemetry = LocalTelemetry.current
    val context = LocalContext.current
    val navigator = LocalShellNavigator.current

    MoreOptionsMenu(style = style) { close ->
        CommonDropdownMenuItem(
            textResId = R.string.view_in_google_play_store,
            icon = Icons.Outlined.Shop,
            onClick = {
                close()
                telemetry.logExternalLink(screen = FAQ_SCREEN_NAME, link = SettingsAnalytics.Links.PLAY_STORE)
                context.openUrl(url = "${AppLinks.PLAY_STORE_APP}${context.packageName}")
            },
        )

        CommonDropdownMenuItem(
            textResId = R.string.version_info,
            icon = Icons.Outlined.Info,
            onClick = {
                close()
                onShowDialogChange(true)
            },
        )

        CommonDropdownMenuItem(
            textResId = R.string.beta_program,
            icon = Icons.Outlined.Science,
            onClick = {
                close()
                telemetry.logExternalLink(screen = FAQ_SCREEN_NAME, link = SettingsAnalytics.Links.BETA_PROGRAM)
                context.openUrl(url = "${AppLinks.PLAY_STORE_BETA}${context.packageName}")
            },
        )

        CommonDropdownMenuItem(
            textResId = R.string.terms_of_service,
            icon = Icons.Outlined.Description,
            onClick = {
                close()
                telemetry.logExternalLink(screen = FAQ_SCREEN_NAME, link = SettingsAnalytics.Links.TERMS_OF_SERVICE)
                context.openUrl(url = legalLinks.termsOfServiceUrl)
            },
        )

        CommonDropdownMenuItem(
            textResId = R.string.privacy_policy,
            icon = Icons.Outlined.PrivacyTip,
            onClick = {
                close()
                telemetry.logExternalLink(screen = FAQ_SCREEN_NAME, link = SettingsAnalytics.Links.PRIVACY_POLICY)
                context.openUrl(url = legalLinks.privacyPolicyUrl)
            },
        )

        CommonDropdownMenuItem(
            textResId = R.string.oss_license_title,
            icon = Icons.Outlined.Balance,
            onClick = {
                close()
                navigator.navigate(key = LicensesScreen)
            },
        )
    }

    if (showDialog) {
        VersionInfoAlertDialog(
            onDismiss = { onShowDialogChange(false) },
            copyrightString = CommonR.string.copyright,
            appName = CommonR.string.app_full_name,
            versionName = versionName,
            versionString = R.string.version
        )
    }
}

