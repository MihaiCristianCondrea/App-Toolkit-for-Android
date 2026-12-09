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

package com.mihaicristiancondrea.android.apptoolkit.buildlogic.declarations

import org.jetbrains.kotlin.CoreEnvironmentDeprecation
import org.jetbrains.kotlin.cli.extensionsStorage
import org.jetbrains.kotlin.cli.jvm.compiler.EnvironmentConfigFiles
import org.jetbrains.kotlin.cli.jvm.compiler.KotlinCoreEnvironment
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtAnnotated
import org.jetbrains.kotlin.psi.KtAnnotationEntry
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtClass
import org.jetbrains.kotlin.psi.KtClassOrObject
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtPsiFactory
import org.jetbrains.kotlin.psi.KtQualifiedExpression
import org.jetbrains.kotlin.psi.KtUserType

/** Checks declaration shapes that Kotlin PSI can identify without resolving a module's classpath. */
@OptIn(CoreEnvironmentDeprecation::class, CompilerConfiguration.Internals::class, ExperimentalCompilerApi::class)
internal class KotlinDeclarationPlacement : AutoCloseable {
    private val disposable = Disposer.newDisposable()
    private val environment = KotlinCoreEnvironment.createForProduction(
        disposable,
        CompilerConfiguration().apply { extensionsStorage = CompilerPluginRegistrar.ExtensionStorage() },
        EnvironmentConfigFiles.JVM_CONFIG_FILES,
    )
    private val factory = KtPsiFactory(environment.project, markGenerated = false)

    fun violations(relativePath: String, source: String): List<String> = buildList {
        val name = relativePath.substringAfterLast('/')
        val stem = name.removeSuffix(".kt")
        val file = factory.createFile(name, source.removePrefix("\uFEFF").replace("\r\n", "\n"))
        val annotations = ImportedAnnotations(file)
        val topLevel = file.declarations.filterIsInstance<KtNamedDeclaration>()
        val packageSegments = file.packageFqName.pathSegments().map { it.asString() }

        if ("data" !in packageSegments && ("ui" in packageSegments || "domain" in packageSegments)) {
            for (directive in file.importDirectives) {
                val segments = directive.importedFqName?.pathSegments()?.map { it.asString() } ?: continue
                if (isPreferenceStorageImport(segments)) {
                    add("$relativePath:${lineNumber(file, directive.textOffset)} keep DataStore preference keys in the data layer")
                } else if (isDataSourceRepresentationImport(segments)) {
                    add("$relativePath:${lineNumber(file, directive.textOffset)} use a data or domain model instead of importing a data source representation")
                }
            }
        }

        if ("ui" in packageSegments) {
            val systemModels = file.importDirectives.mapNotNull { directive ->
                val imported = directive.importedFqName ?: return@mapNotNull null
                if (!imported.parent().asString().endsWith(".core.system.data.models")) return@mapNotNull null
                directive.aliasName ?: imported.shortName().asString()
            }.toSet()
            for (declaration in topLevel) {
                val parameters = when {
                    declaration is KtNamedFunction && annotations.isComposable(declaration) ->
                        declaration.valueParameters
                    declaration is KtClass && declaration.name?.endsWith("UiState") == true ->
                        declaration.primaryConstructorParameters
                    else -> continue
                }
                for (parameter in parameters) {
                    val type = parameter.typeReference ?: continue
                    val usesSystemModel = PsiTreeUtil.collectElementsOfType(type, KtUserType::class.java).any { userType ->
                        userType.referencedName in systemModels ||
                            ".core.system.data.models." in userType.text
                    }
                    if (usesSystemModel) {
                        add("$relativePath:${lineNumber(file, parameter.textOffset)} map system data to a UI model before exposing it")
                    }
                }
            }
        }

        if (!stem.endsWith("Preview")) {
            for (entry in PsiTreeUtil.collectElementsOfType(file, KtAnnotationEntry::class.java)) {
                if (annotations.matches(entry, PREVIEW_PACKAGE, PREVIEW_NAMES)) {
                    add("$relativePath:${lineNumber(file, entry.textOffset)} place Compose previews in a *Preview.kt file")
                }
            }
        }

        // An entry point file holds the stateful entry point and its stateless content only.
        val isEntryPoint = "ui" in packageSegments && "views" !in packageSegments &&
            ENTRY_POINT_SUFFIXES.any(stem::endsWith) && topLevel.any { declaration ->
                declaration is KtNamedFunction && declaration.name == stem && annotations.isComposable(declaration)
            }
        for (declaration in topLevel) {
            val symbol = declaration.name ?: continue
            // A repository is an interface beside its implementation, so callers depend on the contract.
            if (declaration is KtClassOrObject && symbol.endsWith("Repository") &&
                !(declaration is KtClass && declaration.isInterface()) &&
                declaration.superTypeListEntries.none { entry -> entry.typeAsUserType?.referencedName?.endsWith("Repository") == true }
            ) {
                add("$relativePath:${lineNumber(file, declaration.textOffset)} `$symbol` must declare a direct supertype whose name ends with `Repository`")
            }
            // A data source is the data layer's boundary to one source, so it lives where its source
            // does: `data.local` for storage, resources and platform state, `data.remote` for the network.
            if (declaration is KtClassOrObject && symbol.endsWith("DataSource") && !isDataSourcePackage(packageSegments)) {
                add("$relativePath:${lineNumber(file, declaration.textOffset)} move `$symbol` to a `data.local` or `data.remote` package")
            }
            // A Koin module is a typed property, so every caller loads the same definitions. This covers
            // `di` and its subpackages, such as `di/modules`.
            if ("di" in packageSegments && declaration is KtNamedFunction &&
                declaration.receiverTypeReference == null && declaration.valueParameters.isEmpty() &&
                declaration.typeReference?.text == "Module" && declaration.annotationEntries.none { it.shortName?.asString() == "Deprecated" }
            ) {
                add("$relativePath:${lineNumber(file, declaration.textOffset)} declare `$symbol` as a `val $symbol: Module`")
            }
        }

        if (packageSegments.takeLast(n = 2) == listOf("ui", "compositions")) {
            for (declaration in topLevel) {
                val symbol = declaration.name ?: continue
                if (declaration is KtClassOrObject && PLACED_TYPE_SUFFIXES.any(symbol::endsWith)) {
                    add(
                        "$relativePath:${lineNumber(file, declaration.textOffset)} move `$symbol` out of ui.compositions into its owning package",
                    )
                }
            }
            if (stem.startsWith("Local") && !declaresCompositionLocal(topLevel = topLevel, expectedName = stem)) {
                add(
                    "$relativePath:1 declare `val $stem` with `compositionLocalOf` or move $name out of ui.compositions",
                )
            }
        }

        if (isEntryPoint) {
            for (declaration in topLevel) {
                val symbol = declaration.name ?: continue
                if (symbol == stem || symbol == "${stem}Content") continue
                // Compose names UI composables in PascalCase and value-returning ones in camelCase.
                val privateRenderer = declaration is KtNamedFunction && annotations.isComposable(declaration) &&
                    symbol.first().isUpperCase()
                if (!declaration.hasModifier(KtTokens.PRIVATE_KEYWORD) || privateRenderer) {
                    add("$relativePath:${lineNumber(file, declaration.textOffset)} move `$symbol` out of $name. Keep $stem and ${stem}Content together")
                }
            }
        }
    }

