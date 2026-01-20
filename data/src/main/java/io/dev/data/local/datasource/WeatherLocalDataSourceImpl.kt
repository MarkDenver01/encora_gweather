package io.dev.data.local.datasource

import io.dev.data.local.dao.WeatherHistoryDao
import io.dev.data.mapper.toDomain
import io.dev.data.mapper.toEntity
import io.dev.domain.datasource.WeatherLocalDataSource
import io.dev.domain.model.Weather
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class WeatherLocalDataSourceImpl @Inject constructor(
    private val dao: WeatherHistoryDao
) : WeatherLocalDataSource {

    override suspend fun insertWeather(weather: Weather) {
        dao.insert(weather.toEntity())
    }

    override fun observeHistory(): Flow<List<Weather>> {
        return dao.observeAll().map { list -> list.map { it.toDomain() } }
    }
}