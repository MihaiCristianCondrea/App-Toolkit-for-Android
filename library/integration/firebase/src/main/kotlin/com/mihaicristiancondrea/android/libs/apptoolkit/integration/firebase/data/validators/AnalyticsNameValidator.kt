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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.validators

import com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.constants.AnalyticsLimitConstants

/**
 * Whether Google Analytics for Firebase accepts [name] as an event name: a letter, then up to 39
 * letters, digits or underscores, without a prefix reserved for Google's own events.
 */
internal fun isValidEventName(name: String): Boolean =
    AnalyticsLimitConstants.NAME_REGEX.matches(name) &&
        AnalyticsLimitConstants.RESERVED_EVENT_PREFIXES.none(name::startsWith)

/**
 * Whether Google Analytics for Firebase accepts [name] as an event parameter name: the event name
 * format, without a prefix reserved for Google's own parameters.
 */
internal fun isValidParamName(name: String): Boolean =
    AnalyticsLimitConstants.NAME_REGEX.matches(name) &&
        AnalyticsLimitConstants.RESERVED_PARAM_PREFIXES.none(name::startsWith)

/**
 * Whether Google Analytics for Firebase accepts [name] as a user property name: a letter, then up
 * to 23 letters, digits or underscores, without a prefix reserved for Google's own properties.
 */
internal fun isValidUserPropertyName(name: String): Boolean =
    AnalyticsLimitConstants.USER_PROPERTY_NAME_REGEX.matches(name) &&
        AnalyticsLimitConstants.RESERVED_USER_PROPERTY_PREFIXES.none(name::startsWith)
