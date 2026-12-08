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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.analytics

import android.content.Intent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.models.ThemePreferencesState
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsEvent
import com.mihaicristiancondrea.android.libs.apptoolkit.core.telemetry.models.AnalyticsValue
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.analytics.SettingsAnalytics
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.navigation.ShellGraph
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.constants.AppEntryConstants

/**
 * What the shell reports for every app: how the app was opened (`app_entry`) and the appearance the
 * person uses, as user properties. Both are read where they are certain, so an entry the intent does
 * not explain is not reported, rather than guessed.
 */
object ShellAnalytics {
    /** The GA4 event names the shell logs. */
    object Events {
        /**
         * The app was opened by an intent whose origin is certain. Recents and returning from the
         * background open nothing new and are not reported; `session_start` counts those.
         */
        const val APP_ENTRY: String = "app_entry"
    }

    /** The parameters of [Events.APP_ENTRY]. */
    object Params {
        /** One of [EntryPoints], or the `entryPoint` the app gave its own deep link. */
        const val ENTRY_POINT: String = "entry_point"
    }

    /** The values of [Params.ENTRY_POINT] the shell knows by itself. */
    object EntryPoints {
        /** The launcher icon. */
        const val LAUNCHER: String = "launcher"

        /** A Firebase Cloud Messaging notification. */
        const val NOTIFICATION: String = "notification"

        /** A deep link that names no entry point of its own. */
        const val DEEP_LINK: String = "deep_link"
    }

    /**
     * The user properties the Toolkit sets, at most 24 characters long. An app registers each as a
     * user-scoped custom dimension; it keeps its own properties under other names.
     */
    object UserProperties {
        /** `follow_system`, `light` or `dark`. */
        const val THEME_MODE: String = "theme_mode"

        /** `true` or `false`; `unsupported` below Android 12, which has no wallpaper colours. */
        const val DYNAMIC_COLOR: String = "dynamic_color"

        /** `true` or `false`: pure black dark surfaces. */
        const val AMOLED_MODE: String = "amoled_mode"

        /** The palette in use: `dynamic_<variant>` with wallpaper colours, otherwise its static ID. */
        const val PALETTE: String = "palette"

        /** The app's own language as a BCP 47 tag, such as `de`, or `system` when it follows Android. */
        const val APP_LANGUAGE: String = "app_language"
    }

    /** What [UserProperties.DYNAMIC_COLOR] reports where the platform has no wallpaper colours. */
    const val UNSUPPORTED: String = "unsupported"

    /** What [UserProperties.APP_LANGUAGE] reports when the app follows the system language. */
    const val SYSTEM_LANGUAGE: String = "system"
}

/**
 * The [ShellAnalytics.Params.ENTRY_POINT] of [intent], or null when where it came from is not
 * certain. A notification is known by the message ID Firebase Cloud Messaging puts on its tap, a
 * deep link by the graph's own map, and the launcher by its action and category.
 */
internal fun appEntryPoint(intent: Intent, graph: ShellGraph): String? = when {
    intent.hasExtra(AppEntryConstants.FCM_MESSAGE_ID_EXTRA) -> ShellAnalytics.EntryPoints.NOTIFICATION
    else -> graph.entryPointFor(intent)
        ?: ShellAnalytics.EntryPoints.LAUNCHER.takeIf {
            intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_LAUNCHER)
        }
}

/** The `app_entry` event for [entryPoint]. */
internal fun appEntryEvent(entryPoint: String): AnalyticsEvent = AnalyticsEvent(
    name = ShellAnalytics.Events.APP_ENTRY,
    params = mapOf(ShellAnalytics.Params.ENTRY_POINT to AnalyticsValue.Str(entryPoint)),
)

/**
 * The appearance user properties for [theme], by name. [supportsDynamicColor] says whether the
 * platform has wallpaper colours, as the theme itself decides.
 */
internal fun appearanceUserProperties(
    theme: ThemePreferencesState,
    supportsDynamicColor: Boolean,
): Map<String, String> {
    val dynamic: Boolean = supportsDynamicColor && theme.dynamicColors
    return mapOf(
        ShellAnalytics.UserProperties.THEME_MODE to SettingsAnalytics.themeModeValue(mode = theme.themeMode),
        ShellAnalytics.UserProperties.DYNAMIC_COLOR to
            if (supportsDynamicColor) theme.dynamicColors.toString() else ShellAnalytics.UNSUPPORTED,
        ShellAnalytics.UserProperties.AMOLED_MODE to theme.amoledMode.toString(),
        ShellAnalytics.UserProperties.PALETTE to
            if (dynamic) SettingsAnalytics.dynamicPaletteValue(variant = theme.dynamicPaletteVariant) else theme.staticPaletteId,
    )
}
