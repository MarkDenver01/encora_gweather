package io.dev.domain.repository

import io.dev.domain.model.Weather
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    suspend fun fetchCurrentWeather(lat: Double, lon: Double): Weather
    suspend fun saveFetchedWeather(weather: Weather)
    fun observeWeatherHistory(): Flow<List<Weather>>
}