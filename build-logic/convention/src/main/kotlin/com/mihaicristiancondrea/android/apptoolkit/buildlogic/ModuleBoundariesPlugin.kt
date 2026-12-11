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

package com.mihaicristiancondrea.android.apptoolkit.buildlogic

import java.io.File
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency

/**
 * Enforces dependency and source-ownership rules for the sample application and the library.
 *
 * Applied to the root project, it registers [CHECK_TASK_NAME] and enforces the library's
 * dependency rules on every `:library:*` module. Sample modules apply it themselves through the
 * sample convention plugin.
 */
class ModuleBoundariesPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        if (target == target.rootProject) {
            registerRepositoryCheck(target)
            target.subprojects {
                if (path.startsWith(":library:")) enforceLibraryDependencies(this)
            }
            return
        }

        enforceProjectDependencies(target)
        target.tasks.matching { it.name == "check" }.configureEach {
            dependsOn(target.rootProject.tasks.named(CHECK_TASK_NAME))
        }
    }

    private fun registerRepositoryCheck(rootProject: Project) {
        rootProject.tasks.register(CHECK_TASK_NAME) {
            group = "verification"
            description = "Checks dependency, package, Kotlin declaration and telemetry boundaries."
            dependsOn(rootProject.gradle.includedBuild("declaration-checker").task(":checkDeclarations"))

            doLast {
                val sampleRoot = rootProject.layout.projectDirectory.dir("sample").asFile
                val sourceFiles = rootProject.fileTree(sampleRoot) {
                    include("**/src/**/*.kt")
                    exclude("**/build/**")
                }.files
                val libraryRoot = rootProject.layout.projectDirectory.dir("library").asFile
                val librarySourceFiles = rootProject.fileTree(libraryRoot) {
                    include("**/src/**/*.kt")
                    exclude("**/build/**")
                }.files

                val violations = mutableListOf<String>()
                checkSplitPackages(sampleRoot, sourceFiles, violations)
                checkSplitPackages(libraryRoot, librarySourceFiles, violations)
                checkAppOwnership(sampleRoot, sourceFiles, violations)
                checkSampleCore(sampleRoot, sourceFiles, violations)
                checkScreenTracking(sampleRoot, sourceFiles, violations)
                checkTreeConventions(sampleRoot, sourceFiles, violations)
                checkTreeConventions(libraryRoot, librarySourceFiles, violations)
                checkAnalyticsOwnership(sampleRoot, sourceFiles, violations)
                checkAnalyticsOwnership(libraryRoot, librarySourceFiles, violations)
                checkFeatureAnalyticsPlacement(sampleRoot, sourceFiles, violations)
                checkFeatureAnalyticsPlacement(libraryRoot, librarySourceFiles, violations)
                checkFeatureCapabilityUse(libraryRoot, librarySourceFiles, violations)

                if (violations.isNotEmpty()) {
                    throw GradleException(
                        buildString {
                            appendLine("Module boundary violations:")
                            violations.sorted().forEach { appendLine("- $it") }
                        },
                    )
                }
            }
        }
    }

    private fun enforceProjectDependencies(target: Project) {
        target.afterEvaluate {
            val projectPath = target.path
            val projectDependencies = target.configurations
                .flatMap { configuration -> configuration.dependencies.withType(ProjectDependency::class.java) }
                .mapTo(mutableSetOf()) { dependency -> dependency.path }

            // Only the app composes features. Core, integration and other reusable sample modules,
            // such as the widget, read a capability shared with a feature from a core module.
            if (projectPath.startsWith(":sample:") && projectPath != ":sample:app" &&
                !projectPath.startsWith(":sample:feature:")
            ) {
                projectDependencies.forEach { dependencyPath ->
                    check(!dependencyPath.startsWith(":sample:feature:")) {
                        "Architecture violation: $projectPath cannot depend on feature module $dependencyPath"
                    }
                    check(dependencyPath != ":sample:app") {
                        "Architecture violation: $projectPath cannot depend on the app module"
                    }
                }
            }

            if (projectPath.startsWith(":sample:feature:")) {
                projectDependencies.forEach { dependencyPath ->
                    check(!dependencyPath.startsWith(":sample:feature:") || dependencyPath == projectPath) {
                        "Architecture violation: $projectPath cannot depend on sibling feature $dependencyPath"
                    }
                    check(dependencyPath != ":sample:app") {
                        "Architecture violation: $projectPath cannot depend on the app module"
                    }
                }
            }
        }
    }

    /**
     * The library's rules: shared modules never reach up into features or the assembly module, the
     * library never depends on the sample, and features do not depend on each other: a feature
     * opens another's page by key, and `:library:apptoolkit` is the one module that knows them all.
     *
     * The exception is a shared feature capability in [SHARED_FEATURE_CAPABILITIES], such as the
     * settings module, whose contracts other features implement. A feature may depend on one
     * explicitly; the capability itself depends on no feature, so no cycle can form.
     * [checkFeatureCapabilityUse] reports a dependency on one that the feature does not use.
     */
    private fun enforceLibraryDependencies(target: Project) {
        target.afterEvaluate {
            val projectPath = target.path
            val projectDependencies = target.configurations
                .flatMap { configuration -> configuration.dependencies.withType(ProjectDependency::class.java) }
                .mapTo(mutableSetOf()) { dependency -> dependency.path }
            val shared = projectPath.startsWith(":library:core:") ||
                projectPath.startsWith(":library:integration:") ||
                projectPath == ":library:navigation" ||
                projectPath == ":library:shell"

            projectDependencies.forEach { dependencyPath ->
                check(projectPath != ":library:core:common" || dependencyPath != ":library:core:system") {
                    "Architecture violation: core system depends on common, so common cannot depend on system"
                }
                check(!dependencyPath.startsWith(":sample:")) {
                    "Architecture violation: library module $projectPath cannot depend on sample module $dependencyPath"
                }
                if (shared) {
                    check(!dependencyPath.startsWith(":library:feature:") && dependencyPath != ":library:apptoolkit") {
                        "Architecture violation: $projectPath cannot depend on $dependencyPath"
                    }
                }
                if (projectPath.startsWith(":library:feature:") && dependencyPath.startsWith(":library:feature:")) {
                    check(projectPath !in SHARED_FEATURE_CAPABILITIES || dependencyPath == projectPath) {
                        "Architecture violation: shared feature capability $projectPath cannot depend on feature $dependencyPath"
                    }
                    check(dependencyPath == projectPath || dependencyPath in SHARED_FEATURE_CAPABILITIES) {
                        "Architecture violation: $projectPath cannot depend on sibling feature $dependencyPath"
                    }
                }
            }
        }
        target.tasks.matching { it.name == "check" }.configureEach {
            dependsOn(target.rootProject.tasks.named(CHECK_TASK_NAME))
        }
    }

    private fun checkSplitPackages(
        root: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        val packageModules = mutableMapOf<String, MutableSet<String>>()
        sourceFiles.forEach { file ->
            val packageName = PACKAGE_REGEX.find(file.readText())?.groupValues?.get(1) ?: return@forEach
            packageModules.getOrPut(packageName, ::mutableSetOf).add(modulePath(root, file))
        }
        packageModules.filterValues { it.size > 1 }.forEach { (packageName, modules) ->
            violations += "Package $packageName is split across ${modules.sorted().joinToString()}"
        }
    }

    private fun checkAppOwnership(
        sampleRoot: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        sourceFiles.filterNot { modulePath(sampleRoot, it) == ":sample:app" }.forEach { file ->
            if (APP_OWNED_IMPORT_REGEX.containsMatchIn(file.readText())) {
                violations += "${file.relativeTo(sampleRoot)} imports app-owned composition code"
            }
        }
    }

    /**
     * The sample's core modules sit under its features, so none may import one. The features are
     * read from `sample/feature/`, so a new feature module is covered without editing this rule.
     */
    private fun checkSampleCore(
        sampleRoot: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        val features = sampleRoot.resolve("feature").listFiles(File::isDirectory).orEmpty().map { it.name }
        if (features.isEmpty()) return
        val featureImport = Regex(
            "(?m)^import\\s+com\\.mihaicristiancondrea\\.android\\.apps\\.apptoolkit\\.feature\\." +
                "(${features.joinToString("|") { Regex.escape(it) }})(\\.|$)",
        )
        sourceFiles.filter { modulePath(sampleRoot, it).startsWith(":sample:core:") }.forEach { file ->
            if (featureImport.containsMatchIn(file.readText())) {
                violations += "${file.relativeTo(sampleRoot)} imports a product feature"
            }
        }
    }

    /**
     * The objective part of the `layered-tree-review` skill: package names, where the standard
     * file kinds live, generic file names, and mapper names. Judgement calls, such as whether a
     * mapper or a use case is worth having, or whether an adapter bridges a real mismatch, stay in
     * the skill.
     */
    private fun checkTreeConventions(
        root: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        val mainFiles = sourceFiles.filter { "/src/main/" in it.invariantSeparatorsPath }
        val packagesByModule = mutableMapOf<String, MutableSet<String>>()
        mainFiles.forEach { file ->
            val text = file.readText()
            val packageName = PACKAGE_REGEX.find(text)?.groupValues?.get(1) ?: return@forEach
            val module = modulePath(root, file)
            packagesByModule.getOrPut(module, ::mutableSetOf).add(packageName)
            val where = "${file.relativeTo(root)}"
            val segments = packageName.split('.')

            if (UI_SEARCH_PACKAGE_REGEX.containsMatchIn(packageName)) {
                violations += "$where is in a `ui.search` package; settings search is the settings feature's " +
                    "`ui.features.search` subfeature, and a page's searchable rows are a `data.local` data source"
            }
            segments.firstOrNull { segment ->
                segment in BANNED_PACKAGE_SEGMENTS &&
                    !(segment == "providers" && CONTENT_PROVIDER_REGEX.containsMatchIn(text))
            }?.let { segment ->
                violations += "$where is in a `$segment` package; ${BANNED_PACKAGE_SEGMENTS.getValue(segment)}"
            }
            BANNED_FILE_SUFFIXES.firstOrNull { suffix -> file.name.endsWith(suffix) }?.let { suffix ->
                violations += "$where is named `*$suffix`; name the file for the responsibility it owns"
            }
            FILE_PLACEMENT.forEach { (suffix, rule) ->
                if (file.name.endsWith(suffix) && !rule.allows(packageName) &&
                    !isCompositionLocalDeclaration(file = file, packageName = packageName, text = text)
                ) {
                    violations += "$where: ${rule.message}"
                }
            }
            VAGUE_MAPPER_REGEX.find(text)?.let { match ->
                violations += "$where declares `${match.groupValues[1]}()`; name a mapper after the type it returns"
            }
        }

        packagesByModule.forEach { (module, packages) ->
            packages.mapNotNull { DOMAIN_ROOT_REGEX.find(it)?.value }.toSet().forEach { domainRoot ->
                if ("$domainRoot.usecases" !in packages) {
                    violations += "$module: `$domainRoot` holds no use cases; move its models to `data.models`"
                }
            }
        }
    }

    /**
     * Product analytics belong to the UI layer. Code under `data` and `domain` packages may take
     * `DiagnosticsReporter` for breadcrumbs and non-fatal reports, and `TelemetryCollection` where
     * it applies consent, but never the analytics contracts, events, GA4 helpers or SDK. A
     * repository returns its outcome and the screen that asked reports it.
     *
     * The telemetry transport is the deliberate exception: it implements analytics, so it has to
     * name them. [ANALYTICS_INFRASTRUCTURE_MODULES] lists it.
     */
    private fun checkAnalyticsOwnership(
        root: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        sourceFiles.filter { "/src/main/" in it.invariantSeparatorsPath }.forEach { file ->
            if (modulePath(root, file) in ANALYTICS_INFRASTRUCTURE_MODULES) return@forEach
            val text = file.readText()
            val packageName = PACKAGE_REGEX.find(text)?.groupValues?.get(1) ?: return@forEach
            val layer = packageName.split('.').firstOrNull { it == "data" || it == "domain" } ?: return@forEach
            ANALYTICS_REFERENCE_REGEX.find(text)?.let { match ->
                violations += "${file.relativeTo(root)} reports analytics from the $layer layer (" +
                    "${match.value.substringAfterLast('.')}); return the outcome and report it from the UI, " +
                    "or use DiagnosticsReporter for a breadcrumb or failure"
            }
        }
    }

    /**
     * A feature's analytics live in the feature, in its `ui/analytics` package: the events it
     * builds, their names and parameters. Screens and ViewModels call those builders instead of
     * building events inline, and the shared analytics module keeps only what several features use.
     */
    private fun checkFeatureAnalyticsPlacement(
        root: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        sourceFiles.filter { "/src/main/" in it.invariantSeparatorsPath }.forEach { file ->
            val module = modulePath(root, file)
            if (!module.startsWith(":${root.name}:feature:") && !module.startsWith(":${root.name}:integration:")) return@forEach
            if (FEATURE_ANALYTICS_PATH_REGEX.containsMatchIn(file.invariantSeparatorsPath)) return@forEach
            ANALYTICS_EVENT_BUILD_REGEX.find(file.readText())?.let { match ->
                violations += "${file.relativeTo(root)} builds ${match.groupValues[1]} outside ui/analytics; " +
                    "add a builder to the feature's ui/analytics package and call it"
            }
        }
    }

    /**
     * A feature that depends on a shared feature capability must use it: some main source file of
     * the feature imports the capability's package. Otherwise the dependency is unnecessary.
     */
    private fun checkFeatureCapabilityUse(
        libraryRoot: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        val mainFilesByModule = sourceFiles
            .filter { "/src/main/" in it.invariantSeparatorsPath }
            .groupBy { modulePath(libraryRoot, it) }
        libraryRoot.resolve("feature").listFiles(File::isDirectory).orEmpty().forEach { moduleDir ->
            val buildFile = moduleDir.resolve("build.gradle.kts").takeIf(File::isFile) ?: return@forEach
            val module = ":library:feature:${moduleDir.name}"
            PROJECT_DEPENDENCY_REGEX.findAll(buildFile.readText())
                .map { it.groupValues[1] }
                .filter { it != module }
                .mapNotNull { dependency -> SHARED_FEATURE_CAPABILITIES[dependency]?.let { dependency to it } }
                .forEach { (dependency, packageName) ->
                    val importRegex = Regex("(?m)^import\\s+${Regex.escape(packageName)}\\.")
                    val used = mainFilesByModule[module].orEmpty().any { importRegex.containsMatchIn(it.readText()) }
                    if (!used) {
                        violations += "$module depends on $dependency but no main source imports $packageName; remove the dependency"
                    }
                }
        }
    }

    private fun checkScreenTracking(
        sampleRoot: File,
        sourceFiles: Set<File>,
        violations: MutableList<String>,
    ) {
        sourceFiles.forEach { file ->
            if (INLINE_SCREEN_NAME_REGEX.containsMatchIn(file.readText())) {
                violations += "${file.relativeTo(sampleRoot)} uses an inline analytics screen name"
            }
        }
    }

    private fun isCompositionLocalDeclaration(
        file: File,
        packageName: String,
        text: String,
    ): Boolean {
        if (!packageName.endsWith(".ui.compositions") || !file.name.startsWith("Local")) return false
        val propertyPattern = Regex(
            "(?m)^(?:(?:public|internal|private)\\s+)?val\\s+${Regex.escape(file.nameWithoutExtension)}\\b[^=]*=\\s*" +
                "(?:staticCompositionLocalOf|compositionLocalOf|compositionLocalWithComputedDefaultOf)\\b",
        )
        return propertyPattern.containsMatchIn(text) && !PLACED_TYPE_DECLARATION_REGEX.containsMatchIn(text)
    }

    /** The Gradle path of the module under [root], `sample` or `library`, that owns [file]. */
    private fun modulePath(root: File, file: File): String {
        val segments = file.relativeTo(root).invariantSeparatorsPath.split('/')
        val moduleSegments = if (segments.first() in NESTED_MODULE_GROUPS) {
            segments.take(2)
        } else {
            segments.take(1)
        }
        return ":${root.name}:${moduleSegments.joinToString(":")}"
    }

    private companion object {
        const val CHECK_TASK_NAME = "checkModuleBoundaries"
        val NESTED_MODULE_GROUPS = setOf("core", "feature", "integration")

        val PACKAGE_REGEX = Regex("(?m)^package\\s+([A-Za-z0-9_.]+)")
        val APP_OWNED_IMPORT_REGEX = Regex(
            "(?m)^import\\s+com\\.mihaicristiancondrea\\.android\\.apps\\.apptoolkit\\.(?:app\\.(?:main|integration|navigation)|ui\\.navigation)(\\.|$)",
        )

        /** Package names outside the tree's vocabulary, with the name to use instead. */
        val BANNED_PACKAGE_SEGMENTS = mapOf(
            "presentation" to "UI code lives in `ui`",
            "datasource" to "data sources live directly in `data/local` or `data/remote`",
            "datasources" to "data sources live directly in `data/local` or `data/remote`",
            "usecase" to "use `domain.usecases`",
            "repository" to "use `data.repositories`",
            "mapper" to "use `mappers`",
            "model" to "use `models`",
            "state" to "use `states`",
            "view" to "use `views`",
            "contract" to "use `contracts`",
            "util" to "use the declaration's owning responsibility",
            "utils" to "use the declaration's owning responsibility",
            "helper" to "use the declaration's owning responsibility",
            "helpers" to "use the declaration's owning responsibility",
            "base" to "shared screen parts live in `core.ui.screen`",
            "providers" to "name the package for what it holds, such as `views.slots` for replaceable " +
                "composable content; only an Android `ContentProvider` lives in `providers`",
        )

        /** An Android content provider, the one kind of class a `providers` package holds. */
        val CONTENT_PROVIDER_REGEX = Regex(":\\s*ContentProvider\\(")

        /** File names that say nothing about the responsibility inside. */
        val BANNED_FILE_SUFFIXES = listOf("Utils.kt", "Util.kt", "Helpers.kt", "Helper.kt")

        val UI_SEARCH_PACKAGE_REGEX = Regex("\\.ui\\.search(\\.|$)")
        val PROJECT_DEPENDENCY_REGEX = Regex("project\\(\"(:[^\"]+)\"\\)")

        const val TOOLKIT_PACKAGE = "com.mihaicristiancondrea.android.libs.apptoolkit"
        /**
         * Library features that other features may depend on, with their root package: shared
         * capabilities whose contracts other features implement, such as the settings search data
         * sources each settings page registers.
         */
        val SHARED_FEATURE_CAPABILITIES = mapOf(
            ":library:feature:settings" to "${TOOLKIT_PACKAGE}.feature.settings",
        )

        class Placement(val message: String, val allows: (String) -> Boolean)

        /** Where the file kinds named by their suffix must live. */
        val FILE_PLACEMENT = mapOf(
            "Dto.kt" to Placement("a DTO lives in `data.remote.models`") { it.endsWith(".data.remote.models") },
            "UseCase.kt" to Placement("a use case lives in `domain.usecases`") { it.endsWith(".domain.usecases") },
            "UiState.kt" to Placement("a UI state lives in a `ui` package's `states`") {
                it.endsWith(".states") && ".ui" in it
            },
            "ViewModel.kt" to Placement("a ViewModel lives in `ui` or a `ui.features.<name>` subfeature") {
                it.endsWith(".ui") || VIEW_MODEL_FEATURE_PACKAGE_REGEX.containsMatchIn(it) ||
                    it.endsWith(".core.ui.screen")
            },
            "DataSource.kt" to Placement("a data source lives in `data.local` or `data.remote`") {
                ".data.local" in it || ".data.remote" in it
            },
            "Repository.kt" to Placement("a repository lives in `data.repositories`") {
                it.endsWith(".data.repositories") || it.endsWith(".core.testing")
            },
            "Launcher.kt" to Placement("a launcher, which opens UI from outside a composition, lives in `ui.launchers`") {
                it.endsWith(".ui.launchers")
            },
            "Service.kt" to Placement("an Android service lives in `services`") { it.endsWith(".services") },
        )

        val PLACED_TYPE_SUFFIXES: String = FILE_PLACEMENT.keys.joinToString(separator = "|") { suffix ->
            Regex.escape(suffix.removeSuffix(".kt"))
        }
        val PLACED_TYPE_DECLARATION_REGEX = Regex(
            "(?m)^(?:(?:public|internal|private|sealed|abstract|open|data|value|enum|annotation)\\s+)*" +
                "(?:class|interface|object)\\s+[A-Za-z0-9_]*(?:$PLACED_TYPE_SUFFIXES)\\b",
        )

        val VAGUE_MAPPER_REGEX = Regex("(?m)^\\s*(?:\\w+\\s+)*fun\\s+(?:<[^>]+>\\s*)?[\\w.<>?, ]+\\.(toDomain|toModel|toData|toUi|toEntity|toDto)\\(")
        val DOMAIN_ROOT_REGEX = Regex("^.*?\\.domain(?=\\.|$)")
        val VIEW_MODEL_FEATURE_PACKAGE_REGEX = Regex("\\.ui\\.features\\.\\w+$")
        val FEATURE_ANALYTICS_PATH_REGEX = Regex("/ui/(?:features/[^/]+/)?analytics/")

        /** Building an analytics event: a call to its constructor. */
        val ANALYTICS_EVENT_BUILD_REGEX = Regex("\\b(AnalyticsEvent|Ga4EventData)\\(")

        /** Modules that implement telemetry, and so may name analytics from their data layer. */
        val ANALYTICS_INFRASTRUCTURE_MODULES = setOf(":library:core:telemetry", ":library:integration:firebase")

        /** The analytics contracts, events, GA4 helpers, UI analytics and the analytics SDK. */
        val ANALYTICS_REFERENCE_REGEX = Regex(
            "com\\.mihaicristiancondrea\\.android\\.libs\\.apptoolkit\\.(" +
                "core\\.telemetry\\.(data\\.repositories|models|contracts\\.AnalyticsReporter)\\b|" +
                "core\\.ui\\.(?:(?:views|models)\\.)?analytics\\b|" +
                "core\\.ui\\.compositions\\.(LocalTelemetry|ProvideTelemetry|rememberTelemetry)\\b|" +
                "core\\.ui\\.extensions\\.logGa4Event\\b)" +
                "|com\\.google\\.firebase\\.analytics\\b",
        )
        val INLINE_SCREEN_NAME_REGEX = Regex("screenName\\s*=\\s*\"")
    }
}
