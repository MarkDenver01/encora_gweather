package io.dev.data.mapper

import io.dev.data.local.entity.WeatherHistoryEntity
import io.dev.data.remote.dto.WeatherResponseDto
import io.dev.domain.model.Weather

fun WeatherResponseDto.toDomain(): Weather {
    val mainInfo = requireNotNull(main) { "main is null" }
    val sysInfo = requireNotNull(sys) { "sys is null" }

    val tempKelvin = requireNotNull(mainInfo.temp) { "temp is null" }
    val tempC = tempKelvin - 273.15

    val w = weather?.firstOrNull()

    return Weather(
        city = name.orEmpty(),
        country = sysInfo.country.orEmpty(),
        tempCelsius = tempC,
        sunriseEpochSec = sysInfo.sunrise ?: 0L,
        sunsetEpochSec = sysInfo.sunset ?: 0L,
        timezoneOffsetSec = timezone ?: 0,
        conditionMain = w?.main.orEmpty(),
        conditionDescription = w?.description.orEmpty(),
        fetchedAtEpochSec = dt ?: (System.currentTimeMillis() / 1000)
    )
}

fun Weather.toEntity(): WeatherHistoryEntity = WeatherHistoryEntity(
    city = city,
    country = country,
    tempCelsius = tempCelsius,
    sunriseEpochSec = sunriseEpochSec,
    sunsetEpochSec = sunsetEpochSec,
    timezoneOffsetSec = timezoneOffsetSec,
    conditionMain = conditionMain,
    conditionDescription = conditionDescription,
    fetchedAtEpochSec = fetchedAtEpochSec
)

fun WeatherHistoryEntity.toDomain(): Weather = Weather(
    city = city,
    country = country,
    tempCelsius = tempCelsius,
    sunriseEpochSec = sunriseEpochSec,
    sunsetEpochSec = sunsetEpochSec,
    timezoneOffsetSec = timezoneOffsetSec,
    conditionMain = conditionMain,
    conditionDescription = conditionDescription,
    fetchedAtEpochSec = fetchedAtEpochSec
)