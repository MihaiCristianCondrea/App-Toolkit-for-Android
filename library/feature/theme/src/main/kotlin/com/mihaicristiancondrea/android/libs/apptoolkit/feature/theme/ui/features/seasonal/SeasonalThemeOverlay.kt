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

package com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal

import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.RainfallStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.rainfall.RainfallViewEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.SnowfallStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.effects.snowfall.SnowfallViewEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.AppTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.styles.isAppInDarkTheme
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.contracts.SeasonalThemeOverlayEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.states.SeasonalThemeOverlayUiState
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.views.HolidayGreetingDialog
import org.koin.compose.viewmodel.koinViewModel
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.constants.SeasonalThemeOverlayConstants.OVERLAY_TAG
import com.mihaicristiancondrea.android.libs.apptoolkit.feature.theme.ui.features.seasonal.effects.SeasonalThemeManager

/**
 * The seasonal layer drawn over one activity: the weather effect (snow while the Christmas palette
 * is worn, or rain when picked in the theme settings), and the holiday greeting when one is due.
 *
 * [SeasonalThemeManager] puts this over every activity. On Android 13 and later, rain and snow run
 * the verbatim AOSP `rain_shower_layer.agsl` and `snow_effect.agsl` `RenderEffect`s on the
 * activity's content view so droplets refract and snowflakes composite cleanly over the UI
 * underneath. A host that places this composable directly inside its own root `Box` can skip the
 * manager; in that setup weather targets the host's Compose view. Older devices and shader
 * failures use Canvas particles in the existing overlay instead.
 *
 * Snow and rain are skipped when the person has turned animations off system-wide.
 *
 * It composes no app theme of its own until there is a greeting to show. It sits over every
 * activity, and a second theme there meant a second set of preference collectors and a second
 * color scheme per screen, most of the year for nothing.
 */
@Composable
fun SeasonalThemeOverlay(modifier: Modifier = Modifier) {
    val viewModel: SeasonalThemeOverlayViewModel = koinViewModel()
    val state: SeasonalThemeOverlayUiState by viewModel.state.collectAsStateWithLifecycle()

    val snowStyle: SnowfallStyle = remember { SnowfallStyle() }
    val rainStyle: RainfallStyle = remember { RainfallStyle() }

    val weatherTargetView: View? = rememberWeatherTargetView()
    // The overlay composes no app theme, so the weather reads light from dark from the theme mode.
    val darkSurface: Boolean = isAppInDarkTheme(themeMode = state.themeMode)
    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.showRain -> RainfallViewEffect(
                targetView = weatherTargetView,
                style = rainStyle,
                enabled = true,
                darkSurface = darkSurface,
            )

            state.showSnowfall -> SnowfallViewEffect(
                targetView = weatherTargetView,
                style = snowStyle,
                enabled = true,
                darkSurface = darkSurface,
            )
        }
    }

    state.greeting?.let { season ->
        AppTheme {
            HolidayGreetingDialog(
                season = season,
                onAnswer = { useHolidayTheme ->
                    viewModel.onEvent(SeasonalThemeOverlayEvent.AnswerGreeting(useHolidayTheme))
                },
            )
        }
    }
}

/**
 * Resolves the view whose rendered UI should receive the active AOSP weather `RenderEffect`.
 *
 * When hosted by [SeasonalThemeManager], returns the sibling content view inside
 * `android.R.id.content`. When composed directly by a host app, returns `LocalView.current`.
 */
@Composable
private fun rememberWeatherTargetView(): View? {
    val localView: View = LocalView.current
    var attachedToWindow: Boolean by remember(localView) {
        mutableStateOf(localView.isAttachedToWindow)
    }

    DisposableEffect(localView) {
        attachedToWindow = localView.isAttachedToWindow
        val listener = object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                attachedToWindow = true
            }

            override fun onViewDetachedFromWindow(v: View) {
                attachedToWindow = false
            }
        }
        localView.addOnAttachStateChangeListener(listener)
        onDispose {
            localView.removeOnAttachStateChangeListener(listener)
        }
    }

    return remember(localView, attachedToWindow) {
        if (!attachedToWindow) return@remember null
        findHostContentView(fromView = localView) ?: localView
    }
}

private fun findHostContentView(fromView: View): View? {
    var current: View? = fromView
    while (current != null && current.tag != OVERLAY_TAG) {
        current = current.parent as? View
    }
    val overlayRoot: View = current ?: return null
    val contentContainer: ViewGroup = overlayRoot.parent as? ViewGroup ?: return null
    for (index in 0 until contentContainer.childCount) {
        val child: View = contentContainer.getChildAt(index)
        if (child !== overlayRoot && child.tag != OVERLAY_TAG) {
            return child
        }
    }
    return null
}
