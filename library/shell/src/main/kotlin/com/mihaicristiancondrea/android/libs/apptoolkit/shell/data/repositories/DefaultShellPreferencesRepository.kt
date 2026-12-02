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

package com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.repositories

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.mappers.toStorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.storageCall
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.MotionTempo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.EntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.views.modifiers.EntranceStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.motion.TabTransitionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.AccessoryMode
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.AnimationSpeed
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.NavigationBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.ShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.settings.TopBarOverride
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

/**
 * Stores shell settings in the application-shared `shell_settings` DataStore.
 *
 * Only choices are stored: a setter saves its value even when it equals the current default, and a
 * setting nobody chose has no key and reads as [defaults]. That keeps a later change to the app's
 * defaults from overwriting what someone chose, while reaching everyone who did not.
 * [resetDeveloperOptions] removes every key. Unknown enum names read as the default.
 *
 * Corruption replaces the file with empty preferences; storage read failures are thrown to the
 * collector as [StorageException] without replacing [lastKnown].
 */
internal class DefaultShellPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    override val defaults: ShellSettings,
) : ShellPreferencesRepository {

    /** The settings last read from the store by this instance. A failed read does not replace them. */
    @Volatile
    private var lastRead: ShellSettings? = null

    // Storage failures are translated after successful reads update lastRead, so a failed read
    // never replaces the last known settings.
    override val settings: Flow<ShellSettings> = dataStore.data
        .map { it.read() }
        .onEach { lastRead = it }
        .catch { throwable -> throw throwable.toStorageException() ?: throwable }

    override val lastKnown: ShellSettings? get() = lastRead

    /** Saves the settings [transform] changes; the ones it leaves alone stay unchosen. */
    override suspend fun update(transform: (ShellSettings) -> ShellSettings): Unit = storageCall {
        dataStore.edit { preferences ->
            val current = preferences.read()
            val next = transform(current)
            Stored.all.forEach { it.write(preferences, current, next) }
        }
    }

    override suspend fun setLayoutMode(value: ShellLayoutMode) = choose(key = Keys.layoutMode, value = value.name)
    override suspend fun setTopBarOverride(value: TopBarOverride) = choose(key = Keys.topBarOverride, value = value.name)
    override suspend fun setTabTransition(value: TabTransitionStyle) = choose(key = Keys.tabTransition, value = value.name)
    override suspend fun setAccessoryMode(value: AccessoryMode) = choose(key = Keys.accessoryMode, value = value.name)
    override suspend fun setHideBottomBarOnScroll(value: Boolean) = choose(key = Keys.hideBottomBarOnScroll, value = value)
    override suspend fun setHideTopBarOnScroll(value: Boolean) = choose(key = Keys.hideTopBarOnScroll, value = value)
    override suspend fun setLimitContentWidth(value: Boolean) = choose(key = Keys.limitContentWidth, value = value)
    override suspend fun setAnimationSpeed(value: AnimationSpeed) = choose(key = Keys.animationSpeed, value = value.name)
    override suspend fun setBackEdgeStyle(value: BackEdgeStyle) = choose(key = Keys.backEdgeStyle, value = value.name)
    override suspend fun setStartOverride(value: Int) = choose(key = Keys.startOverride, value = value)
    override suspend fun setNavigationBarStyle(value: NavigationBarStyle) = choose(key = Keys.navigationBarStyle, value = value.name)
    override suspend fun setNavigationTint(value: NavigationTint) = choose(key = Keys.navigationTint, value = value.name)
    override suspend fun setEntranceStyle(value: EntranceStyle) = choose(key = Keys.entranceStyle, value = value.name)
    override suspend fun setMotionTempo(value: MotionTempo) = choose(key = Keys.motionTempo, value = value.name)
    override suspend fun setEntranceReplay(value: EntranceReplay) = choose(key = Keys.entranceReplay, value = value.name)

    override suspend fun resetDeveloperOptions(): Unit = storageCall {
        dataStore.edit { preferences -> Stored.all.forEach { it.forget(preferences) } }
    }

    /** Saves [value] as a choice, whether or not it equals the current setting. */
    private suspend fun <S : Any> choose(key: Preferences.Key<S>, value: S): Unit = storageCall {
        dataStore.edit { it[key] = value }
    }

    private fun Preferences.read(): ShellSettings = ShellSettings(
        layoutMode = enum(Keys.layoutMode, defaults.layoutMode),
        topBarOverride = enum(Keys.topBarOverride, defaults.topBarOverride),
        tabTransition = enum(Keys.tabTransition, defaults.tabTransition),
        accessoryMode = enum(Keys.accessoryMode, defaults.accessoryMode),
        hideBottomBarOnScroll = this[Keys.hideBottomBarOnScroll] ?: defaults.hideBottomBarOnScroll,
        limitContentWidth = this[Keys.limitContentWidth] ?: defaults.limitContentWidth,
        animationSpeed = enum(Keys.animationSpeed, defaults.animationSpeed),
        backEdgeStyle = enum(Keys.backEdgeStyle, defaults.backEdgeStyle),
        startOverride = this[Keys.startOverride] ?: defaults.startOverride,
        navigationBarStyle = enum(Keys.navigationBarStyle, defaults.navigationBarStyle),
        navigationTint = enum(Keys.navigationTint, defaults.navigationTint),
        hideTopBarOnScroll = this[Keys.hideTopBarOnScroll] ?: defaults.hideTopBarOnScroll,
        entranceStyle = enum(Keys.entranceStyle, defaults.entranceStyle),
        motionTempo = enum(Keys.motionTempo, defaults.motionTempo),
        entranceReplay = enum(Keys.entranceReplay, defaults.entranceReplay),
    )

    private inline fun <reified E : Enum<E>> Preferences.enum(key: Preferences.Key<String>, default: E): E =
        this[key]?.let { name -> enumValues<E>().firstOrNull { it.name == name } } ?: default

    /** One setting's key, and how to take it from [ShellSettings] and store it. */
    private class Stored<T, S : Any>(
        val key: Preferences.Key<S>,
        val of: (ShellSettings) -> T,
        val encode: (T) -> S,
    ) {
        /** Saves the setting if [next] changed it. */
        fun write(preferences: MutablePreferences, current: ShellSettings, next: ShellSettings) {
            val value = of(next)
            if (value != of(current)) preferences[key] = encode(value)
        }

        fun forget(preferences: MutablePreferences) {
            preferences.remove(key)
        }

        companion object {
            private fun <E : Enum<E>> enum(key: Preferences.Key<String>, of: (ShellSettings) -> E) =
                Stored(key, of) { it.name }

            private fun flag(key: Preferences.Key<Boolean>, of: (ShellSettings) -> Boolean) =
                Stored(key, of) { it }

            val all: List<Stored<*, *>> = listOf(
                enum(Keys.layoutMode) { it.layoutMode },
                enum(Keys.topBarOverride) { it.topBarOverride },
                enum(Keys.tabTransition) { it.tabTransition },
                enum(Keys.accessoryMode) { it.accessoryMode },
                flag(Keys.hideBottomBarOnScroll) { it.hideBottomBarOnScroll },
                flag(Keys.limitContentWidth) { it.limitContentWidth },
                enum(Keys.animationSpeed) { it.animationSpeed },
                enum(Keys.backEdgeStyle) { it.backEdgeStyle },
                Stored(Keys.startOverride, { it.startOverride }) { it },
                enum(Keys.navigationBarStyle) { it.navigationBarStyle },
                enum(Keys.navigationTint) { it.navigationTint },
                flag(Keys.hideTopBarOnScroll) { it.hideTopBarOnScroll },
                enum(Keys.entranceStyle) { it.entranceStyle },
                enum(Keys.motionTempo) { it.motionTempo },
                enum(Keys.entranceReplay) { it.entranceReplay },
            )
        }
    }

    /** The key names are persisted: renaming one forgets that choice on update. */
    private object Keys {
        val layoutMode = stringPreferencesKey("layout_mode")
        val topBarOverride = stringPreferencesKey("top_bar_override")
        val tabTransition = stringPreferencesKey("tab_transition")
        val accessoryMode = stringPreferencesKey("accessory_mode")
        val hideBottomBarOnScroll = booleanPreferencesKey("hide_bottom_bar_on_scroll")
        val limitContentWidth = booleanPreferencesKey("limit_content_width")
        val animationSpeed = stringPreferencesKey("animation_speed")
        val backEdgeStyle = stringPreferencesKey("back_edge_style")
        val startOverride = intPreferencesKey("start_override")
        val navigationBarStyle = stringPreferencesKey("navigation_bar_style")
        val navigationTint = stringPreferencesKey("navigation_tint")
        val hideTopBarOnScroll = booleanPreferencesKey("hide_top_bar_on_scroll")
        val entranceStyle = stringPreferencesKey("entrance_style")
        val motionTempo = stringPreferencesKey("motion_tempo")
        val entranceReplay = stringPreferencesKey("entrance_replay")
    }

    internal companion object {
        @Volatile
        private var shared: DefaultShellPreferencesRepository? = null

        /**
         * The instance for [dataStore] and [defaults], reused while they are the same, so the
         * settings it last read survive an activity being recreated.
         */
        @Synchronized
        fun sharedFor(dataStore: DataStore<Preferences>, defaults: ShellSettings): DefaultShellPreferencesRepository {
            val existing = shared
            if (existing != null && existing.dataStore === dataStore && existing.defaults == defaults) return existing
            return DefaultShellPreferencesRepository(dataStore, defaults).also { shared = it }
        }
    }
}
