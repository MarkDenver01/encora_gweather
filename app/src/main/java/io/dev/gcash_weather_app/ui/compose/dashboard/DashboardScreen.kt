package io.dev.gcash_weather_app.ui.compose.dashboard

import android.util.Log
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import io.dev.domain.model.Weather
import io.dev.gcash_weather_app.R
import io.dev.gcash_weather_app.ui.presentation.CurrentWeatherUiState
import io.dev.gcash_weather_app.ui.presentation.WeatherViewModel
import io.dev.gcash_weather_app.utils.LocationState
import io.dev.gcash_weather_app.utils.rememberCurrentLocationState
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.filled.Logout
import io.dev.gcash_weather_app.ui.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashBoardScreen(
    navController: NavController,
    viewModel: WeatherViewModel = hiltViewModel(),
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    val uiState by viewModel.uiState.collectAsState()
    val history by viewModel.history.collectAsState()

    // TODO: Replace with real current location
    // val lat = remember { 14.5995 }
    // val lon = remember { 120.9842 }

    // get real current location
    val context = LocalContext.current
    val locationState by rememberCurrentLocationState(context)

    // Fetch weather when successfully get location
    LaunchedEffect(locationState) {
        if (locationState is LocationState.Success) {
            val s = locationState as LocationState.Success
            viewModel.loadCurrentWeather(s.lat, s.lon)
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = remember { listOf("Current", "History") }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Weather",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(
                        onClick = {
                            val s = locationState
                            if (s is LocationState.Success) {
                                viewModel.loadCurrentWeather(s.lat, s.lon)
                            } else {
                                // this will only happens if location permission is not set
                                // TODO: add dialog message or navigate to the app settings to allow the location
                                Log.e("DashBoardScreen", "Location is not yet set")
                            }
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }

                    IconButton(
                        onClick = {
                            viewModel.logout {
                                navController.navigate(Routes.AUTH_ROUTE) {
                                    popUpTo(Routes.DASHBOARD_ROUTE) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            when (val s = locationState) {
                is LocationState.PermissionDenied -> {
                    Text(
                        "Location permission denied. Weather may not load.",
                        modifier = Modifier.padding(12.dp)
                    )
                }
                is LocationState.Error -> {
                    Text(
                        "Location error: ${s.message}",
                        modifier = Modifier.padding(12.dp)
                    )
                }
                else -> Unit
            }

            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> CurrentWeatherTab(
                    state = uiState,
                    onRetry = {
                        val s2 = locationState
                        if (s2 is LocationState.Success) {
                            viewModel.loadCurrentWeather(s2.lat, s2.lon)
                        }
                    },
                    onDismissError = viewModel::clearError
                )
                1 -> WeatherHistoryTab(history = history)
            }
        }
    }
}

@Composable
private fun CurrentWeatherTab(
    state: CurrentWeatherUiState,
    onRetry: () -> Unit,
    onDismissError: () -> Unit
) {
    when {
        state.isLoading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.errorMessage != null -> {
            ErrorState(
                message = state.errorMessage,
                onRetry = onRetry,
                onDismiss = onDismissError
            )
        }

        state.weather == null -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No weather data yet.")
            }
        }

        else -> CurrentWeatherContent(weather = state.weather)
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = message)
            Spacer(Modifier.height(12.dp))
            Row {
                Button(onClick = onRetry) { Text("Retry") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = onDismiss) { Text("Dismiss") }
            }
        }
    }
}

