package io.dev.domain.datasource

import io.dev.domain.model.Weather
import kotlinx.coroutines.flow.Flow

interface WeatherRemoteDataSource {
    suspend fun getCurrentWeather(lat: Double, lon: Double): Weather
}

interface WeatherLocalDataSource {
    suspend fun insertWeather(weather: Weather)
    fun observeHistory(): Flow<List<Weather>>
}