package tech.foyang.pisca.core.designsystem.shape

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import tech.foyang.pisca.core.designsystem.tokens.PiscaShapeToken

/** La forme d'un token : un rayon, ou la pilule pour [PiscaShapeToken.Full]. */
public fun PiscaShapeToken.toShape(): CornerBasedShape = radius?.let(::RoundedCornerShape) ?: CircleShape

/** Les cinq formes que lisent les composants Material. */
internal fun piscaShapes(): Shapes =
    Shapes(
        extraSmall = PiscaShapeToken.ExtraSmall.toShape(),
        small = PiscaShapeToken.Small.toShape(),
        medium = PiscaShapeToken.Medium.toShape(),
        large = PiscaShapeToken.Large.toShape(),
        extraLarge = PiscaShapeToken.ExtraLarge.toShape(),
    )
