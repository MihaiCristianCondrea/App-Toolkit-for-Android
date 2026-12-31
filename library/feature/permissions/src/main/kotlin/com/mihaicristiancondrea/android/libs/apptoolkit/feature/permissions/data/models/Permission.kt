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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.permissions.data.models

/**
 * A permission in the host's installed manifest. Android may have no metadata for its name.
 *
 * @property name Fully qualified permission name, also used as the list identity.
 * @property protection Android's base protection category when available.
 * @property label Display label from the owning package.
 * @property description Description from the owning package.
 * @property link Web page that explains the permission. Its row opens it; without one the row can't be tapped.
 */
data class Permission(
    val name: String,
    val protection: Protection,
    val label: String? = null,
    val description: String? = null,
    val link: String? = null,
) {
    /** Protection categories used to group the informational list. */
    enum class Protection { Normal, Runtime, Other }
}
