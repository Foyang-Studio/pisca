package tech.foyang.pisca.core.model

/** Clés de navigation : une feature n'en ouvre une autre que par elles (règle R3, modules.md §3). */
public sealed interface Route {
    public data object Today : Route
}
