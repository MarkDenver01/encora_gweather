package io.dev.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_history")
data class WeatherHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val city: String,
    val country: String,
    val tempCelsius: Double,
    val sunriseEpochSec: Long,
    val sunsetEpochSec: Long,
    val timezoneOffsetSec: Int,
    val conditionMain: String,
    val conditionDescription: String,
    val fetchedAtEpochSec: Long
)