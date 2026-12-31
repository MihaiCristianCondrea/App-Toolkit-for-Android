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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.MotionTempo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.EntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.TabTransitionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AccessoryMode
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AnimationSpeed
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.TopBarOverride
import kotlinx.coroutines.flow.Flow

/**
 * Local persistence boundary for [ShellSettings].
 *
 * Stores explicit developer choices and leaves unchosen keys absent so app defaults apply until
 * a setting is chosen.
 */
internal interface ShellPreferencesDataSource {

    /** Emits stored settings, filling any unchosen or unrecognized key from [defaults]. */
    fun settings(defaults: ShellSettings): Flow<ShellSettings>

    /** Atomically reads the current settings, applies [transform], and saves only changed keys. */
    suspend fun update(defaults: ShellSettings, transform: (ShellSettings) -> ShellSettings)

    suspend fun saveLayoutMode(value: ShellLayoutMode)

    suspend fun saveTopBarOverride(value: TopBarOverride)

    suspend fun saveTabTransition(value: TabTransitionStyle)

    suspend fun saveAccessoryMode(value: AccessoryMode)

    suspend fun saveHideBottomBarOnScroll(value: Boolean)

    suspend fun saveHideTopBarOnScroll(value: Boolean)

    suspend fun saveLimitContentWidth(value: Boolean)

    suspend fun saveAnimationSpeed(value: AnimationSpeed)

    suspend fun saveBackEdgeStyle(value: BackEdgeStyle)

    suspend fun saveStartOverride(value: Int)

    suspend fun saveNavigationBarStyle(value: NavigationBarStyle)

    suspend fun saveNavigationTint(value: NavigationTint)

    suspend fun saveEntranceStyle(value: EntranceAnimation)

    suspend fun saveMotionTempo(value: MotionTempo)

    suspend fun saveEntranceReplay(value: EntranceReplay)

    /** Removes every persisted shell setting key in one transaction. */
    suspend fun clearAll()
}
