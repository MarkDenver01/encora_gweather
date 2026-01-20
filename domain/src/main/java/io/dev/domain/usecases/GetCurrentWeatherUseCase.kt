package io.dev.domain.usecases

import io.dev.domain.model.Weather
import io.dev.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(lat: Double, lon: Double): Weather {
        return weatherRepository.fetchCurrentWeather(lat, lon)
    }
}

class SaveWeatherHistoryUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(weather: Weather) {
        weatherRepository.saveFetchedWeather(weather)
    }
}

class ObserveWeatherHistoryUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    operator fun invoke(): Flow<List<Weather>> =
        weatherRepository.observeWeatherHistory()
}