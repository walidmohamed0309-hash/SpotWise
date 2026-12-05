package com.example.spotwise.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "places")
data class PlaceEntity(

    @PrimaryKey
    val id: Int,

    val name: String? = null,
    val category: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val imagePath: String? = null,
    val description: String? = null,

    val isFavorite: Boolean = false
)