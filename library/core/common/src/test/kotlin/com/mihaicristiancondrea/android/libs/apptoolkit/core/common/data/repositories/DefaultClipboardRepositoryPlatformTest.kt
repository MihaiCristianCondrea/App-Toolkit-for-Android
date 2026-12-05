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

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * Runs [DefaultClipboardRepository] against Robolectric's clipboard service at specific API levels, so
 * the written clip and the version-dependent behaviour are checked on real framework classes.
 * Failure paths (missing service, rejected write) are covered by [DefaultClipboardRepositoryTest].
 */
@RunWith(AndroidJUnit4::class)
class DefaultClipboardRepositoryPlatformTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private val clipboard: ClipboardManager
        get() = context.getSystemService(ClipboardManager::class.java)

    @Test
    @Config(sdk = [33])
    fun `copyText writes the label and the text`() {
        DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).copyText(label = "label", text = "text")

        val clip = clipboard.primaryClip!!
        assertEquals("label", clip.description.label.toString())
        assertEquals(1, clip.itemCount)
        assertEquals("text", clip.getItemAt(0).text.toString())
    }

    @Test
    @Config(sdk = [33])
    fun `sensitive text is flagged with the platform extra on Android 13 and later`() {
        DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).copyText(label = "label", text = "secret", isSensitive = true)

        val extras = clipboard.primaryClip!!.description.extras!!
        assertTrue(extras.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE))
    }

    @Test
    @Config(sdk = [32])
    fun `sensitive text is flagged with the literal extra key before Android 13`() {
        DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).copyText(label = "label", text = "secret", isSensitive = true)

        val extras = clipboard.primaryClip!!.description.extras!!
        assertTrue(extras.getBoolean("android.content.extra.IS_SENSITIVE"))
    }

    @Test
    @Config(sdk = [33])
    fun `text that is not sensitive carries no sensitive flag`() {
        DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).copyText(label = "label", text = "text")

        val extras = clipboard.primaryClip!!.description.extras
        assertFalse(extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE) ?: false)
    }

    @Test
    @Config(sdk = [32])
    fun `Android 12 does not confirm copies, so the app must`() {
        assertFalse(DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).confirmsCopies)
    }

    @Test
    @Config(sdk = [33])
    fun `Android 13 confirms every copy itself`() {
        assertTrue(DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).confirmsCopies)
    }

    @Test
    @Config(sdk = [36])
    fun `later Android versions keep confirming copies`() {
        assertTrue(DefaultClipboardRepository(source = ClipboardLocalDataSource(context = context)).confirmsCopies)
    }
}
