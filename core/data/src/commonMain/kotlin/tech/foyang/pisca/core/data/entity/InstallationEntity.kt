package tech.foyang.pisca.core.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * L'installation : une seule ligne, qui porte le `deviceId` (ADR-006 §2). Propre à l'appareil,
 * donc sans `farmId`. Il est régénéré à une restauration sur un autre appareil (ADR-015 §4, en M2).
 */
@Entity(tableName = "installation")
public data class InstallationEntity(
    @PrimaryKey val id: Int,
    val deviceId: String,
)
