package tech.foyang.pisca.core.domain

import kotlin.time.Instant

/** L'horloge est injectée, jamais lue en direct (R7). */
public fun interface FarmClock {
    public fun now(): Instant
}
