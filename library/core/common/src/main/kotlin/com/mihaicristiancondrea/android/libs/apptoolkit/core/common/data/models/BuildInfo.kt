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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models

/**
 * The host application's build identity.
 * `corePlatformModule` binds one instance from `AppToolkitHostBuildConfig`. It leaves out secrets
 * such as the GitHub token, so features can read it freely. Bind your own instance to override it.
 *
 * @property applicationId The host's application ID.
 * @property versionName The user-visible version.
 * @property versionCode The internal version number.
 * @property isDebugBuild Whether the host is a debug build.
 */
data class BuildInfo(
    val applicationId: String,
    val versionName: String,
    val versionCode: Long,
    val isDebugBuild: Boolean,
)
