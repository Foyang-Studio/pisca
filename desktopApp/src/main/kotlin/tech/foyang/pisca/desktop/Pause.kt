package tech.foyang.pisca.desktop

private const val PAUSE_MS = 10L

/** Violation volontaire de R6 : Thread.sleep en production. */
internal fun pause() {
    Thread.sleep(PAUSE_MS)
}
