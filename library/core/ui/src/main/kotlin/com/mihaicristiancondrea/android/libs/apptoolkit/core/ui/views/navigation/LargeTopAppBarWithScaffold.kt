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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TwoRowsTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.icons.ToolkitIcon
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.spacing.spacing
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.AnimatedIconButtonDirection
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.buttons.GeneralButtonStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.shell.LocalPageSnackbarHostState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.DefaultSnackbarHost
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.LocalScaffoldSnackbars
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.snackbar.ScaffoldSnackbars

/**
 * Provides a scaffold with a Material 3 large collapsing top app bar, back navigation, and
 * optional actions.
 *
 * State ownership:
 * - Callers own the title text, navigation callback, top-bar actions, and body content.
 * - Callers can provide [snackbarHostState] and [scrollBehavior] to integrate with screen-level state.
 *
 * Behavior:
 * - The default [scrollBehavior] is [TopAppBarDefaults.exitUntilCollapsedScrollBehavior], so the
 *   top app bar collapses as content scrolls.
 * - A default empty lambda is used when [floatingActionButton] is not provided.
 *
 * Usage note:
 * - Pass [content] that applies the provided [PaddingValues] to avoid overlap with the top app bar.
 *
 * @param title Title rendered in the large top app bar.
 * @param onBackClicked Callback invoked when the back button is pressed.
 * @param actions Optional action-slot composables displayed on the top app bar.
 * @param floatingActionButton Optional floating action button content for the scaffold.
 * @param snackbarHostState Snackbar host state used by the scaffold.
 * @param scrollBehavior Scroll behavior applied to the top app bar.
 * @param navigationButtonStyle Button style for the back button; defaults to expressive tonal.
 * @param content Main screen content receiving scaffold paddings.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LargeTopAppBarWithScaffold(
    title: String,
    onBackClicked: () -> Unit,
    actions: @Composable (RowScope.() -> Unit) = {},
    floatingActionButton: @Composable (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    scrollBehavior: TopAppBarScrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(),
    navigationButtonStyle: GeneralButtonStyle = GeneralButtonStyle.Tonal,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TwoRowsTopAppBar(
                title = { expanded ->
                    TwoRowsTopAppBarTitle(title = title, expanded = expanded)
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier.padding(
                            start = MaterialTheme.spacing.small,
                            end = MaterialTheme.spacing.extraSmall,
                        ),
                    ) {
                        AnimatedIconButtonDirection(
                            icon = ToolkitIcon.Vector(imageVector = Icons.AutoMirrored.Rounded.ArrowBack),
                            contentDescription = stringResource(id = com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R.string.go_back),
                            onClick = { onBackClicked() },
                            style = navigationButtonStyle,
                            containerColor = if (navigationButtonStyle == GeneralButtonStyle.Tonal) {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            } else {
                                null
                            },
                        )
                    }
                },
                actions = actions,
                collapsedHeight = TopAppBarDefaults.LargeAppBarCollapsedHeight,
                expandedHeight = TopAppBarDefaults.LargeAppBarExpandedHeight,
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { DefaultSnackbarHost(snackbarState = snackbarHostState) },
        floatingActionButton = floatingActionButton ?: {},
    ) { paddingValues ->
        val scope = rememberCoroutineScope()
        val snackbars = remember(snackbarHostState, scope) { ScaffoldSnackbars(snackbarHostState, scope) }
        CompositionLocalProvider(
            LocalPageSnackbarHostState provides snackbarHostState,
            LocalScaffoldSnackbars provides snackbars,
        ) {
            content(paddingValues)
        }
    }
}
