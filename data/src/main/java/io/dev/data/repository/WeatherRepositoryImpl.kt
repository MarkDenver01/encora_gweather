package io.dev.data.repository

import io.dev.domain.datasource.WeatherLocalDataSource
import io.dev.domain.datasource.WeatherRemoteDataSource
import io.dev.domain.model.Weather
import io.dev.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    private val remote: WeatherRemoteDataSource,
    private val local: WeatherLocalDataSource
) : WeatherRepository {

    override suspend fun fetchCurrentWeather(lat: Double, lon: Double): Weather {
        return remote.getCurrentWeather(lat, lon)
    }

    override suspend fun saveFetchedWeather(weather: Weather) {
        local.insertWeather(weather)
    }

    override fun observeWeatherHistory(): Flow<List<Weather>> {
        return local.observeHistory()
    }
}