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
package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.extensions

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.BuildInfo

/**
 * Whether a consent choice the person has not made yet counts as granted: in release builds yes,
 * in debug builds no, so development traffic stays out of analytics until someone opts in.
 *
 * The one place this policy is decided. The consent repository applies it at startup and the
 * diagnostics settings show and save it, so both always agree. Only an unset choice is affected:
 * a failed or timed-out consent request changes nothing.
 */
val BuildInfo.grantsUnsetConsent: Boolean
    get() = !isDebugBuild
