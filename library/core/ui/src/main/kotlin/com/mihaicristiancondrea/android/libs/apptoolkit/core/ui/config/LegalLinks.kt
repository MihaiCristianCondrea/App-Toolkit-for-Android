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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.config

import androidx.compose.runtime.Immutable
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks

/**
 * Legal destinations shared by privacy, startup, diagnostics, and FAQ.
 * Bind an instance in the host's Koin modules to override any default URL.
 *
 * @property privacyPolicyUrl The privacy policy opened from all four features.
 * @property termsOfServiceUrl The terms of service opened from privacy and FAQ.
 * @property codeOfConductUrl The code of conduct opened from privacy.
 * @property legalNoticesUrl The legal notices opened from privacy.
 * @property licenseUrl The software license opened from privacy.
 */
@Immutable
data class LegalLinks(
    val privacyPolicyUrl: String = AppLinks.PRIVACY_POLICY,
    val termsOfServiceUrl: String = AppLinks.TERMS_OF_SERVICE,
    val codeOfConductUrl: String = AppLinks.CODE_OF_CONDUCT,
    val legalNoticesUrl: String = AppLinks.LEGAL_NOTICES,
    val licenseUrl: String = AppLinks.GPL_V3,
)
