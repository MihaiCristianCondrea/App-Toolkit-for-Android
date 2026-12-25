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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.effects

import android.os.Build
import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.R

/**
 * Lets the colour of a bar at the bottom of the window show behind the system's back, home and
 * recents buttons, for as long as the bar is on screen.
 *
 * Since Android 10 the system lays a pale layer under those buttons so they stay readable over any
 * content. Over a bar that already gives them a plain background, the layer only shows as a strip
 * of another colour. The shell uses this for its navigation bar; a page with a bar of its own at
 * the bottom calls it next to that bar.
 *
 * Several bars can ask at once, such as the shell's and that of a page opening over it. The layer
 * comes back when the last of them leaves the screen, so content that scrolls behind the buttons
 * keeps it.
 *
 * @param enabled Whether the bar covers the space behind the buttons now. Pass false while it is
 * scrolled away.
 */
@Composable
fun TransparentNavigationBarEffect(enabled: Boolean = true) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
    val window = LocalActivity.current?.window ?: return

    DisposableEffect(window, enabled) {
        if (enabled) window.changeTransparentBars(by = 1)
        onDispose { if (enabled) window.changeTransparentBars(by = -1) }
    }
}

/**
 * Counts the bars that cover the space behind the buttons, kept on the window they share, and gives
 * the window back the setting it had before the first of them.
 */
@RequiresApi(Build.VERSION_CODES.Q)
private fun Window.changeTransparentBars(by: Int) {
    val bars = decorView.getTag(R.id.transparent_navigation_bar_count) as? Int ?: 0
    if (bars == 0) decorView.setTag(R.id.navigation_bar_contrast_before, isNavigationBarContrastEnforced)
    decorView.setTag(R.id.transparent_navigation_bar_count, bars + by)
    isNavigationBarContrastEnforced = bars + by == 0 && decorView.getTag(R.id.navigation_bar_contrast_before) == true
}
