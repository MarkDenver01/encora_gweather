package io.dev.domain.model

data class Weather(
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