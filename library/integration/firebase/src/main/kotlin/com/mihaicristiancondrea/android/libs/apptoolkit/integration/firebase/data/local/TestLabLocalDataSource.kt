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

package com.mihaicristiancondrea.android.libs.apptoolkit.integration.firebase.data.local

/**
 * Whether the app runs on a Firebase Test Lab device, which includes the Google Play pre-launch
 * report robots. Those runs install the app afresh each time, so every run would count as a new
 * user in analytics.
 */
interface TestLabLocalDataSource {
    /** True on a Test Lab or pre-launch report device. Read once; it never changes while the app runs. */
    val isTestLabDevice: Boolean
}
