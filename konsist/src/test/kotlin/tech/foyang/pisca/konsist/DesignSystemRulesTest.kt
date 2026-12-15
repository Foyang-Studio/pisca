package tech.foyang.pisca.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Gardes R2, R4 et R9 (tests.md §2.4). Elles lisent le texte des sources, commentaires retirés :
 * Konsist est bloquant sur tous les jeux de sources (Android, desktop, web), là où detekt reste
 * non bloquant (ADR-001 §3.3) et où Android Lint ne voit que la variante Android.
 */
class DesignSystemRulesTest {
    private val production = Konsist.scopeFromProduction()

    @Test
    fun `R2 - aucun texte visible écrit en dur dans un Text, hors previews`() {
        val violations =
            production.files.flatMap { file ->
                LITERAL_TEXT.findAll(codeOutsidePreviews(file)).map { "${file.relativePath} : ${it.value.trim()}" }.toList()
            }
        assertNone("R2 : une chaîne visible passe par les ressources (stringResource)", violations)
    }

    @Test
    fun `R4 - aucune couleur littérale hors des tokens générés`() {
        val violations =
            production.files
                .filterNot { it.unixPath.contains(GENERATED_TOKENS) || it.unixPath.contains(COLOR_GENERATOR) }
                .flatMap { file -> COLOR_LITERAL.findAll(code(file)).map { "${file.relativePath} : ${it.value}" }.toList() }
        assertNone("R4 : une couleur vient des tokens (MaterialTheme.colorScheme, PiscaTheme.domain)", violations)
    }

    @Test
    fun `R4 - aucune spécification d'animation hors du design system`() {
        val violations =
            production.files
                .filterNot { it.unixPath.contains(DESIGN_SYSTEM) }
                .flatMap { file -> ANIMATION_SPEC.findAll(code(file)).map { "${file.relativePath} : ${it.value}" }.toList() }
        assertNone("R4 : un ressort ou une durée vient de PiscaTheme.motion, jamais d'un spring, tween, snap ou keyframes écrit", violations)
    }

    @Test
    fun `R4 - aucune dimension littérale hors du design system`() {
        val violations =
            production.files
                .filterNot { it.unixPath.contains(DESIGN_SYSTEM) }
                .flatMap { file -> DIMENSION_LITERAL.findAll(code(file)).map { "${file.relativePath} : ${it.value}" }.toList() }
        assertNone("R4 : une dimension vient des tokens (PiscaSpacing, PiscaLayout, PiscaComponentTokens)", violations)
    }

    @Test
    fun `R4 - aucune durée d'animation littérale`() {
        val violations =
            production.files
                .filterNot { it.unixPath.contains(GENERATED_TOKENS) }
                .flatMap { file -> DURATION_LITERAL.findAll(code(file)).map { "${file.relativePath} : ${it.value}" }.toList() }
        assertNone("R4 : le mouvement passe par PiscaTheme.motion (ressorts), jamais par une durée écrite", violations)
    }

    @Test
    fun `R9 - chaque preview a son test d'image`() {
        val imageTests = Konsist.scopeFromTest().files.filter { it.text.contains("captureRoboImage") }.map { code(it) }
        assertTrue(imageTests.isNotEmpty(), "aucun test d'image trouvé : la garde ne verrait rien")
        val previews = production.functions().filter { it.isPreview() }
        assertTrue(previews.isNotEmpty(), "aucune preview trouvée : la garde ne verrait rien")
        val orphans =
            previews
                .filter { preview -> imageTests.none { Regex("""\b${preview.name}\s*\(""").containsMatchIn(it) } }
                .map { "${it.containingFile.relativePath} : ${it.name}" }
        assertNone("R9 : une preview sans test d'image (Roborazzi) ne garantit rien", orphans)
    }

    /**
     * Les annotations qui font d'une fonction une preview : `@Preview` et celles de la bibliothèque
     * (`@PreviewLightDark`, `@PreviewFontScale`…), plus les annotations composées du projet, c'est-à-dire
     * toute classe d'annotation qui porte elle-même une annotation de preview, de proche en proche.
     */
    private val previewAnnotations: Set<String> by lazy {
        val annotationClasses = production.classes(includeNested = true).filter { it.hasAnnotationModifier }
        val names = mutableSetOf<String>()
        do {
            val found =
                annotationClasses
                    .filter { c -> c.name !in names && c.annotations.any { it.name.isPreviewName(names) } }
                    .map { it.name }
            names += found
        } while (found.isNotEmpty())
        names
    }

