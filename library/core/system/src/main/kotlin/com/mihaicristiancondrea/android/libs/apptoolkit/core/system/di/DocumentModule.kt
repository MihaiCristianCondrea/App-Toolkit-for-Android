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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.di

import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local.DocumentLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.DefaultDocumentRepository
import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories.DocumentRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** Binds the repository of the files a person exports and imports. */
val documentModule: Module = module {
    single { DocumentLocalDataSource(resolver = androidContext().contentResolver, dispatchers = get()) }
    single<DocumentRepository> { DefaultDocumentRepository(source = get()) }
}
