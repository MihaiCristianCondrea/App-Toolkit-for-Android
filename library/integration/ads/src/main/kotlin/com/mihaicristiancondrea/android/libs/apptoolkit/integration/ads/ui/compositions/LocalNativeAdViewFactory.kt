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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.compositions

import androidx.compose.runtime.staticCompositionLocalOf
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.DefaultNativeAdViewFactory
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.ads.ui.views.nativeads.templates.NativeAdViewFactory

/**
 * The [NativeAdViewFactory] used to build native ad views below this point in the composition.
 */
val LocalNativeAdViewFactory = staticCompositionLocalOf<NativeAdViewFactory> {
    DefaultNativeAdViewFactory()
}
