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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.ui.compositions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.mihaicristiancondrea.android.libs.apptoolkit.integration.update.data.repositories.InAppUpdateRepository
import org.koin.core.context.GlobalContext

/**
 * The [InAppUpdateRepository] consumed by in-app update UI effects.
 *
 * `ProvideAppToolkit` sets it at the library composition root, or callers using this module
 * standalone can supply it with [ProvideInAppUpdateRepository]. When nothing provides it, such as
 * in a preview or an app without the update integration installed, it is null and effects remain
 * inactive.
 *
 * Static because it is bound once at the composition root and does not change across recompositions.
 */
val LocalInAppUpdateRepository: ProvidableCompositionLocal<InAppUpdateRepository?> =
    staticCompositionLocalOf { null }

/**
 * Provides [repository] as [LocalInAppUpdateRepository] to [content].
 *
 * By default it preserves an outer [LocalInAppUpdateRepository] binding, or resolves the app's Koin
 * binding when available. Without either, such as in previews or tests without Koin, it provides
 * null instead of failing.
 *
 * @param repository The repository to provide, or null when in-app updates are unavailable.
 * @param content The composable hierarchy that reads [LocalInAppUpdateRepository].
 */
@Composable
fun ProvideInAppUpdateRepository(
    repository: InAppUpdateRepository? = rememberInAppUpdateRepository(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalInAppUpdateRepository provides repository,
        content = content,
    )
}

/**
 * Resolves the [InAppUpdateRepository] to provide at a composition root: the outer
 * [LocalInAppUpdateRepository] if already set, else Koin's [InAppUpdateRepository] binding, else
 * null.
 */
@Composable
fun rememberInAppUpdateRepository(): InAppUpdateRepository? {
    val provided: InAppUpdateRepository? = LocalInAppUpdateRepository.current
    return remember(provided) {
        provided ?: GlobalContext.getOrNull()?.getOrNull<InAppUpdateRepository>()
    }
}
