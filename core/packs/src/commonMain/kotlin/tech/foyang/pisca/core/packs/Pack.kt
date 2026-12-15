package tech.foyang.pisca.core.packs

import kotlinx.serialization.json.JsonObject

/**
 * Un pack validé. Son contenu reste un arbre JSON : les lecteurs typés naissent avec les moteurs qui
 * les lisent (M2). `version` est recopiée dans chaque calcul figé (`packVersion`, ADR-006 §2).
 */
public class Pack(
    public val type: PackType,
    public val id: String,
    public val version: String,
    public val schemaVersion: Int,
    public val content: JsonObject,
)
