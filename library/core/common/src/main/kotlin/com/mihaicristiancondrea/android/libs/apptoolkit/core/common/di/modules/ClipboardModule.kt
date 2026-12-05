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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.di.modules

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.datasources.ClipboardLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories.DefaultClipboardRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.repositories.ClipboardRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** Binds the system-backed clipboard repository. */
val clipboardModule: Module = module {
    single { ClipboardLocalDataSource(context = androidContext()) }
    single<ClipboardRepository> { DefaultClipboardRepository(source = get()) }
}
