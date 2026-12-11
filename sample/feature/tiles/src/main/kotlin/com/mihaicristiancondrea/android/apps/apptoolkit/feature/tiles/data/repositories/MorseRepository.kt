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

package com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.repositories

import com.mihaicristiancondrea.android.apps.apptoolkit.feature.tiles.data.models.MorsePlaybackState
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/**
 * Plays Morse messages on the torch, one at a time. SOS is one of those messages: any spelling of it
 * (see [isSos]) plays as [SOS_MESSAGE].
 */
interface MorseRepository {
    val state: StateFlow<MorsePlaybackState>

    /**
     * Plays [message], read through [normalize], on a loop until [stop]. Returns false, and plays
     * nothing, when the torch is unavailable or the normalized message is not [isSupportedMessage].
     */
    suspend fun start(message: String): Boolean

    /**
     * The code [start] would play for [message]: each character's dots (`.`) and dashes (`-`), one
     * space between characters and [WORD_SEPARATOR] between words. Characters outside
     * [MORSE_ALPHABET] are left out.
     */
    fun previewCode(message: String): String

    /** Waits for an in-flight torch call to finish before completing shutdown. */
    suspend fun stop()

    companion object {
        /** The longest message [start] plays, in characters. */
        const val MAXIMUM_MESSAGE_LENGTH: Int = 200

        /** International Morse code for the letters and digits a message can hold. */
        val MORSE_ALPHABET: Map<Char, String> = mapOf(
            'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
            'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
            'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
            'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
            'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
            'Z' to "--..", '1' to ".----", '2' to "..---", '3' to "...--",
            '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...",
            '8' to "---..", '9' to "----.", '0' to "-----",
        )

        /** The message every spelling of SOS plays: the letters S, O and S. */
        const val SOS_MESSAGE: String = "SOS"

        /** What [previewCode] puts between two words, where the playback pauses for a word gap. */
        const val WORD_SEPARATOR: String = " / "

        private val WHITESPACE = Regex("\\s+")

        /** Whether [message] is not empty and every character is a space or in [MORSE_ALPHABET]. */
        fun isSupportedMessage(message: String): Boolean =
            message.isNotEmpty() && message.all { it == ' ' || it in MORSE_ALPHABET }

        /**
         * Whether all of [input] spells SOS once its case, whitespace and full stops are ignored, as in
         * `sos`, `S.O.S.` or `S O S`. A message that only contains SOS, such as `Send SOS`, is not SOS.
         */
        fun isSos(input: String): Boolean =
            input.filterNot { it.isWhitespace() || it == '.' }.equals(SOS_MESSAGE, ignoreCase = true)

        /**
         * The message [start] plays for [input]: [SOS_MESSAGE] when [isSos], otherwise [input]
         * upper-cased, with its outer whitespace removed and each inner run of whitespace read as one
         * word gap. The tool's preview and validation read the input through this too, so they agree
         * with what the torch flashes.
         */
        fun normalize(input: String): String =
            if (isSos(input)) SOS_MESSAGE else input.trim().uppercase(Locale.ROOT).replace(WHITESPACE, " ")
    }
}
