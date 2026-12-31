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

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.exceptions.StorageException
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.asStorageFlow
import com.mihaicristiancondrea.android.libs.apptoolkit.core.datastore.data.local.storageCall
import com.mihaicristiancondrea.android.libs.apptoolkit.core.designsystem.ui.models.MotionTempo
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.models.EntranceAnimation
import com.mihaicristiancondrea.android.libs.apptoolkit.core.ui.screen.entrance.EntranceReplay
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.layout.ShellLayoutMode
import com.mihaicristiancondrea.android.libs.apptoolkit.navigation.ui.models.motion.TabTransitionStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.data.local.ShellPreferencesDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AccessoryMode
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.AnimationSpeed
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.BackEdgeStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationBarStyle
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.NavigationTint
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.ShellSettings
import com.mihaicristiancondrea.android.libs.apptoolkit.shell.ui.models.TopBarOverride
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

/**
 * Coordinates shell settings semantics, app [defaults], and process-local [lastKnown] state over a
 * [ShellPreferencesDataSource].
 *
 * Only choices are stored: a setter persists its value even when it equals the current default, and
 * an unchosen setting reads as [defaults]. [resetDeveloperOptions] clears every persisted choice so
 * the shell returns to [defaults]. Storage failures are exposed to callers as [StorageException]
 * without replacing [lastKnown].
 */
internal class DefaultShellPreferencesRepository(
    private val dataSource: ShellPreferencesDataSource,
    override val defaults: ShellSettings,
) : ShellPreferencesRepository {

    /** The settings last read from the store by this instance. A failed read does not replace them. */
    @Volatile
    private var lastRead: ShellSettings? = null

    /**
     * Storage failures are translated before updating lastRead, so a failed read never replaces the
     * last known settings.
     */
    override val settings: Flow<ShellSettings> = dataSource.settings(defaults = defaults)
        .asStorageFlow()
        .onEach { lastRead = it }

    override val lastKnown: ShellSettings? get() = lastRead

    /** Saves the settings [transform] changes; the ones it leaves alone stay unchosen. */
    override suspend fun update(transform: (ShellSettings) -> ShellSettings): Unit = storageCall {
        dataSource.update(defaults = defaults, transform = transform)
    }

    override suspend fun setLayoutMode(value: ShellLayoutMode): Unit = storageCall {
        dataSource.saveLayoutMode(value = value)
    }

    override suspend fun setTopBarOverride(value: TopBarOverride): Unit = storageCall {
        dataSource.saveTopBarOverride(value = value)
    }

    override suspend fun setTabTransition(value: TabTransitionStyle): Unit = storageCall {
        dataSource.saveTabTransition(value = value)
    }

    override suspend fun setAccessoryMode(value: AccessoryMode): Unit = storageCall {
        dataSource.saveAccessoryMode(value = value)
    }

    override suspend fun setHideBottomBarOnScroll(value: Boolean): Unit = storageCall {
        dataSource.saveHideBottomBarOnScroll(value = value)
    }

    override suspend fun setHideTopBarOnScroll(value: Boolean): Unit = storageCall {
        dataSource.saveHideTopBarOnScroll(value = value)
    }

    override suspend fun setLimitContentWidth(value: Boolean): Unit = storageCall {
        dataSource.saveLimitContentWidth(value = value)
    }

    override suspend fun setAnimationSpeed(value: AnimationSpeed): Unit = storageCall {
        dataSource.saveAnimationSpeed(value = value)
    }

    override suspend fun setBackEdgeStyle(value: BackEdgeStyle): Unit = storageCall {
        dataSource.saveBackEdgeStyle(value = value)
    }

    override suspend fun setStartOverride(value: Int): Unit = storageCall {
        dataSource.saveStartOverride(value = value)
    }

    override suspend fun setNavigationBarStyle(value: NavigationBarStyle): Unit = storageCall {
        dataSource.saveNavigationBarStyle(value = value)
    }

    override suspend fun setNavigationTint(value: NavigationTint): Unit = storageCall {
        dataSource.saveNavigationTint(value = value)
    }

    override suspend fun setEntranceStyle(value: EntranceAnimation): Unit = storageCall {
        dataSource.saveEntranceStyle(value = value)
    }

    override suspend fun setMotionTempo(value: MotionTempo): Unit = storageCall {
        dataSource.saveMotionTempo(value = value)
    }

    override suspend fun setEntranceReplay(value: EntranceReplay): Unit = storageCall {
        dataSource.saveEntranceReplay(value = value)
    }

    override suspend fun resetDeveloperOptions(): Unit = storageCall {
        dataSource.clearAll()
    }

    internal companion object {
        @Volatile
        private var shared: DefaultShellPreferencesRepository? = null

        /**
         * The instance for [dataSource] and [defaults], reused while they are the same, so the
         * settings it last read survive an activity being recreated.
         */
        @Synchronized
        fun sharedFor(
            dataSource: ShellPreferencesDataSource,
            defaults: ShellSettings,
        ): DefaultShellPreferencesRepository {
            val existing = shared
            if (existing != null && existing.dataSource === dataSource && existing.defaults == defaults) return existing
            return DefaultShellPreferencesRepository(dataSource = dataSource, defaults = defaults).also { shared = it }
        }
    }
}
