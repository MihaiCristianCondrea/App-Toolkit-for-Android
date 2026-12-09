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

import com.mihaicristiancondrea.android.apptoolkit.buildlogic.DOKKA_SITE_PLUGIN
import com.mihaicristiancondrea.android.apptoolkit.buildlogic.checkDokkaWarnings

plugins {
    id("com.mihaicristiancondrea.android.apptoolkit.module-boundaries")
    id("com.mihaicristiancondrea.android.apptoolkit.baseline-profiles")
    alias(notation = libs.plugins.android.application) apply false
    alias(notation = libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.androidx.baselineprofile) apply false
    alias(notation = libs.plugins.kotlin.compose) apply false
    alias(notation = libs.plugins.kotlin.serialization) apply false
    alias(notation = libs.plugins.google.mobile.services) apply false
    alias(notation = libs.plugins.firebase.crashlytics) apply false
    alias(notation = libs.plugins.firebase.performance) apply false
    alias(notation = libs.plugins.about.libraries) apply true
    alias(notation = libs.plugins.mannodermaus.android.junit5) apply false
    alias(notation = libs.plugins.roborazzi) apply false
}

val publishingGroupId = providers.gradleProperty("JITPACK_GROUP_ID")
val publishingVersion = providers.gradleProperty("PUBLISHING_VERSION")

subprojects {
    // Keep sample and library coordinates distinct: mirrored project names under one group can resolve as self-dependencies.
    group = if (path.startsWith(":sample")) "${publishingGroupId.get()}.sample" else publishingGroupId.get()
    version = publishingVersion.get()

    // Aggregate the modules that opt in through the library publishing convention.
    val modulePath = path
    pluginManager.withPlugin("com.mihaicristiancondrea.android.apptoolkit.library-publish") {
        rootProject.dependencies {
            add("dokka", project(modulePath))
        }
    }
}

dokka {
    moduleName.set("App Toolkit for Android")
    moduleVersion.set(publishingVersion)
}

dependencies { dokkaPlugin(DOKKA_SITE_PLUGIN) }

checkDokkaWarnings()
