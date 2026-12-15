package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.shape.toShape
import tech.foyang.pisca.core.designsystem.tokens.PiscaComponentTokens
import tech.foyang.pisca.core.designsystem.tokens.PiscaShapeToken
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Galerie du design system : les rôles du schéma, l'escalier des surfaces, les couleurs du
 * métier et l'échelle des chiffres, dans le thème courant. Outil de développement : elle ne
 * sert qu'aux previews et aux tests d'image (les libellés sont les noms des tokens, pas du texte
 * pour l'utilisatrice).
 */
@Composable
internal fun DesignSystemGallery(
    title: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val domain = PiscaTheme.domain
    Column(
        modifier.background(scheme.surface).padding(PiscaSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space3),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = scheme.onSurface)
        rolePairs(scheme).chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
                row.forEach { (name, colors) -> Swatch(name, colors.first, colors.second, Modifier.weight(1f)) }
            }
        }
        Row(Modifier.fillMaxWidth().height(PiscaSpacing.space8)) {
            surfaces(scheme).forEach { color -> Box(Modifier.weight(1f).height(PiscaSpacing.space8).background(color)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PiscaSpacing.space2)) {
            listOf(MONEY to domain.money, SUCCESS to domain.success, ATTENTION to domain.attention).forEach { (name, role) ->
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space1)) {
                    Swatch(name, role.color, role.onColor, Modifier.fillMaxWidth())
                    Swatch(name, role.container, role.onContainer, Modifier.fillMaxWidth())
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(PiscaComponentTokens.CostGauge.height)) {
            listOf(domain.water.deep, domain.water.color, domain.water.band).forEach { color ->
                Box(Modifier.weight(1f).height(PiscaComponentTokens.CostGauge.height).background(color))
            }
        }
        numericSamples().forEach { (style, sample) -> Text(sample, style = style, color = scheme.onSurface) }
    }
}

@Composable
private fun Swatch(
    name: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .background(background, PiscaShapeToken.Medium.toShape())
            .padding(horizontal = PiscaSpacing.space2, vertical = PiscaSpacing.space1),
    ) {
        Text(name, style = MaterialTheme.typography.labelMedium, color = foreground)
    }
}

private fun rolePairs(s: ColorScheme): List<Pair<String, Pair<Color, Color>>> =
    listOf(
        "primary" to (s.primary to s.onPrimary),
        "primaryContainer" to (s.primaryContainer to s.onPrimaryContainer),
        "secondary" to (s.secondary to s.onSecondary),
        "secondaryContainer" to (s.secondaryContainer to s.onSecondaryContainer),
        "tertiary" to (s.tertiary to s.onTertiary),
        "tertiaryContainer" to (s.tertiaryContainer to s.onTertiaryContainer),
        "error" to (s.error to s.onError),
        "errorContainer" to (s.errorContainer to s.onErrorContainer),
        "surfaceContainerHighest" to (s.surfaceContainerHighest to s.onSurfaceVariant),
        "inverseSurface" to (s.inverseSurface to s.inverseOnSurface),
    )

private fun surfaces(s: ColorScheme): List<Color> =
    listOf(
        s.surfaceContainerLowest,
        s.surfaceContainerLow,
        s.surfaceContainer,
        s.surfaceContainerHigh,
        s.surfaceContainerHighest,
        s.outlineVariant,
        s.outline,
    )

@Composable
private fun numericSamples(): List<Pair<TextStyle, String>> {
    val n = PiscaTheme.numeric
    return listOf(n.moneyLarge to AMOUNT_SAMPLE, n.moneySmall to AMOUNT_SAMPLE, n.figureRange to RANGE_SAMPLE, n.clock to CLOCK_SAMPLE)
}

private const val MONEY = "money"
private const val SUCCESS = "success"
private const val ATTENTION = "attention"

// Chiffres d'exemple : 0 à 9 et des groupes de milliers, pour voir les chiffres tabulaires s'aligner.
private const val AMOUNT_SAMPLE = "1 234 567 890"
private const val RANGE_SAMPLE = "180 – 240"
private const val CLOCK_SAMPLE = "06:30"
