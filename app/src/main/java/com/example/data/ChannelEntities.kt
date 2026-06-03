package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val id: Int,
    val nameAr: String,
    val nameEn: String,
    val iconName: String
)

@Entity(tableName = "satellites")
data class Satellite(
    @PrimaryKey val id: Int,
    val name: String,
    val orbit: String
)

@Entity(tableName = "channels")
data class Channel(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameAr: String,
    val nameEn: String,
    val logoUrl: String,
    val categoryId: Int,
    val countryAr: String,
    val countryEn: String,
    val streamUrl: String,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false
)

@Entity(tableName = "frequencies")
data class Frequency(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val channelId: Int = 0,
    val satelliteId: Int,
    val frequencyValue: String,
    val polarization: String, // "H" or "V"
    val symbolRate: String, // e.g. "27500"
    val fec: String, // e.g. "5/6", "3/4"
    val quality: String, // "HD" or "SD"
    val encryption: String, // "مفتوحة" or "مشفرة"
    val isFavorite: Boolean = false
)

data class FrequencyWithSatellite(
    val id: Int,
    val channelId: Int,
    val satelliteId: Int,
    val satelliteValue: String, // Joined string e.g. "Nilesat 7.0° W"
    val channelNameAr: String, // Channel's Arabic name
    val channelLogoUrl: String, // Channel's Logo URL
    val frequencyValue: String,
    val polarization: String,
    val symbolRate: String,
    val fec: String,
    val quality: String,
    val encryption: String,
    val isFavorite: Boolean
)