@Composable
private fun CurrentWeatherContent(weather: Weather) {
    val lottieRes = remember(weather.conditionMain, weather.fetchedAtEpochSec, weather.timezoneOffsetSec) {
        pickWeatherLottieRes(
            conditionMain = weather.conditionMain,
            fetchedAtEpochSec = weather.fetchedAtEpochSec,
            timezoneOffsetSec = weather.timezoneOffsetSec
        )
    }

    val sunrise = remember(weather.sunriseEpochSec, weather.timezoneOffsetSec) {
        formatLocalTime(weather.sunriseEpochSec, weather.timezoneOffsetSec)
    }

    val sunset = remember(weather.sunsetEpochSec, weather.timezoneOffsetSec) {
        formatLocalTime(weather.sunsetEpochSec, weather.timezoneOffsetSec)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WeatherLottieIcon(
                        resId = lottieRes,
                        modifier = Modifier.size(36.dp)
                    )

                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${weather.city}, ${weather.country}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = weather.conditionDescription.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Text(
                    text = "${weather.tempCelsius.toInt()}°C",
                    style = MaterialTheme.typography.displaySmall
                )

                Divider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Sunrise", style = MaterialTheme.typography.labelLarge)
                        Text(sunrise, style = MaterialTheme.typography.bodyLarge)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Sunset", style = MaterialTheme.typography.labelLarge)
                        Text(sunset, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Text(
            text = "Updated: ${formatLocalDateTime(weather.fetchedAtEpochSec, weather.timezoneOffsetSec)}",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun WeatherHistoryTab(history: List<Weather>) {
    if (history.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No history yet. Open the app to save fetched weather.")
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(history) { item ->
            val lottieRes = pickWeatherLottieRes(
                conditionMain = item.conditionMain,
                fetchedAtEpochSec = item.fetchedAtEpochSec,
                timezoneOffsetSec = item.timezoneOffsetSec
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WeatherLottieIcon(
                            resId = lottieRes,
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${item.city}, ${item.country}",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.conditionDescription.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = "${item.tempCelsius.toInt()}°C",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(
                        text = "Fetched: ${formatLocalDateTime(item.fetchedAtEpochSec, item.timezoneOffsetSec)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

/**
 * Rule:
 * - Clear => sun icon before 6PM, moon icon from 6PM onwards (local time).
 * - Other conditions => their own icons.
 */
@RawRes
private fun pickWeatherLottieRes(
    conditionMain: String,
    fetchedAtEpochSec: Long,
    timezoneOffsetSec: Int
): Int {
    val main = conditionMain.trim().lowercase()

    val localHour = Instant.ofEpochSecond(fetchedAtEpochSec)
        .atOffset(ZoneOffset.ofTotalSeconds(timezoneOffsetSec))
        .hour

    val isPast6Pm = localHour >= 18

    return when {
        main.contains("rain") || main.contains("drizzle") -> R.raw.ic_rain
        main.contains("thunder") -> R.raw.ic_thunder
        main.contains("snow") -> R.raw.ic_snow
        main.contains("cloud") -> R.raw.ic_clouds
        main.contains("mist") || main.contains("fog") || main.contains("haze") -> R.raw.ic_fog
        main.contains("clear") && isPast6Pm -> R.raw.ic_clear_night
        main.contains("clear") -> R.raw.ic_clear_day
        else -> if (isPast6Pm) R.raw.ic_clear_night else R.raw.ic_unknown
    }
}

@Composable
private fun WeatherLottieIcon(
    @RawRes resId: Int,
    modifier: Modifier = Modifier
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(resId))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier
    )
}

private fun formatLocalTime(epochSec: Long, timezoneOffsetSec: Int): String {
    val formatter = DateTimeFormatter.ofPattern("h:mm a")
    return Instant.ofEpochSecond(epochSec)
        .atOffset(ZoneOffset.ofTotalSeconds(timezoneOffsetSec))
        .format(formatter)
}

private fun formatLocalDateTime(epochSec: Long, timezoneOffsetSec: Int): String {
    val formatter = DateTimeFormatter.ofPattern("MMM d, yyyy • h:mm a")
    return Instant.ofEpochSecond(epochSec)
        .atOffset(ZoneOffset.ofTotalSeconds(timezoneOffsetSec))
        .format(formatter)
}
