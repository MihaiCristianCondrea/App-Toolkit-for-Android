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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.constants

/**
 * Google Analytics for Firebase's collection limits, which
 * [FirebaseTelemetryRepository][com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.repositories.FirebaseTelemetryRepository]
 * applies before logging so an event is trimmed or dropped here rather than rejected silently by
 * the SDK.
 */
internal object AnalyticsLimitConstants {
    /** Parameters kept per event. */
    const val MAX_PARAMS: Int = 25

    /** Items kept per event. */
    const val MAX_ITEMS: Int = 200

    /** Characters kept in a string parameter value. */
    const val MAX_PARAM_STRING_LEN: Int = 100

    /** Characters kept in a user property value. */
    const val MAX_USER_PROP_VALUE_LEN: Int = 36

    /** A valid event or parameter name: a letter, then up to 39 letters, digits or underscores. */
    val NAME_REGEX: Regex = Regex("^[A-Za-z][A-Za-z0-9_]{0,39}$")

    /** A valid user property name: a letter, then up to 23 letters, digits or underscores. */
    val USER_PROPERTY_NAME_REGEX: Regex = Regex("^[A-Za-z][A-Za-z0-9_]{0,23}$")

    /** Prefixes reserved for Google's own event names. */
    val RESERVED_EVENT_PREFIXES: List<String> = listOf("firebase_", "google_", "ga_")

    /** Prefixes reserved for Google's own parameter names. */
    val RESERVED_PARAM_PREFIXES: List<String> = listOf("firebase_", "google_", "ga_")

    /** Prefixes reserved for Google's own user property names. */
    val RESERVED_USER_PROPERTY_PREFIXES: List<String> = listOf("firebase_", "google_", "ga_")
}
