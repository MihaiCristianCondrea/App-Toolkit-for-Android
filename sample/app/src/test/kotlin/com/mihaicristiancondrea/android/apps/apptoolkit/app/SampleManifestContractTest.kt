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

package com.mihaicristiancondrea.android.apps.apptoolkit.app

import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MaterialColorsLink
import com.mihaicristiancondrea.android.apps.apptoolkit.core.navigation.ui.navigation.MoreAppsLink
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

/**
 * Guards the sample host's side of the manifest and resource contracts that `:library:apptoolkit`
 * defines. The library's `ManifestContractTest` checks the toolkit's side.
 *
 * The host links the locale resource because Android does not merge `localeConfig` from a library
 * into the final application manifest. The defaults the toolkit now owns must not come back to the
 * sample, and the sample overrides only the identity strings it changes.
 */
class SampleManifestContractTest {

    @Test
    fun `sample host links the toolkit locale config and keeps no copy of the toolkit defaults`() {
        FORMER_SAMPLE_DEFAULT_RESOURCES.forEach { relativePath ->
            assertFalse(File(repositoryRoot, relativePath).exists())
        }
        assertContains(File(repositoryRoot, SAMPLE_MANIFEST).readText(), "android:localeConfig=\"@xml/config_locales\"")
    }

    @Test
    fun `toolkit identity placeholders are overridden by the sample host`() {
        val sampleResources = File(repositoryRoot, SAMPLE_IDENTITY_RESOURCES).readText()

        SAMPLE_IDENTITY_OVERRIDES.forEach { (name, value) ->
            assertEquals(value, untranslatableStringValue(sampleResources, name))
            assertEquals(
                listOf(TOOLKIT_IDENTITY_RESOURCES, SAMPLE_IDENTITY_RESOURCES).sorted(),
                resourceDefinitions(name).sorted(),
            )
        }
        assertEquals(listOf(TOOLKIT_IDENTITY_RESOURCES), resourceDefinitions("copyright"))
    }

    /**
     * The shell opens the page a deep link maps an intent to, at launch and for the intents a
     * running activity receives, so the shortcut needs only the mapping in the graph.
     */
    @Test
    fun `settings shortcut enters through the exported sample launcher`() {
        val shortcut = File(repositoryRoot, SAMPLE_SHORTCUTS).readText()
        val buildScript = File(repositoryRoot, SAMPLE_BUILD_SCRIPT).readText()
        val mainActivity = File(repositoryRoot, SAMPLE_MAIN_ACTIVITY_SOURCE).readText()
        val appGraph = File(repositoryRoot, SAMPLE_APP_GRAPH_SOURCE).readText()
        val intentActions = File(repositoryRoot, SAMPLE_INTENT_ACTIONS_SOURCE).readText()

        val intentBlock = Regex("""<intent\b[^>]*/>""", RegexOption.DOT_MATCHES_ALL)
            .find(shortcut)
            ?.value
        assertNotNull(intentBlock)
        assertContains(intentBlock, "android:action=\"$OPEN_SETTINGS_ACTION\"")
        assertContains(intentBlock, "android:targetClass=\"$SAMPLE_MAIN_ACTIVITY\"")
        assertContains(intentBlock, "android:targetPackage=\"$SAMPLE_APPLICATION_ID\"")
        assertFalse("@string/" in intentBlock)
        assertContains(buildScript, "val releasedApplicationId = \"$SAMPLE_APPLICATION_ID\"")
        assertContains(buildScript, "applicationId = releasedApplicationId")
        assertContains(mainActivity, "ShellHost(")
        assertContains(intentActions, "ACTION_OPEN_SETTINGS: String = \"$OPEN_SETTINGS_ACTION\"")
        assertContains(appGraph, "action(AppIntentActions.ACTION_OPEN_SETTINGS) { SettingsScreen }")
    }

