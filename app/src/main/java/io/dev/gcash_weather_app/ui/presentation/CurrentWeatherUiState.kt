package io.dev.gcash_weather_app.ui.presentation

import io.dev.domain.model.Weather

data class CurrentWeatherUiState(
    val isLoading: Boolean = false,
    val weather: Weather? = null,
    val errorMessage: String? = null
)