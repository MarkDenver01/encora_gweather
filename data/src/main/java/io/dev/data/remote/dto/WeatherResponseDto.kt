package io.dev.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WeatherResponseDto(
    val coord: CoordDto?,
    val weather: List<WeatherInfoDto>?,
    val base: String?,
    val main: MainInfoDto?,
    val visibility: Int?,
    val wind: WeatherInfoDto?,
    val rain: RainInfoDto?,
    val clouds: CloudsInfoDto?,
    val dt: Long?,
    val sys: SysInfoDto?,
    val timezone: Int?,
    val id: Long?,
    val name: String?,
    val cod: Int?
)

data class CoordDto(
    val lon: Double?,
    val lat: Double?
)

data class WeatherInfoDto(
    val id: Int?,
    val main: String?,
    val description: String?,
    val icon: String?
)

data class MainInfoDto(
    val temp: Double?,
    @SerializedName("feels_like")
    val feelsLike: Double?,
    @SerializedName("temp_min")
    val tempMin: Double?,
    @SerializedName("temp_max")
    val tempMax: Double?,
    val pressure: Int?,
    val humidity: Int?,
    @SerializedName("sea_level")
    val seaLevel: Int?,
    @SerializedName("grnd_level")
    val groundLevel: Int?
)

data class WindDto(
    val speed: Double?,
    val deg: Int?,
    val gust: Double?
)

data class RainInfoDto(
    @SerializedName("1h")
    val oneHour: Double?
)

data class CloudsInfoDto(
    val all: Int?
)

data class SysInfoDto(
    val type: Int?,
    val id: Int?,
    val country: String?,
    val sunrise: Long?,
    val sunset: Long?
)