    @Test
    fun `application preferences enter through the exported sample launcher`() {
        val manifest = File(repositoryRoot, SAMPLE_MANIFEST).readText().replace(XML_COMMENT, "")
        val activity = Regex(
            """<activity\b[^>]*android:name="\.app\.main\.ui\.MainActivity"[^>]*>.*?</activity>""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(manifest)?.value

        assertNotNull(activity)
        assertContains(activity, "android:exported=\"true\"")
        val filters = Regex("""<intent-filter\b[^>]*>.*?</intent-filter>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(activity).map { it.value }.toList()
        val preferences = filters.single {
            "android.intent.action.APPLICATION_PREFERENCES" in it
        }
        assertContains(preferences, "android.intent.category.DEFAULT")
        assertFalse("android.intent.action.MAIN" in preferences)
        assertFalse("android.intent.category.LAUNCHER" in preferences)
    }

    /**
     * A Paint Chips widget chip sends `MaterialColorsLink.intentFor`, an implicit intent for this
     * package, so the launcher activity must answer its action with the colour's data.
     */
    @Test
    fun `Paint Chips chips enter through the sample launcher with the colour in the data`() {
        val manifest = File(repositoryRoot, SAMPLE_MANIFEST).readText().replace(XML_COMMENT, "")
        val activity = Regex(
            """<activity\b[^>]*android:name="\.app\.main\.ui\.MainActivity"[^>]*>.*?</activity>""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(manifest)?.value

        assertNotNull(activity)
        val chips = Regex("""<intent-filter\b[^>]*>.*?</intent-filter>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(activity).map { it.value }
            .single { "${MaterialColorsLink.ACTION_OPEN_SYSTEM_COLOR}\"" in it }
        assertContains(chips, "android.intent.category.DEFAULT")
        assertContains(chips, "android:scheme=\"${MaterialColorsLink.SCHEME}\"")
        assertContains(chips, "android:host=\"${MaterialColorsLink.HOST}\"")
    }

    /**
     * The App Icons widget's arrow sends `MoreAppsLink.intentFor`, an implicit intent for this
     * package, so the launcher activity must answer its action and URI to open More apps in Quick Tools.
     */
    @Test
    fun `App Icons widget arrow enters through the sample launcher with the More Apps link`() {
        val manifest = File(repositoryRoot, SAMPLE_MANIFEST).readText().replace(XML_COMMENT, "")
        val activity = Regex(
            """<activity\b[^>]*android:name="\.app\.main\.ui\.MainActivity"[^>]*>.*?</activity>""",
            RegexOption.DOT_MATCHES_ALL,
        ).find(manifest)?.value

        assertNotNull(activity)
        val moreAppsFilter = Regex("""<intent-filter\b[^>]*>.*?</intent-filter>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(activity).map { it.value }
            .single { "${MoreAppsLink.ACTION_OPEN_MORE_APPS}\"" in it }
        assertContains(moreAppsFilter, "android.intent.category.DEFAULT")
        assertContains(moreAppsFilter, "android:scheme=\"${MoreAppsLink.SCHEME}\"")
        assertContains(moreAppsFilter, "android:host=\"${MoreAppsLink.HOST}\"")
    }

    /** The toolkit declares the permission usage entry point; a second one here would give the system two. */
    @Test
    fun `sample host declares no permission usage entry point`() {
        assertFalse("VIEW_PERMISSION_USAGE" in File(repositoryRoot, SAMPLE_MANIFEST).readText())
    }

    /**
     * AGP takes the namespace from Gradle, so a module needs a manifest only when it declares
     * permissions, queries, features or components. An empty placeholder in one module and
     * none in its sibling hides which modules actually change the merged host manifest.
     */
    @Test
    fun `sample module manifests exist only to contribute entries`() {
        val offenders = File(repositoryRoot, SAMPLE_ROOT)
            .walkTopDown()
            .onEnter { it.name != "build" && it.name != ".gradle" }
            .filter { it.isFile && it.name == MANIFEST_FILE }
            .filter { MAIN_SOURCE_SET in it.invariantPath() }
            .filterNot { manifest ->
                MANIFEST_CHILD.containsMatchIn(manifest.readText().replace(XML_COMMENT, ""))
            }
            .map { it.relativePath() }
            .toList()

        assertEquals(emptyList(), offenders)
    }

    private fun File.invariantPath(): String = path.replace(File.separatorChar, '/')

    private fun File.relativePath(): String = relativeTo(repositoryRoot).invariantPath()

    /**
     * Value of an untranslatable `<string>` declaration, or `null` when it is missing or
     * translatable. Extra attributes such as a `tools:ignore` suppression are tolerated so the
     * contract stays pinned to the name and value rather than to one attribute spelling.
     */
    private fun untranslatableStringValue(contents: String, resourceName: String): String? =
        Regex("<string\\s+name=\"$resourceName\"[^>]*\\btranslatable=\"false\"[^>]*>(.*?)</string>")
            .find(contents)
            ?.groupValues
            ?.get(1)

    private fun resourceDefinitions(resourceName: String): List<String> =
        listOf(LIBRARY_ROOT, SAMPLE_ROOT).flatMap { sourceRoot ->
            File(repositoryRoot, sourceRoot)
                .walkTopDown()
                .onEnter { it.name != "build" && it.name != ".gradle" }
                .filter { file ->
                    file.isFile &&
                        file.extension == "xml" &&
                        MAIN_RESOURCES in file.invariantPath() &&
                        "<string name=\"$resourceName\"" in file.readText()
                }
                .map { it.relativePath() }
                .toList()
        }

    private companion object {
        const val LIBRARY_ROOT = "library"
        const val SAMPLE_ROOT = "sample"
        const val MANIFEST_FILE = "AndroidManifest.xml"
        const val MAIN_SOURCE_SET = "/src/main/"
        const val MAIN_RESOURCES = "/src/main/res/"
        const val SETTINGS_FILE = "settings.gradle.kts"
        const val SAMPLE_MANIFEST = "sample/app/src/main/AndroidManifest.xml"
        const val SAMPLE_SHORTCUTS = "sample/app/src/main/res/xml/shortcuts.xml"
        const val SAMPLE_BUILD_SCRIPT = "sample/app/build.gradle.kts"
        const val OPEN_SETTINGS_ACTION = "com.d4rk.android.apps.apptoolkit.action.OPEN_SETTINGS"
        const val SAMPLE_APPLICATION_ID = "com.d4rk.android.apps.apptoolkit"
        const val SAMPLE_MAIN_ACTIVITY =
            "com.mihaicristiancondrea.android.apps.apptoolkit.app.main.ui.MainActivity"
        const val SAMPLE_MAIN_ACTIVITY_SOURCE =
            "sample/app/src/main/kotlin/com/mihaicristiancondrea/android/apps/apptoolkit/" +
                "app/main/ui/MainActivity.kt"
        const val SAMPLE_APP_GRAPH_SOURCE =
            "sample/app/src/main/kotlin/com/mihaicristiancondrea/android/apps/apptoolkit/" +
                "ui/navigation/AppGraph.kt"
        const val SAMPLE_INTENT_ACTIONS_SOURCE =
            "sample/app/src/main/kotlin/com/mihaicristiancondrea/android/apps/apptoolkit/" +
                "ui/constants/AppIntentActions.kt"

        val FORMER_SAMPLE_DEFAULT_RESOURCES = listOf(
            "sample/core/ui/src/main/res/values/themes.xml",
            "sample/core/ui/src/main/res/values/colors.xml",
            "sample/core/ui/src/main/res/drawable-anydpi/ic_shortcut_settings_foreground.xml",
            "sample/app/src/main/res/xml/backup_rules.xml",
            "sample/app/src/main/res/xml/config_locales.xml",
            "sample/app/src/main/res/xml/data_extraction_rules.xml",
        )

        const val TOOLKIT_IDENTITY_RESOURCES =
            "library/core/common/src/main/res/values/untranslatable_strings.xml"
        const val SAMPLE_IDENTITY_RESOURCES =
            "sample/app/src/main/res/values/untranslatable_strings.xml"

        val SAMPLE_IDENTITY_OVERRIDES = mapOf(
            "app_full_name" to "App Toolkit for Android",
            "app_name" to "App Toolkit",
        )

        val XML_COMMENT = Regex("""<!--.*?-->""", RegexOption.DOT_MATCHES_ALL)
        val MANIFEST_CHILD = Regex("""<(?!\?|/|manifest\b)[\w-]+""")

        val repositoryRoot: File = generateSequence(File("").absoluteFile) { it.parentFile }
            .firstOrNull { File(it, SETTINGS_FILE).isFile }
            ?: error("Could not locate $SETTINGS_FILE above ${File("").absolutePath}")
    }
}
