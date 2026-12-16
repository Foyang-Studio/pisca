package tech.foyang.pisca.core.data

import androidx.room3.RoomDatabaseConstructor

/** Constructeur de la base pour chaque plateforme : Room en génère l'`actual` (KSP). */
@Suppress("KotlinNoActualForExpect")
public expect object PiscaDatabaseConstructor : RoomDatabaseConstructor<PiscaDatabase> {
    override fun initialize(): PiscaDatabase
}
