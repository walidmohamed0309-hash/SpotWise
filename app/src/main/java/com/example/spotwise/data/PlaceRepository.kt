package com.example.spotwise.data

class PlaceRepository(
    private val placeDao: PlaceDao
) {

    // Create 20 empty place slots the first time.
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
}