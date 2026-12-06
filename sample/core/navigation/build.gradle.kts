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
    // The keys are @Serializable so the shell can save its back stacks. Without this plugin they
    // compile but have no generated serializer, and restoring a saved stack fails at runtime.
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation"
}

dependencies {
    // The keys implement Navigation3's NavKey and are read by the app's graph, so the navigation
    // module, which carries Navigation3 and the serialization runtime, is exposed.
    api(project(":library:navigation"))
}
