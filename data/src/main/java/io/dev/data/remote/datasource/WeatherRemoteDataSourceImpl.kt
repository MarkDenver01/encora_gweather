package io.dev.data.remote.datasource

import io.dev.data.mapper.toDomain
import io.dev.data.remote.ApiService
import io.dev.domain.datasource.WeatherRemoteDataSource
import io.dev.domain.model.Weather
import javax.inject.Inject

class WeatherRemoteDataSourceImpl @Inject constructor(
    private val api: ApiService,
    private val apiKeyProvider: ApiKeyProvider
) : WeatherRemoteDataSource {

    override suspend fun getCurrentWeather(
        lat: Double,
        lon: Double
    ): Weather {
        val dto = api.getCurrentWeather(
            lat = lat,
            lon = lon,
            apiKey = apiKeyProvider.get()
        )
        return dto.toDomain()
    }

}