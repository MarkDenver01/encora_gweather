import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import io.dev.domain.model.Weather
import io.dev.domain.repository.WeatherRepository
import io.dev.domain.usecases.ObserveWeatherHistoryUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

private class FakeRepoHistory(
    private val flow: Flow<List<Weather>>
) : WeatherRepository {

    override suspend fun fetchCurrentWeather(lat: Double, lon: Double): Weather {
        error("Not needed")
    }

    override suspend fun saveFetchedWeather(weather: Weather) {}
    override fun observeWeatherHistory(): Flow<List<Weather>> = flow
}

class ObserveWeatherHistoryUseCase {
    @Test
    fun `observe emits history list`() = runTest {
        val sample = Weather(
            city = "Santo Tomas",
            country = "PH",
            tempCelsius = 30.0,
            sunriseEpochSec = 0L,
            sunsetEpochSec = 0L,
            conditionMain = "Clear",
            conditionDescription = "clear sky",
            fetchedAtEpochSec = 100L,
            timezoneOffsetSec = 0
        )

        val repo = FakeRepoHistory(flowOf(listOf(sample)))
        val useCase = ObserveWeatherHistoryUseCase(repo)

        useCase().test {
            val item = awaitItem()
            assertThat(item).hasSize(1)
            assertThat(item[0].city).isEqualTo("Santo Tomas")
            awaitComplete()
        }
    }
}