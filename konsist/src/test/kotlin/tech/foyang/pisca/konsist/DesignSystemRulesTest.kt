package tech.foyang.pisca.konsist

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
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
                .filterNot { it.unixPath.contains(GENERATED_TOKENS) }
                .flatMap { file -> COLOR_LITERAL.findAll(code(file)).map { "${file.relativePath} : ${it.value}" }.toList() }
        assertNone("R4 : une couleur vient des tokens (MaterialTheme.colorScheme, PiscaTheme.domain)", violations)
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
        val previews = production.functions().filter { function -> function.annotations.any { it.name == PREVIEW } }
        assertTrue(previews.isNotEmpty(), "aucune preview trouvée : la garde ne verrait rien")
        val orphans =
            previews
                .filter { preview -> imageTests.none { Regex("""\b${preview.name}\s*\(""").containsMatchIn(it) } }
                .map { "${it.containingFile.relativePath} : ${it.name}" }
        assertNone("R9 : une preview sans test d'image (Roborazzi) ne garantit rien", orphans)
    }

    /** Le code d'un fichier sans ses commentaires, pour qu'un exemple en KDoc ne compte pas. */
    private fun code(file: KoFileDeclaration): String = file.text.replace(BLOCK_COMMENT, "").replace(LINE_COMMENT, "")

    /** Les previews peuvent montrer du texte d'exemple : leur corps est retiré avant la recherche. */
    private fun codeOutsidePreviews(file: KoFileDeclaration): String =
        file
            .functions(includeNested = true, includeLocal = false)
            .filter { function -> function.annotations.any { it.name == PREVIEW } }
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
        const val GENERATED_TOKENS = "/core/designsystem/src/commonMain/kotlin/tech/foyang/pisca/core/designsystem/tokens/"
        const val BACKSLASH = "\\"
        val BLOCK_COMMENT = Regex("""/\*[\s\S]*?\*/""")
        val LINE_COMMENT = Regex("""//[^\n]*""")

        /** Text("…") et Text(text = "…"), y compris un gabarit qui commence par du texte. */
        val LITERAL_TEXT = Regex("""\bText\(\s*(text\s*=\s*)?"""")

        /** Color(0xFF…), Color(0x…L). */
        val COLOR_LITERAL = Regex("""\bColor\(\s*0x[0-9A-Fa-f]+""")

        /** 16.dp, 4.5.dp, 14.sp, et Dp(16f). */
        val DIMENSION_LITERAL = Regex("""\b\d+(\.\d+)?f?\.(dp|sp)\b|\bDp\(\s*\d""")

        /** tween(300), tween<Float>(300), tween(durationMillis = 300), keyframes { durationMillis = 300 }, delayMillis = 300. */
        val DURATION_LITERAL = Regex("""\btween(<[^>]*>)?\(\s*(durationMillis\s*=\s*)?\d|\b(durationMillis|delayMillis)\s*=\s*\d""")
    }
}
