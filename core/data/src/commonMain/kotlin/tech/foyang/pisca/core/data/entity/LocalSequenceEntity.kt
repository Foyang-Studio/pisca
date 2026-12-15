package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Compteur persistant de l'appareil : il donne `seq`, l'ordre de l'historique, qui ne recule jamais,
 * même après un recul d'horloge (ADR-006 §2). Propre à l'appareil, donc sans `farmId`.
 */
@Entity(tableName = "local_sequence")
public data class LocalSequenceEntity(
    @PrimaryKey val name: String,
    val value: Long,
)
