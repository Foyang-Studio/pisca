package tech.foyang.pisca.core.testing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class FixedClockTest {
    @Test
    fun `l'horloge ne bouge que quand on la fait avancer`() {
        val clock = FixedClock()
        assertEquals(clock.now(), clock.now())
        clock.advance(2.hours)
        assertEquals(Instant.parse("2027-01-11T07:00:00Z"), clock.now())
    }

    @Test
    fun `l'horloge peut reculer, comme celle d'un téléphone remis à l'heure`() {
        val clock = FixedClock()
        clock.set(Instant.parse("2026-12-31T23:00:00Z"))
        assertEquals(Instant.parse("2026-12-31T23:00:00Z"), clock.now())
    }
}
