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

package com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.repositories

import com.mihaicristiancondrea.android.libs.apptoolkit.core.system.data.local.ClipboardLocalDataSource

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith

class DefaultClipboardRepositoryTest {

    /**
     * Runs a copy against [clipboard]. The write is the only thing the writer can confirm: a write
     * needs no window focus, a read does, so a denied read is indistinguishable from a dropped
     * write and the writer does not read back.
     */
    private fun copyWith(clipboard: ClipboardManager?) {
        val context = mockk<Context>()
        every { context.applicationContext } returns context
        every { context.getSystemService(ClipboardManager::class.java) } returns clipboard

        mockkStatic(ClipData::class)
        mockkStatic(Log::class)
        try {
            every { ClipData.newPlainText(any(), any()) } returns mockk<ClipData>()
            every { Log.w(any<String>(), any<String>()) } returns 0
            every { Log.w(any<String>(), any<String>(), any()) } returns 0
            DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).copyText(label = "label", text = "text")
        } finally {
            unmockkStatic(Log::class)
            unmockkStatic(ClipData::class)
        }
    }

    @Test
    fun `copyText writes when the clipboard accepts the write`() {
        val clipboard = mockk<ClipboardManager>()
        justRun { clipboard.setPrimaryClip(any()) }

        copyWith(clipboard)

        verify(exactly = 1) { clipboard.setPrimaryClip(any()) }
        verify(exactly = 0) { clipboard.primaryClip }
        verify(exactly = 0) { clipboard.primaryClipDescription }
    }

    @Test
    fun `copyText throws when the clipboard service is missing`() {
        assertFailsWith<IllegalStateException> { copyWith(clipboard = null) }
    }

    @Test
    fun `copyText throws when the clipboard rejects the write`() {
        val clipboard = mockk<ClipboardManager>()
        every { clipboard.setPrimaryClip(any()) } throws SecurityException("denied")

        assertFailsWith<IllegalStateException> { copyWith(clipboard) }
    }
}
