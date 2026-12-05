package com.example.spotwise.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PlaceEntity::class],
    version = 2,
    exportSchema = false
)
abstract class SpotWiseDatabase : RoomDatabase() {

    abstract fun placeDao(): PlaceDao

    companion object {

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE places ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile
        private var INSTANCE: SpotWiseDatabase? = null

        fun getDatabase(context: Context): SpotWiseDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpotWiseDatabase::class.java,
                    "spotwise_database"
                )
                    .createFromAsset("spotwise_seed.db")
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}