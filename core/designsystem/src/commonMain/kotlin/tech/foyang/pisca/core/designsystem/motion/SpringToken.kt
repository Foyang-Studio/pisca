package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/** Un ressort de masse 1 : amortissement et raideur, lus dans les tokens Material (mouvement.md §3). */
internal class SpringToken(
    val dampingRatio: Float,
    val stiffness: Float,
) {
    fun <T> spec(): SpringSpec<T> = spring(dampingRatio = dampingRatio, stiffness = stiffness)
}
