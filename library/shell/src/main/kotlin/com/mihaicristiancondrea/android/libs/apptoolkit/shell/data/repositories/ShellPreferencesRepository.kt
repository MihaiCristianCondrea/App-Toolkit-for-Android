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

import android.content.Context
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.MotionTempo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.EntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.TabTransitionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.local.DefaultShellPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.local.shellDataStore
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AccessoryMode
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AnimationSpeed
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.TopBarOverride
import kotlinx.coroutines.flow.Flow

/**
 * Where [ShellSettings] live.
 *
 * `ShellHost` takes an implementation from the app, so an app that keeps its settings elsewhere
 * adapts that store instead of keeping two, and tests pass an [InMemoryShellPreferencesRepository]. Without
 * one, `ShellHost` uses [ShellPreferencesRepository] (`context`, `defaults`), a DataStore of its own.
 *
 * An implementation provides [settings] and [update]; every setter below is written on [update].
 * A setting nobody chose reads as [defaults].
 */
interface ShellPreferencesRepository {

    /**
     * The app's defaults: what a setting nobody chose reads as, and what [resetDeveloperOptions]
     * returns to. The Toolkit's own defaults unless the app declared its own.
     */
    val defaults: ShellSettings get() = ShellSettings()

    /** The current settings, then every change. */
    val settings: Flow<ShellSettings>

    /**
     * The settings last read in this process, if any, so an activity recreated by a rotation
     * starts from them instead of waiting a frame for the store.
     */
    val lastKnown: ShellSettings? get() = null

    /** Replaces the settings with [transform] applied to the current ones, atomically. */
    suspend fun update(transform: (ShellSettings) -> ShellSettings)

    suspend fun setLayoutMode(value: ShellLayoutMode) = update { it.copy(layoutMode = value) }
    suspend fun setTopBarOverride(value: TopBarOverride) = update { it.copy(topBarOverride = value) }
    suspend fun setTabTransition(value: TabTransitionStyle) = update { it.copy(tabTransition = value) }
    suspend fun setAccessoryMode(value: AccessoryMode) = update { it.copy(accessoryMode = value) }
    suspend fun setHideBottomBarOnScroll(value: Boolean) = update { it.copy(hideBottomBarOnScroll = value) }
    suspend fun setHideTopBarOnScroll(value: Boolean) = update { it.copy(hideTopBarOnScroll = value) }
    suspend fun setLimitContentWidth(value: Boolean) = update { it.copy(limitContentWidth = value) }
    suspend fun setAnimationSpeed(value: AnimationSpeed) = update { it.copy(animationSpeed = value) }
    suspend fun setBackEdgeStyle(value: BackEdgeStyle) = update { it.copy(backEdgeStyle = value) }
    suspend fun setStartOverride(value: Int) = update { it.copy(startOverride = value) }
    suspend fun setNavigationBarStyle(value: NavigationBarStyle) = update { it.copy(navigationBarStyle = value) }
    suspend fun setNavigationTint(value: NavigationTint) = update { it.copy(navigationTint = value) }
    suspend fun setEntranceStyle(value: EntranceAnimation) = update { it.copy(entranceStyle = value) }
    suspend fun setMotionTempo(value: MotionTempo) = update { it.copy(motionTempo = value) }
    suspend fun setEntranceReplay(value: EntranceReplay) = update { it.copy(entranceReplay = value) }

    /**
     * Forgets every developer option, so the shell is again as the app declares it in [defaults].
     * Every [ShellSettings] value is a developer option; the person's own preferences live
     * elsewhere and are not touched.
     */
    suspend fun resetDeveloperOptions() = update { defaults }
}

/**
 * The shell's own store: a DataStore shared by every instance built from the same application.
 * It saves the settings someone chose and reads the rest as [defaults], so changing [defaults] in a
 * later release reaches only the people who never chose.
 */
fun ShellPreferencesRepository(context: Context, defaults: ShellSettings = ShellSettings()): ShellPreferencesRepository =
    DefaultShellPreferencesRepository.sharedFor(
        dataSource = DefaultShellPreferencesDataSource.sharedFor(context.applicationContext.shellDataStore),
        defaults = defaults,
    )
