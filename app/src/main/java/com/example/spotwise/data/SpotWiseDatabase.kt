package com.example.spotwise.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SpotWiseDatabase : RoomDatabase() {

    abstract fun placeDao(): PlaceDao

    companion object {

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
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}