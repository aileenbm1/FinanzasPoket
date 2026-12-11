package com.leilani.bolsillo.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import com.leilani.bolsillo.feature.categories.data.CategoryDao
import com.leilani.bolsillo.feature.categories.data.CategoryEntity
import com.leilani.bolsillo.feature.movements.data.MovementDao
import com.leilani.bolsillo.feature.movements.data.MovementEntity

@Database(
    entities = [CategoryEntity::class, MovementEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class BolsilloDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun movementDao(): MovementDao

    companion object {
        const val NAME = "bolsillo.db"

        /** Migraciones explícitas. Nunca se usa fallbackToDestructiveMigration. */
        val MIGRATIONS: Array<Migration> = arrayOf()
    }
}
