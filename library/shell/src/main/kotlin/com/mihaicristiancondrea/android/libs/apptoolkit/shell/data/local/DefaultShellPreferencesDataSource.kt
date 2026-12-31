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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.asStorageFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.MotionTempo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.EntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.TabTransitionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.constants.ShellPreferenceKeys
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AccessoryMode
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AnimationSpeed
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.TopBarOverride
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Persists [ShellSettings] in the dedicated `shell_settings` Preferences DataStore.
 *
 * Only explicit choices are written: single-setting saves persist their value even when it equals
 * the current default, while unchosen keys remain absent and decode to the provided defaults.
 * Unknown enum names fall back to the default. Read failures are translated to [StorageException]
 * before mapping.
 */
internal class DefaultShellPreferencesDataSource(
    private val dataStore: DataStore<Preferences>,
) : ShellPreferencesDataSource {

    private val preferencesFlow: Flow<Preferences> = dataStore.data.asStorageFlow()

    override fun settings(defaults: ShellSettings): Flow<ShellSettings> =
        preferencesFlow.map { preferences -> preferences.read(defaults = defaults) }

    override suspend fun update(
        defaults: ShellSettings,
        transform: (ShellSettings) -> ShellSettings,
    ) {
        dataStore.edit { preferences ->
            val current = preferences.read(defaults = defaults)
            val next = transform(current)
            Stored.all.forEach { entry -> entry.write(preferences, current, next) }
        }
    }

    override suspend fun saveLayoutMode(value: ShellLayoutMode) =
        choose(key = ShellPreferenceKeys.layoutMode, value = value.name)

    override suspend fun saveTopBarOverride(value: TopBarOverride) =
        choose(key = ShellPreferenceKeys.topBarOverride, value = value.name)

    override suspend fun saveTabTransition(value: TabTransitionStyle) =
        choose(key = ShellPreferenceKeys.tabTransition, value = value.name)

    override suspend fun saveAccessoryMode(value: AccessoryMode) =
        choose(key = ShellPreferenceKeys.accessoryMode, value = value.name)

    override suspend fun saveHideBottomBarOnScroll(value: Boolean) =
        choose(key = ShellPreferenceKeys.hideBottomBarOnScroll, value = value)

    override suspend fun saveHideTopBarOnScroll(value: Boolean) =
        choose(key = ShellPreferenceKeys.hideTopBarOnScroll, value = value)

    override suspend fun saveLimitContentWidth(value: Boolean) =
        choose(key = ShellPreferenceKeys.limitContentWidth, value = value)

    override suspend fun saveAnimationSpeed(value: AnimationSpeed) =
        choose(key = ShellPreferenceKeys.animationSpeed, value = value.name)

    override suspend fun saveBackEdgeStyle(value: BackEdgeStyle) =
        choose(key = ShellPreferenceKeys.backEdgeStyle, value = value.name)

    override suspend fun saveStartOverride(value: Int) =
        choose(key = ShellPreferenceKeys.startOverride, value = value)

    override suspend fun saveNavigationBarStyle(value: NavigationBarStyle) =
        choose(key = ShellPreferenceKeys.navigationBarStyle, value = value.name)

    override suspend fun saveNavigationTint(value: NavigationTint) =
        choose(key = ShellPreferenceKeys.navigationTint, value = value.name)

    /** An animation of the app's own has no name to save. It is the app's default, so its choice is to save none. */
    override suspend fun saveEntranceStyle(value: EntranceAnimation) {
        if (value is EntranceStyle) {
            choose(key = ShellPreferenceKeys.entranceStyle, value = value.name)
        } else {
            dataStore.edit { preferences -> preferences.remove(ShellPreferenceKeys.entranceStyle) }
        }
    }

    override suspend fun saveMotionTempo(value: MotionTempo) =
        choose(key = ShellPreferenceKeys.motionTempo, value = value.name)

    override suspend fun saveEntranceReplay(value: EntranceReplay) =
        choose(key = ShellPreferenceKeys.entranceReplay, value = value.name)

    override suspend fun clearAll() {
        dataStore.edit { preferences ->
            Stored.all.forEach { entry -> entry.forget(preferences) }
        }
    }

    /** Saves [value] as an explicit choice, whether or not it equals the current setting. */
    private suspend fun <S : Any> choose(key: Preferences.Key<S>, value: S) {
        dataStore.edit { preferences -> preferences[key] = value }
    }

    private fun Preferences.read(defaults: ShellSettings): ShellSettings = ShellSettings(
        layoutMode = enum(key = ShellPreferenceKeys.layoutMode, default = defaults.layoutMode),
        topBarOverride = enum(key = ShellPreferenceKeys.topBarOverride, default = defaults.topBarOverride),
        tabTransition = enum(key = ShellPreferenceKeys.tabTransition, default = defaults.tabTransition),
        accessoryMode = enum(key = ShellPreferenceKeys.accessoryMode, default = defaults.accessoryMode),
        hideBottomBarOnScroll = this[ShellPreferenceKeys.hideBottomBarOnScroll] ?: defaults.hideBottomBarOnScroll,
        limitContentWidth = this[ShellPreferenceKeys.limitContentWidth] ?: defaults.limitContentWidth,
        animationSpeed = enum(key = ShellPreferenceKeys.animationSpeed, default = defaults.animationSpeed),
        backEdgeStyle = enum(key = ShellPreferenceKeys.backEdgeStyle, default = defaults.backEdgeStyle),
        startOverride = this[ShellPreferenceKeys.startOverride] ?: defaults.startOverride,
        navigationBarStyle = enum(key = ShellPreferenceKeys.navigationBarStyle, default = defaults.navigationBarStyle),
        navigationTint = enum(key = ShellPreferenceKeys.navigationTint, default = defaults.navigationTint),
        hideTopBarOnScroll = this[ShellPreferenceKeys.hideTopBarOnScroll] ?: defaults.hideTopBarOnScroll,
        entranceStyle = EntranceStyle.entries.find { it.name == this[ShellPreferenceKeys.entranceStyle] } ?: defaults.entranceStyle,
        motionTempo = enum(key = ShellPreferenceKeys.motionTempo, default = defaults.motionTempo),
        entranceReplay = enum(key = ShellPreferenceKeys.entranceReplay, default = defaults.entranceReplay),
    )

    private inline fun <reified E : Enum<E>> Preferences.enum(
        key: Preferences.Key<String>,
        default: E,
    ): E = this[key]?.let { name -> enumValues<E>().firstOrNull { it.name == name } } ?: default

    /** One setting's key, and how to extract and encode it from [ShellSettings]. A value without an encoding is saved as none. */
    private class Stored<T, S : Any>(
        val key: Preferences.Key<S>,
        val of: (ShellSettings) -> T,
        val encode: (T) -> S?,
    ) {
        /** Saves the setting if [next] changed it. */
        fun write(preferences: MutablePreferences, current: ShellSettings, next: ShellSettings) {
            val value = of(next)
            if (value == of(current)) return
            val encoded = encode(value)
            if (encoded == null) forget(preferences) else preferences[key] = encoded
        }

        fun forget(preferences: MutablePreferences) {
            preferences.remove(key)
        }

        companion object {
            private fun <E : Enum<E>> enum(key: Preferences.Key<String>, of: (ShellSettings) -> E) =
                Stored(key = key, of = of) { it.name }

            private fun flag(key: Preferences.Key<Boolean>, of: (ShellSettings) -> Boolean) =
                Stored(key = key, of = of) { it }

            val all: List<Stored<*, *>> = listOf(
                enum(ShellPreferenceKeys.layoutMode) { it.layoutMode },
                enum(ShellPreferenceKeys.topBarOverride) { it.topBarOverride },
                enum(ShellPreferenceKeys.tabTransition) { it.tabTransition },
                enum(ShellPreferenceKeys.accessoryMode) { it.accessoryMode },
                flag(ShellPreferenceKeys.hideBottomBarOnScroll) { it.hideBottomBarOnScroll },
                flag(ShellPreferenceKeys.limitContentWidth) { it.limitContentWidth },
                enum(ShellPreferenceKeys.animationSpeed) { it.animationSpeed },
                enum(ShellPreferenceKeys.backEdgeStyle) { it.backEdgeStyle },
                Stored(key = ShellPreferenceKeys.startOverride, of = { it.startOverride }) { it },
                enum(ShellPreferenceKeys.navigationBarStyle) { it.navigationBarStyle },
                enum(ShellPreferenceKeys.navigationTint) { it.navigationTint },
                flag(ShellPreferenceKeys.hideTopBarOnScroll) { it.hideTopBarOnScroll },
                Stored(key = ShellPreferenceKeys.entranceStyle, of = { it.entranceStyle }) { (it as? EntranceStyle)?.name },
                enum(ShellPreferenceKeys.motionTempo) { it.motionTempo },
                enum(ShellPreferenceKeys.entranceReplay) { it.entranceReplay },
            )
        }
    }

    internal companion object {
        @Volatile
        private var shared: DefaultShellPreferencesDataSource? = null

        /**
         * Reuses one data source instance per [dataStore] so repository caching in
         * `DefaultShellPreferencesRepository.sharedFor` survives activity recreation.
         */
        @Synchronized
        fun sharedFor(dataStore: DataStore<Preferences>): DefaultShellPreferencesDataSource {
            val existing = shared
            if (existing != null && existing.dataStore === dataStore) return existing
            return DefaultShellPreferencesDataSource(dataStore = dataStore).also { shared = it }
        }
    }
}
