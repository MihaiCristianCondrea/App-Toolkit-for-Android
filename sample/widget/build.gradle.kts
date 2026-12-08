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
}

android {
    namespace = "com.mihaicristiancondrea.android.apps.apptoolkit.widget"
    testOptions.unitTests.isReturnDefaultValues = true

    testOptions {
        // Robolectric resolves the system palette resources and the widget's layouts and manifest.
        unitTests.isIncludeAndroidResources = true
        unitTests.all { test ->
            test.jvmArgs(
                "--add-opens=java.base/java.io=ALL-UNNAMED",
                "--add-opens=java.base/java.lang=ALL-UNNAMED",
                "--add-opens=java.base/java.util=ALL-UNNAMED",
                "--add-exports=java.base/jdk.internal.access=ALL-UNNAMED",
            )
        }
    }
}

dependencies {
    implementation(project(":library:core:system"))
    testImplementation(project(":library:core:testing"))
    testImplementation(libs.androidx.glance.testing)
    testImplementation(libs.androidx.glance.appwidget.testing)
    // The Paint Chips tests run under Robolectric, which runs on JUnit 4.
    testImplementation(libs.androidx.test.ext.junit)
    testRuntimeOnly(libs.test.junit.vintage.engine)
    implementation(project(":sample:core:catalog"))
    // The system palettes and the Material Colors key its chips open.
    implementation(project(":sample:core:navigation"))
    api(project(":library:apptoolkit"))
    // The receiver and the widget extend Glance types.
    api(libs.bundles.androidx.glance)
}
