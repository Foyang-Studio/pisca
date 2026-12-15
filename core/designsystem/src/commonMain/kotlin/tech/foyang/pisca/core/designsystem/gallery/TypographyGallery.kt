package tech.foyang.pisca.core.designsystem.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.designsystem.tokens.PiscaSpacing

/**
 * Galerie des accords typographiques : un style de chaque niveau de l'échelle, les lettres des
 * langues du Cameroun, et des chiffres empilés pour voir les colonnes s'aligner. Outil de
 * développement, comme [DesignSystemGallery] : les libellés sont des échantillons, pas du texte
 * pour l'utilisatrice.
 */
@Composable
internal fun TypographyGallery(
    title: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    val n = PiscaTheme.numeric
    Column(
        modifier.background(scheme.surface).padding(PiscaSpacing.space4),
        verticalArrangement = Arrangement.spacedBy(PiscaSpacing.space2),
    ) {
        listOf(
            type.headlineMedium to title,
            type.titleLarge to TITLE_SAMPLE,
            type.titleMedium to SUBTITLE_SAMPLE,
            type.bodyLarge to BODY_SAMPLE,
            type.bodyMedium to CAMEROON_SAMPLE,
            type.labelLarge to LABEL_SAMPLE,
            n.moneyHero to WIDE_DIGITS,
            n.moneyHero to NARROW_DIGITS,
            n.moneySmall to WIDE_DIGITS,
            n.moneySmall to NARROW_DIGITS,
            n.figureRange to RANGE_SAMPLE,
            n.clock to CLOCK_SAMPLE,
        ).forEach { (style, sample) -> Text(sample, style = style, color = scheme.onSurface) }
    }
}

private const val TITLE_SAMPLE = "Lot B3 · bande de février"
private const val SUBTITLE_SAMPLE = "Aliment démarrage, sac de 50 kg"
private const val BODY_SAMPLE = "Contrôle à 6 h : eau changée, mangeoires pleines, aucune mortalité."
private const val CAMEROON_SAMPLE = "Ɛ ɛ Ɔ ɔ Ŋ ŋ Ə ə · Mbɔŋ, Ŋgɔ́ndɛ"
private const val LABEL_SAMPLE = "ENREGISTRER LA PESÉE"

// Chiffres larges puis étroits : avec « tnum », les deux lignes ont la même longueur.
private const val WIDE_DIGITS = "808 080"
private const val NARROW_DIGITS = "111 111"
private const val RANGE_SAMPLE = "230 – 241"
private const val CLOCK_SAMPLE = "18:45"
