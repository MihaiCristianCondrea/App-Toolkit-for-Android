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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.data.constants

/**
 * The stack frames that identify the UMP SDK's consent-info read failure, for
 * [ConsentSdkCrashGuard][com.mihaicristiancondrea.android.libs.apptoolkit.integration.consent.startup.ConsentSdkCrashGuard].
 */
internal object ConsentSdkConstants {
    /** The JDK class whose read throws inside the SDK. */
    const val SCANNER_CLASS_NAME: String = "java.util.Scanner"

    /** The package prefix of the SDK's own obfuscated classes. */
    const val CONSENT_SDK_PACKAGE: String = "com.google.android.gms.internal.consent_sdk"
}
