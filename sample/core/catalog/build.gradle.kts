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

plugins {
    id("com.mihaicristiancondrea.android.apptoolkit.sample-module")
    // The API DTOs and the cache records are @Serializable. Without this plugin they compile but
    // have no generated serializer, and every decode fails at runtime with SerializationException.
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.mihaicristiancondrea.android.apps.apptoolkit.core.catalog"
}

dependencies {
    // The repository's contract and models are read by the apps feature and the widget, and its
    // data sources take Toolkit types (Ktor client, dispatchers, diagnostics), so it is exposed.
    api(project(":library:apptoolkit"))
    testImplementation(project(":library:core:testing"))
}
