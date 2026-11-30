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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.providers

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsCategory
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsConfig
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.settings.SettingsPreference
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.R
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.ui.constants.PermissionKeys

/** Resolves the permission catalogue text in the current configuration. */
@Composable
internal fun permissionsConfig(): SettingsConfig {
    return SettingsConfig(
        title = stringResource(id = R.string.permissions),
        categories = listOf(
            SettingsCategory(
                title = stringResource(id = R.string.normal),
                preferences = listOf(
                    SettingsPreference(
                        key = PermissionKeys.ACCESS_NETWORK_STATE,
                        title = stringResource(id = R.string.access_network_state),
                        summary = stringResource(id = R.string.summary_preference_permissions_access_network_state),
                    ),
                    SettingsPreference(
                        key = PermissionKeys.AD_ID,
                        title = stringResource(id = R.string.ad_id),
                        summary = stringResource(id = R.string.summary_preference_permissions_ad_id),
                    ),
                    SettingsPreference(
                        key = PermissionKeys.BILLING,
                        title = stringResource(id = R.string.billing),
                        summary = stringResource(id = R.string.summary_preference_permissions_billing),
                    ),
                    SettingsPreference(
                        key = PermissionKeys.CHECK_LICENSE,
                        title = stringResource(id = R.string.check_license),
                        summary = stringResource(id = R.string.summary_preference_permissions_check_license),
                    ),
                    SettingsPreference(
                        key = PermissionKeys.FOREGROUND_SERVICE,
                        title = stringResource(id = R.string.foreground_service),
                        summary = stringResource(id = R.string.summary_preference_permissions_foreground_service),
                    ),
                    SettingsPreference(
                        key = PermissionKeys.INTERNET,
                        title = stringResource(id = R.string.internet),
                        summary = stringResource(id = R.string.summary_preference_permissions_internet),
                    ),
                    SettingsPreference(
                        key = PermissionKeys.WAKE_LOCK,
                        title = stringResource(id = R.string.wake_lock),
                        summary = stringResource(id = R.string.summary_preference_permissions_wake_lock),
                    ),
                ),
            ),
            SettingsCategory(
                title = stringResource(id = R.string.runtime),
                preferences = listOf(
                    SettingsPreference(
                        key = PermissionKeys.POST_NOTIFICATIONS,
                        title = stringResource(id = R.string.post_notifications),
                        summary = stringResource(id = R.string.summary_preference_permissions_post_notifications),
                    ),
                ),
            ),
        ),
    )
}
