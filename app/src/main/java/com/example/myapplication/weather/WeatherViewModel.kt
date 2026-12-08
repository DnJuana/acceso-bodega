package com.example.myapplication.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val isLoading: Boolean = true,
    val temperature: String = "--",
    val description: String = "",
    val windSpeed: String = "",
    val errorMessage: String? = null
)

class WeatherViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState

    init {
        fetchWeather()
    }

    fun fetchWeather() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val response = WeatherRetrofitClient.api.getCurrentWeather()
                val current = response.currentWeather
                _uiState.value = WeatherUiState(
                    isLoading = false,
                    temperature = "${current.temperature}°C",
                    description = mapWeatherCodeToDescription(current.weathercode),
                    windSpeed = "${current.windspeed} km/h"
                )
            } catch (e: Exception) {
                _uiState.value = WeatherUiState(
                    isLoading = false,
                    errorMessage = "No se pudo cargar el clima. Revisa tu conexión."
                )
            }
        }
    }
}