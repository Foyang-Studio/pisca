package tech.foyang.pisca.core.designsystem

/** Violation volontaire : un catch vide dans le code Wasm. */
internal fun swallow(block: () -> Unit) {
    try {
        block()
    } catch (e: IllegalStateException) {
    }
}
