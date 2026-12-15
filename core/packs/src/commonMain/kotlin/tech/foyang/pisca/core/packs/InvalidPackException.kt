package tech.foyang.pisca.core.packs

/**
 * Un pack invalide au chargement : c'est un bug, puisqu'il a passé la CI. L'app l'écrit au journal de
 * plantage et refuse ce pack ; elle ne calcule jamais avec une valeur inventée (ADR-007 §1).
 */
public class InvalidPackException(
    public val path: String,
    public val errors: List<String>,
) : IllegalStateException("Pack invalide $path :\n- " + errors.joinToString("\n- "))
