import com.google.common.truth.Truth.assertThat
import io.dev.domain.model.Weather
import io.dev.domain.repository.WeatherRepository
import io.dev.domain.usecases.GetCurrentWeatherUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

private class FakeWeatherRepository : WeatherRepository {
    var lastLat: Double? = null
    var lastLon: Double? = null
    var result: Weather = Weather(
        city = "Santo Tomas",
        country = "PH",
        tempCelsius = 30.0,
        sunriseEpochSec = 0L,
        sunsetEpochSec = 0L,
        conditionMain = "Clear",
        conditionDescription = "clear sky",
        fetchedAtEpochSec = 0L,
        timezoneOffsetSec = 0
    )

    override suspend fun fetchCurrentWeather(
        lat: Double,
        lon: Double
    ): Weather {
        lastLat = lat
        lastLon = lon
        return result
    }

    override suspend fun saveFetchedWeather(weather: Weather) {
        TODO("Not yet implemented")
    }

    override fun observeWeatherHistory() =
        flowOf(emptyList<Weather>())
}

class GetCurrentWeatherUseCaseTest {
    @Test
    fun `invoke calls repository and returns weather`() = runTest {
        val repo = FakeWeatherRepository()
        val useCase = GetCurrentWeatherUseCase(repo)

        val weather = useCase(lat = 14.0875, lon = 121.1776)

        assertThat(repo.lastLat).isEqualTo(14.0875)
        assertThat(repo.lastLon).isEqualTo(121.1776)
        assertThat(weather.city).isEqualTo("Santo Tomas")
        assertThat(weather.country).isEqualTo("PH")
    }
}