    private fun String.isPreviewName(composed: Set<String>): Boolean = startsWith(PREVIEW) || this in composed

    private fun KoFunctionDeclaration.isPreview(): Boolean = annotations.any { it.name.isPreviewName(previewAnnotations) }

    /** Le code d'un fichier sans ses commentaires, pour qu'un exemple en KDoc ne compte pas. */
    private fun code(file: KoFileDeclaration): String = file.text.replace(BLOCK_COMMENT, "").replace(LINE_COMMENT, "")

    /** Les previews peuvent montrer du texte d'exemple : leur corps est retiré avant la recherche. */
    private fun codeOutsidePreviews(file: KoFileDeclaration): String =
        file
            .functions(includeNested = true, includeLocal = false)
            .filter { it.isPreview() }
            .fold(code(file)) { text, preview -> text.replace(preview.text.replace(BLOCK_COMMENT, "").replace(LINE_COMMENT, ""), "") }

    private fun assertNone(
        rule: String,
        violations: List<String>,
    ) {
        if (violations.isNotEmpty()) fail("$rule\n" + violations.joinToString("\n"))
    }

    private val KoFileDeclaration.unixPath: String get() = path.replace(BACKSLASH, "/")

    private val KoFileDeclaration.relativePath: String get() = projectPath.replace(BACKSLASH, "/")

    private companion object {
        const val PREVIEW = "Preview"
        const val DESIGN_SYSTEM = "/core/designsystem/src/"
        /** Le générateur OKLCH : il calcule les couleurs (tons 0 et 100 = noir et blanc), il n'en choisit aucune. */
        const val COLOR_GENERATOR = "/core/designsystem/src/commonMain/kotlin/tech/foyang/pisca/core/designsystem/color/"
        const val GENERATED_TOKENS = "/core/designsystem/src/commonMain/kotlin/tech/foyang/pisca/core/designsystem/tokens/"
        const val BACKSLASH = "\\"
        val BLOCK_COMMENT = Regex("""/\*[\s\S]*?\*/""")
        val LINE_COMMENT = Regex("""//[^\n]*""")

        /**
         * Text("…"), et tout argument nommé qui porte du texte lu ou entendu : text = "…" à n'importe quelle
         * place, title, label, contentDescription, placeholder, message, hint, et leurs dérivés.
         */
        val LITERAL_TEXT =
            Regex("""\bText\(\s*"|\b\w*([Tt]ext|[Tt]itle|[Ll]abel|[Dd]escription|[Pp]laceholder|[Mm]essage|[Hh]int)\s*=\s*"""")

        /** Color(0xFF…), Color(255, 0, 0), Color(red = 1f, …), et les couleurs nommées (Color.Red…). */
        val COLOR_LITERAL =
            Regex(
                """\bColor\(\s*(0x[0-9A-Fa-f]+|\d|(red|alpha)\s*=\s*\d)|\bColor\.(Red|Green|Blue|Black|White|Gray|DarkGray|LightGray|Yellow|Cyan|Magenta)\b""",
            )

        /** 16.dp, 4.5.dp, 14.sp, (8 * 2).dp, Dp(16f), Dp(value = 16f), TextUnit(16f, …). */
        val DIMENSION_LITERAL =
            Regex(
                """\b\d+(\.\d+)?f?\.(dp|sp)\b|\([^()]*\d[^()]*\)\.(dp|sp)\b|\b(Dp|TextUnit)\(\s*(value\s*=\s*)?\d""",
            )

        /** tween(300), tween<Float>(300), tween(durationMillis = 300), keyframes { durationMillis = 300 }, delayMillis = 300. */
        val DURATION_LITERAL =
            Regex("""\b(tween|snap)(<[^>]*>)?\(\s*(durationMillis\s*=\s*|delayMillis\s*=\s*)?\d|\b(durationMillis|delayMillis)\s*=\s*\d""")

        /** spring(…), tween(…), snap(…), keyframes { … }, y compris avec une constante locale. */
        val ANIMATION_SPEC = Regex("""\b(spring|tween|snap|keyframes|repeatable|infiniteRepeatable)(<[^>]*>)?\s*[({]""")
    }
}
