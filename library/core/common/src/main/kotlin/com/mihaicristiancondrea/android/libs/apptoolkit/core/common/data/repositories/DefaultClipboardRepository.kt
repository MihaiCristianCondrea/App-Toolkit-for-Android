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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.data.local.datasources.ClipboardLocalDataSource
import com.mihaicristiancondrea.android.libs.apptoolkit.core.common.domain.repositories.ClipboardRepository

internal class DefaultClipboardRepository(
    private val source: ClipboardLocalDataSource,
) : ClipboardRepository {
    override val confirmsCopies: Boolean
        get() = source.confirmsCopies

    override fun copyText(label: String, text: String, isSensitive: Boolean) {
        source.copyText(label = label, text = text, isSensitive = isSensitive)
    }
}
