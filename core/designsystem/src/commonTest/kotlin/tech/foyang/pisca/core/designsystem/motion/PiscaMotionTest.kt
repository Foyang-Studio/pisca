package tech.foyang.pisca.core.designsystem.motion

import androidx.compose.animation.core.SpringSpec
import androidx.compose.ui.unit.dp
import tech.foyang.pisca.core.designsystem.tokens.MotionTokens
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** La version réduite du mouvement (mouvement.md §2). */
class PiscaMotionTest {
    private val full = PiscaMotion(reduced = false)
    private val reduced = PiscaMotion(reduced = true)

    @Test
    fun `les ressorts spatiaux sont expressifs, puis standard sans rebond en mouvement réduit`() {
        assertSpring(MotionTokens.Expressive.fastSpatial, full.fastSpatial<Float>())
        assertSpring(MotionTokens.Expressive.defaultSpatial, full.defaultSpatial<Float>())
        assertSpring(MotionTokens.Expressive.slowSpatial, full.slowSpatial<Float>())
        assertSpring(MotionTokens.Standard.fastSpatial, reduced.fastSpatial<Float>())
        assertSpring(MotionTokens.Standard.defaultSpatial, reduced.defaultSpatial<Float>())
        assertSpring(MotionTokens.Standard.slowSpatial, reduced.slowSpatial<Float>())
        listOf(reduced.fastSpatial<Float>(), reduced.defaultSpatial<Float>(), reduced.slowSpatial<Float>()).forEach {
            assertTrue((it as SpringSpec<*>).dampingRatio >= NO_BOUNCE_MIN, "un ressort réduit ne rebondit pas")
        }
    }

    @Test
    fun `les fondus restent identiques en mouvement réduit`() {
        assertSpring(MotionTokens.Expressive.fastEffects, reduced.fastEffects<Float>())
        assertSpring(MotionTokens.Expressive.defaultEffects, reduced.defaultEffects<Float>())
        assertSpring(MotionTokens.Expressive.slowEffects, reduced.slowEffects<Float>())
    }

    @Test
    fun `l'ambiance est coupée et l'élément apparaît en place`() {
        assertTrue(full.decorative)
        assertFalse(reduced.decorative)
        assertEquals(MotionTokens.Choreography.rise, full.rise)
        assertEquals(0.dp, reduced.rise)
    }

    @Test
    fun `les retours haptiques restent en mouvement réduit`() {
        assertEquals(full.hapticConfirm, reduced.hapticConfirm)
        assertEquals(HapticKind.CONFIRM.type, reduced.hapticConfirm)
        assertEquals(HapticKind.REJECT.type, reduced.hapticReject)
    }

    @Test
    fun `le schéma Material suit les mêmes ressorts`() {
        assertSpring(MotionTokens.Standard.defaultSpatial, reduced.motionScheme.defaultSpatialSpec<Float>())
        assertSpring(MotionTokens.Expressive.fastEffects, full.motionScheme.fastEffectsSpec<Float>())
    }

    private fun assertSpring(
        token: SpringToken,
        spec: Any,
    ) {
        val spring = spec as SpringSpec<*>
        assertEquals(token.dampingRatio, spring.dampingRatio)
        assertEquals(token.stiffness, spring.stiffness)
    }

    private companion object {
        /** Sous l'amortissement critique, un ressort dépasse sa cible ; 0,9 reste visiblement sans rebond. */
        const val NO_BOUNCE_MIN = 0.9f
    }
}
