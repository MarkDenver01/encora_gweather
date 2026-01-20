package io.dev.gcash_weather_app.ui.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.domain.model.Weather
import io.dev.domain.usecases.GetCurrentWeatherUseCase
import io.dev.domain.usecases.LogoutUseCase
import io.dev.domain.usecases.ObserveWeatherHistoryUseCase
import io.dev.domain.usecases.SaveWeatherHistoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val getCurrentWeatherUseCase: GetCurrentWeatherUseCase,
    private val saveWeatherHistoryUseCase: SaveWeatherHistoryUseCase,
    private val observeWeatherHistoryUseCase: ObserveWeatherHistoryUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CurrentWeatherUiState())
    val uiState: StateFlow<CurrentWeatherUiState> = _uiState.asStateFlow()

    val history: StateFlow<List<Weather>> =
        observeWeatherHistoryUseCase()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    fun loadCurrentWeather(lat: Double, lon: Double) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            runCatching {
                getCurrentWeatherUseCase(lat, lon)
            }.onSuccess { weather ->
                _uiState.value = CurrentWeatherUiState(
                    isLoading = false,
                    weather = weather,
                    errorMessage = null
                )

                // save fetched weather whenever app opens
                saveWeatherHistoryUseCase(weather)
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load weather"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun logout(onLogOut: () -> Unit) {
        viewModelScope.launch {
            runCatching { logoutUseCase() }
                .onSuccess { onLogOut() }
                .onFailure {
                    onLogOut()
                }
        }
    }
}