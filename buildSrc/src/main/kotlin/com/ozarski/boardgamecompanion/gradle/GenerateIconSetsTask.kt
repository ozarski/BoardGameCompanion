package com.ozarski.boardgamecompanion.gradle

import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.File

/**
 * Generates the two drawable-backed icon catalogs:
 *
 * - `CuratedIcons`: the hand-picked subset, with labels/tags/categories from
 *   `tools/game-icons/catalog.json`.
 * - `AllIcons`: every imported `ic_game_*` vector drawable. Labels and authors
 *   come from `tools/game-icons/all-icons.tsv`, falling back to the drawable
 *   name when an entry is missing.
 */
@CacheableTask
abstract class GenerateIconSetsTask : DefaultTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val catalogFile: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val allManifestFile: RegularFileProperty

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val drawableFiles: ConfigurableFileCollection

    /** Package of the generated files, e.g. `com.example.ui.icons`. */
    @get:Input
    abstract val generatedPackage: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val drawableNames = drawableFiles.files
            .map { it.name }
            .filter { it.startsWith("ic_game_") && it.endsWith(".xml") }
            .map { it.removePrefix("ic_game_").removeSuffix(".xml") }
            .toSet()

        check(drawableNames.isNotEmpty()) {
            "No imported game icons found. Expected ic_game_*.xml files."
        }

        val manifest = parseManifest(allManifestFile.get().asFile)
        val curated = parseCurated(catalogFile.get().asFile, drawableNames)
        val all = buildAllIcons(drawableNames, manifest, curated)

        check(curated.map { it.key }.toSet().size == curated.size) {
            "Curated catalog contains duplicate keys after mapping to drawables."
        }

        val outputPackage = generatedPackage.get()
        val packagePath = outputPackage.replace('.', '/')
        val targetDir = outputDir.get().asFile.resolve(packagePath)
        targetDir.mkdirs()

        targetDir.resolve("CuratedIcons.kt").writeText(renderCurated(curated, outputPackage))
        targetDir.resolve("AllIcons.kt").writeText(renderAll(all, outputPackage))

        logger.lifecycle(
            "Generated ${curated.size} curated icons and ${all.size} total icons at $targetDir"
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseCurated(file: File, drawableNames: Set<String>): List<ResolvedIcon> {
        val catalog = JsonSlurper().parse(file) as Map<String, Any>
        val icons = catalog["icons"] as List<Map<String, Any>>

        return icons.map { icon ->
            val name = icon["name"] as String
            val author = icon["author"] as String
            val base = normalize(name)
            val authorSuffix = "${base}_${normalize(author)}"

            val drawable = when {
                base in drawableNames -> base
                authorSuffix in drawableNames -> authorSuffix
                else -> {
                    val candidates = drawableNames.filter { it.startsWith("${base}_") }
                    if (candidates.size == 1) {
                        candidates.single()
                    } else {
                        error(
                            "No drawable for curated icon '$name' by '$author'. " +
                                    "Tried '$base' and '$authorSuffix'. Candidates: $candidates"
                        )
                    }
                }
            }

            ResolvedIcon(
                key = "game-icons/$drawable",
                label = icon["label"] as String,
                drawable = drawable,
                tags = icon["tags"] as List<String>,
                category = icon["category"] as String,
                author = author,
            )
        }
    }

    private fun buildAllIcons(
        drawableNames: Set<String>,
        manifest: Map<String, ManifestEntry>,
        curated: List<ResolvedIcon>,
    ): List<ResolvedIcon> {
        val curatedByDrawable = curated.associateBy { it.drawable }

        return drawableNames.map { drawable ->
            val curatedIcon = curatedByDrawable[drawable]
            val meta = manifest[drawable]
            ResolvedIcon(
                key = "game-icons/$drawable",
                label = curatedIcon?.label ?: humanize(meta?.name ?: drawable),
                drawable = drawable,
                tags = curatedIcon?.tags ?: emptyList(),
                category = curatedIcon?.category,
                author = curatedIcon?.author ?: meta?.author?.let(::humanize),
            )
        }.sortedWith(
            compareBy<ResolvedIcon> { it.label.lowercase() }.thenBy { it.key }
        )
    }

    private fun parseManifest(file: File): Map<String, ManifestEntry> =
        file.readLines()
            .drop(1)
            .mapNotNull { line ->
                val parts = line.split('\t')
                if (parts.size < 2) return@mapNotNull null

                val flatName = parts[0]
                    .removeSuffix(".svg")
                    .removePrefix("ic_game_")
                val originalPath = parts[1]
                val author = originalPath.substringBefore('/')
                val name = originalPath
                    .substringAfter('/')
                    .removeSuffix(".svg")

                flatName to ManifestEntry(name = name, author = author)
            }
            .toMap()

    private fun renderCurated(icons: List<ResolvedIcon>, outputPackage: String): String =
        buildString {
            appendLine("package $outputPackage")
            appendLine()
            appendLine("import com.ozarski.boardgamecompanion.R")
            appendLine()
            appendLine("/**")
            appendLine(" * Hand-picked game icons with labels, tags and categories.")
            appendLine(" *")
            appendLine(" * Generated by the generateIconSets Gradle task. Do not edit.")
            appendLine(" * Icons from game-icons.net, licensed under CC BY 3.0.")
            appendLine(" */")
            appendLine("object CuratedIcons : IconSet(\"game-icons/meeple\") {")
            appendLine()

            val chunks = icons.chunked(CHUNK_SIZE)
            appendLine("    override val icons: List<GameIcon> by lazy {")
            appendLine("        buildList(${icons.size}) {")
            chunks.indices.forEach { index ->
                appendLine("            addAll(chunk$index())")
            }
            appendLine("        }")
            appendLine("    }")
            appendLine()

            chunks.forEachIndexed { index, chunk ->
                appendLine("    private fun chunk$index(): List<GameIcon> = listOf(")
                chunk.forEach { icon ->
                    appendLine(
                        "        GameIcon(" +
                                "\"${icon.key.escape()}\", " +
                                "\"${icon.label.escape()}\", " +
                                "R.drawable.ic_game_${icon.drawable}, " +
                                "listOf(${icon.tags.joinToString(", ") { "\"${it.escape()}\"" }}), " +
                                "\"${icon.category.orEmpty().escape()}\", " +
                                "\"${icon.author.orEmpty().escape()}\"" +
                                "),"
                    )
                }
                appendLine("    )")
                appendLine()
            }

            appendLine("}")
        }

    private fun renderAll(icons: List<ResolvedIcon>, outputPackage: String): String =
        buildString {
            appendLine("package $outputPackage")
            appendLine()
            appendLine("import com.ozarski.boardgamecompanion.R")
            appendLine()
            appendLine("/**")
            appendLine(" * Every imported game icon.")
            appendLine(" *")
            appendLine(" * Generated by the generateIconSets Gradle task. Do not edit.")
            appendLine(" * Icons from game-icons.net, licensed under CC BY 3.0.")
            appendLine(" */")
            appendLine("object AllIcons : IconSet(\"game-icons/meeple\") {")
            appendLine()

            val chunks = icons.chunked(CHUNK_SIZE)
            appendLine("    override val icons: List<GameIcon> by lazy {")
            appendLine("        buildList(${icons.size}) {")
            chunks.indices.forEach { index ->
                appendLine("            addAll(chunk$index())")
            }
            appendLine("        }")
            appendLine("    }")
            appendLine()

            chunks.forEachIndexed { index, chunk ->
                appendLine("    private fun chunk$index(): List<GameIcon> = listOf(")
                chunk.forEach { icon ->
                    val author = icon.author
                        ?.let { ", author = \"${it.escape()}\"" }
                        .orEmpty()
                    appendLine(
                        "        GameIcon(" +
                                "\"${icon.key.escape()}\", " +
                                "\"${icon.label.escape()}\", " +
                                "R.drawable.ic_game_${icon.drawable}" +
                                author +
                                "),"
                    )
                }
                appendLine("    )")
                appendLine()
            }

            appendLine("}")
        }

    private data class ManifestEntry(
        val name: String,
        val author: String,
    )

    private data class ResolvedIcon(
        val key: String,
        val label: String,
        val drawable: String,
        val tags: List<String>,
        val category: String?,
        val author: String?,
    )

    private fun normalize(raw: String): String =
        raw.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')

    private fun humanize(raw: String): String =
        raw.split(Regex("[-_]+"))
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                when (word.lowercase()) {
                    "3d" -> "3D"
                    "2d" -> "2D"
                    else -> word.replaceFirstChar { it.uppercaseChar() }
                }
            }

    private fun String.escape(): String =
        replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\$", "\\\$")

    private companion object {
        const val CHUNK_SIZE = 50
    }
}
