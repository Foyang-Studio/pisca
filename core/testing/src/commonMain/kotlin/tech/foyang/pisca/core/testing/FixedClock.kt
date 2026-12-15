package tech.foyang.pisca.core.testing

import tech.foyang.pisca.core.domain.FarmClock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Horloge de test (R7) : elle ne bouge que quand le test la fait avancer, ou reculer pour simuler
 * une horloge d'appareil remise en arrière.
 */
public class FixedClock(
    private var instant: Instant = Instant.parse(DEFAULT),
) : FarmClock {
    override fun now(): Instant = instant

    public fun advance(by: Duration) {
        instant += by
    }

    public fun set(to: Instant) {
        instant = to
    }

    public companion object {
        /** Un matin à Douala : 6 h, heure de la ferme (UTC+1). */
        public const val DEFAULT: String = "2027-01-11T05:00:00Z"
    }
}