    private fun declaresCompositionLocal(
        topLevel: List<KtNamedDeclaration>,
        expectedName: String,
    ): Boolean = topLevel.filterIsInstance<KtProperty>().any { property ->
        if (property.isVar || property.name != expectedName) return@any false
        val initializer = property.initializer
        val call = when (initializer) {
            is KtCallExpression -> initializer
            is KtQualifiedExpression -> initializer.selectorExpression as? KtCallExpression
            else -> null
        } ?: return@any false
        call.calleeExpression?.text in COMPOSITION_LOCAL_FACTORIES
    }

    private fun isDataSourcePackage(segments: List<String>): Boolean =
        segments.windowed(size = 2).any { (layer, source) -> layer == "data" && source in setOf("local", "remote") }

    private fun isDataSourceRepresentationImport(segments: List<String>): Boolean =
        segments.windowed(size = 3).any { (layer, source, responsibility) ->
            layer == "data" && source in setOf("local", "remote") &&
                responsibility in setOf("models", "converters")
        }

    private fun isPreferenceStorageImport(segments: List<String>): Boolean {
        val dataIndex = segments.indexOf("data")
        if (dataIndex == -1) return false
        val ownerIndex = if (segments.getOrNull(dataIndex + 1) == "local") dataIndex + 2 else dataIndex + 1
        if (segments.getOrNull(ownerIndex) != "constants") return false
        val owner = segments.getOrNull(ownerIndex + 1) ?: return false
        return owner.endsWith("PreferenceKeys") || owner in PREFERENCE_STORAGE_NAMES
    }

    private fun lineNumber(file: KtFile, offset: Int): Int =
        (file.viewProvider.document?.getLineNumber(offset) ?: file.text.take(offset).count { it == '\n' }) + 1

    override fun close() = Disposer.dispose(disposable)

    private class ImportedAnnotations(file: KtFile) {
        private val explicit = file.importDirectives.filterNot { it.isAllUnder }.mapNotNull { directive ->
            val fqName = directive.importedFqName ?: return@mapNotNull null
            (directive.aliasName ?: fqName.shortName().asString()) to fqName.asString()
        }.toMap()
        private val wildcard = file.importDirectives.filter { it.isAllUnder }
            .mapNotNull { it.importedFqName?.asString() }.toSet()

        fun isComposable(declaration: KtAnnotated): Boolean =
            declaration.annotationEntries.any { matches(it, "androidx.compose.runtime", setOf("Composable")) }

        fun matches(entry: KtAnnotationEntry, packageName: String, shortNames: Set<String>): Boolean {
            val type = entry.typeReference?.typeElement as? KtUserType ?: return false
            val shortName = type.referencedName ?: return false
            val qualified = if (type.qualifier == null) explicit[shortName] else type.text
            if (qualified != null) {
                return qualified.substringBeforeLast('.') == packageName &&
                    qualified.substringAfterLast('.') in shortNames
            }
            return packageName in wildcard && shortName in shortNames
        }
    }

    private companion object {
        val PREFERENCE_STORAGE_NAMES = setOf("DataStoreNames", "ThemeModePreferenceValues")
        const val PREVIEW_PACKAGE = "androidx.compose.ui.tooling.preview"
        val ENTRY_POINT_SUFFIXES = listOf("Screen", "Dialog", "Sheet")
        val PLACED_TYPE_SUFFIXES = listOf(
            "Dto", "UseCase", "UiState", "ViewModel", "DataSource", "Repository", "Launcher", "Service",
        )
        val COMPOSITION_LOCAL_FACTORIES = setOf(
            "compositionLocalOf",
            "staticCompositionLocalOf",
            "compositionLocalWithComputedDefaultOf",
        )
        val PREVIEW_NAMES = setOf(
            "Preview", "PreviewLightDark", "PreviewScreenSizes", "PreviewFontScale", "PreviewDynamicColors",
        )
    }
}
