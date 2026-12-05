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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.mappers

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.ui.constants.AppLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.LegalLinks
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.contracts.PrivacyItemAction
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.models.PrivacyItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.models.PrivacyItemKey
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class PrivacyMappersTest {

    private val legalLinks = LegalLinks(
        privacyPolicyUrl = "https://example.test/privacy",
        termsOfServiceUrl = "https://example.test/terms",
        codeOfConductUrl = "https://example.test/conduct",
        legalNoticesUrl = "https://example.test/legal",
        licenseUrl = "https://example.test/license",
    )

    @Test
    fun `maps the configured links into two ordered groups`() {
        val items = legalLinks.toPrivacyItems()

        assertEquals(
            listOf(
                PrivacyItemKey.HEADER_PRIVACY,
                PrivacyItemKey.PRIVACY_POLICY,
                PrivacyItemKey.TERMS_OF_SERVICE,
                PrivacyItemKey.CODE_OF_CONDUCT,
                PrivacyItemKey.PERMISSIONS,
                PrivacyItemKey.ADS,
                PrivacyItemKey.USAGE_AND_DIAGNOSTICS,
                PrivacyItemKey.HEADER_LEGAL,
                PrivacyItemKey.LEGAL_NOTICES,
                PrivacyItemKey.LICENSE,
            ),
            items.map { it.key },
        )
    }

    @Test
    fun `link rows carry the configured URLs and other rows carry their destination`() {
        val items = legalLinks.toPrivacyItems()

        assertEquals(
            PrivacyItemAction.OpenUrl(url = "https://example.test/privacy"),
            items.preference(PrivacyItemKey.PRIVACY_POLICY).action,
        )
        assertEquals(
            PrivacyItemAction.OpenUrl(url = "https://example.test/terms"),
            items.preference(PrivacyItemKey.TERMS_OF_SERVICE).action,
        )
        assertEquals(
            PrivacyItemAction.OpenUrl(url = "https://example.test/conduct"),
            items.preference(PrivacyItemKey.CODE_OF_CONDUCT).action,
        )
        assertEquals(
            PrivacyItemAction.OpenUrl(url = "https://example.test/legal"),
            items.preference(PrivacyItemKey.LEGAL_NOTICES).action,
        )
        assertEquals(
            PrivacyItemAction.OpenUrl(url = "https://example.test/license"),
            items.preference(PrivacyItemKey.LICENSE).action,
        )
        assertEquals(PrivacyItemAction.OpenPermissions, items.preference(PrivacyItemKey.PERMISSIONS).action)
        assertEquals(PrivacyItemAction.OpenAds, items.preference(PrivacyItemKey.ADS).action)
        assertEquals(
            PrivacyItemAction.OpenUsageAndDiagnostics,
            items.preference(PrivacyItemKey.USAGE_AND_DIAGNOSTICS).action,
        )
    }

    @Test
    fun `overriding one link preserves the other defaults`() {
        val links = LegalLinks(privacyPolicyUrl = "https://example.test/privacy")
        assertEquals("https://example.test/privacy", links.privacyPolicyUrl)
        assertEquals(AppLinks.TERMS_OF_SERVICE, links.termsOfServiceUrl)
        assertEquals(AppLinks.CODE_OF_CONDUCT, links.codeOfConductUrl)
        assertEquals(AppLinks.LEGAL_NOTICES, links.legalNoticesUrl)
        assertEquals(AppLinks.GPL_V3, links.licenseUrl)
        assertEquals(AppLinks.PRIVACY_POLICY, LegalLinks().privacyPolicyUrl)
    }

    @Test
    fun `each row knows its place within its own group`() {
        val items = legalLinks.toPrivacyItems()

        val policy = items.preference(PrivacyItemKey.PRIVACY_POLICY)
        assertEquals(0 to 6, policy.index to policy.count)
        val diagnostics = items.preference(PrivacyItemKey.USAGE_AND_DIAGNOSTICS)
        assertEquals(5 to 6, diagnostics.index to diagnostics.count)
        val notices = items.preference(PrivacyItemKey.LEGAL_NOTICES)
        assertEquals(0 to 2, notices.index to notices.count)
    }

    private fun List<PrivacyItem>.preference(key: String): PrivacyItem.Preference =
        first { it.key == key } as PrivacyItem.Preference
}
