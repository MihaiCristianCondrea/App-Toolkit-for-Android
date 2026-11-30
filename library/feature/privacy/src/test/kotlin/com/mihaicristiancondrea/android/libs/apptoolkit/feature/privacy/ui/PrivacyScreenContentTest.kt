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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.utils.UiText
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.Loadable
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.contracts.PrivacyItemAction
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.models.PrivacyItem
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.models.PrivacyItemKey
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.privacy.ui.states.PrivacyUiState
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The list without its ViewModel: rows report their action and leave the handling to the screen. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36])
class PrivacyScreenContentTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `each row forwards its own action once`() {
        val actions = mutableListOf<PrivacyItemAction>()
        var retries = 0
        compose.setContent {
            MaterialTheme {
                PrivacyScreenContent(
                    state = PrivacyUiState(
                        items = Loadable.Ready(
                            value = persistentListOf(
                                PrivacyItem.Preference(
                                    key = PrivacyItemKey.PRIVACY_POLICY,
                                    title = UiText.DynamicString(content = "Privacy policy"),
                                    summary = UiText.DynamicString(content = "Policy summary"),
                                    action = PrivacyItemAction.OpenUrl(url = "https://example.com/privacy"),
                                    index = 0,
                                    count = 2,
                                ),
                                PrivacyItem.Preference(
                                    key = PrivacyItemKey.PERMISSIONS,
                                    title = UiText.DynamicString(content = "Permissions"),
                                    summary = UiText.DynamicString(content = "Permissions summary"),
                                    action = PrivacyItemAction.OpenPermissions,
                                    index = 1,
                                    count = 2,
                                ),
                            ),
                        ),
                    ),
                    onRetry = { retries += 1 },
                    onAction = { action -> actions += action },
                )
            }
        }

        compose.onNodeWithText("Privacy policy").performClick()
        compose.onNodeWithText("Permissions").performClick()

        compose.runOnIdle {
            assertEquals(
                listOf(
                    PrivacyItemAction.OpenUrl(url = "https://example.com/privacy"),
                    PrivacyItemAction.OpenPermissions,
                ),
                actions,
            )
            assertEquals(0, retries)
        }
    }
}
