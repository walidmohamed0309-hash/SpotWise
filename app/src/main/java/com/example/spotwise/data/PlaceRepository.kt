package com.example.spotwise.data

import android.content.Context
import androidx.room.Room

class PlaceRepository(
    private val placeDao: PlaceDao
) {

    suspend fun initializeSlots() {
        val existingPlaces = placeDao.getAllPlaces()

        if (existingPlaces.isEmpty()) {
            val emptySlots = (1..20).map { id ->
                PlaceEntity(id = id)
            }

            placeDao.insertPlaces(emptySlots)
        }
    }

    suspend fun getAllPlaces(): List<PlaceEntity> {
        return placeDao.getAllPlaces()
    }

    suspend fun updatePlace(place: PlaceEntity) {
        placeDao.updatePlace(place)
    }

    // Import places from the bundled seed database.
    suspend fun importSeedPlaces(context: Context) {
        android.util.Log.d("Spotwise", "importSeedPlaces called")

        try {
            val seedDatabase = Room.databaseBuilder(
                context.applicationContext,
                SpotWiseDatabase::class.java,
                "spotwise_seed_import"
            )
                .createFromAsset("spotwise_seed.db")
                .build()

            try {
                val seedPlaces = seedDatabase.placeDao().getAllPlaces()

                android.util.Log.d(
                    "Spotwise",
                    "seed count = ${seedPlaces.size}"
                )

                seedPlaces.forEach { place ->
                    placeDao.fillEmptyPlace(
                        id = place.id,
                        name = place.name,
                        category = place.category,
                        address = place.address,
                        latitude = place.latitude,
                        longitude = place.longitude,
                        imagePath = place.imagePath,
                        description = place.description
                    )
                }

            } finally {
                seedDatabase.close()
            }

        } catch (e: Exception) {
            android.util.Log.e(
                "Spotwise",
                "seed import failed",
                e
            )
        }
    }
}

