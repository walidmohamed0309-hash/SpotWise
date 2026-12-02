package com.example.spotwise.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PlaceDao {

    @Query("SELECT * FROM places ORDER BY id ASC")
    suspend fun getAllPlaces(): List<PlaceEntity>

    @Query("SELECT * FROM places WHERE id = :placeId")
    suspend fun getPlaceById(placeId: Int): PlaceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaces(places: List<PlaceEntity>)

    @Update
    suspend fun updatePlace(place: PlaceEntity)
    @Query("""
    UPDATE places
    SET name = :name,
        category = :category,
        address = :address,
        latitude = :latitude,
        longitude = :longitude,
        imagePath = :imagePath,
        description = :description
    WHERE id = :id AND (name IS NULL OR name = '')
""")
    suspend fun fillEmptyPlace(
        id: Int,
        name: String?,
        category: String?,
        address: String?,
        latitude: Double?,
        longitude: Double?,
        imagePath: String?,
        description: String?
    )
}