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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.compositions.LocalContentPadding
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.layouts.FadedActionArea
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.actionEntrance

/**
 * The layout of a page that says how something stands instead of showing its content, such as
 * "Nothing to clean" or a missing permission: [content] is centred, at most 420 dp wide, and scrolls
 * when it does not fit.
 * Start it with a `StatusHero`, and let cards under it enter with `Modifier.statusCardEntrance`.
 *
 * ```
 * StatusPage(action = { GeneralButton(onClick = onDone, label = doneLabel) }) {
 *     StatusHero(title = title, message = message) { entrance -> Illustration(entrance) }
 * }
 * ```
 *
 * @param contentPadding Scrolls with the content, for bars it passes behind. The system navigation
 * bar and the keyboard are added when nothing around the page has made room for them.
 * @param action The page's main button. It stays at the bottom, above those bars, and the content
 * fades out under it.
 */
@Composable
fun StatusPage(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = LocalContentPadding.current,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var actionAreaHeight by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    start = MaterialTheme.spacing.large,
                    end = MaterialTheme.spacing.large,
                    top = MaterialTheme.spacing.large,
                    bottom = if (action != null) actionAreaHeight else MaterialTheme.spacing.large,
                )
                .wrapContentWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content,
        )
        if (action != null) {
            Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                FadedActionArea(
                    modifier = Modifier.onSizeChanged { size -> actionAreaHeight = with(density) { size.height.toDp() } },
                    contentPadding = PaddingValues(
                        start = MaterialTheme.spacing.large,
                        end = MaterialTheme.spacing.large,
                        top = MaterialTheme.spacing.extraLarge,
                        bottom = MaterialTheme.spacing.medium,
                    ),
                ) {
                    Box(modifier = Modifier.actionEntrance()) { action() }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(bottom = contentPadding.calculateBottomPadding())
                        .navigationBarsPadding()
                        .imePadding(),
                )
            }
        }
    }
}
