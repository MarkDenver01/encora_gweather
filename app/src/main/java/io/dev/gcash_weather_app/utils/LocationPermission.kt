package io.dev.gcash_weather_app.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed interface LocationState {
    data object Idle : LocationState
    data object PermissionDenied : LocationState
    data class Success(val lat: Double, val lon: Double) : LocationState
    data class Error(val message: String) : LocationState
}

@Composable
fun rememberCurrentLocationState(
    context: Context,
    requestOnStart: Boolean = true
): androidx.compose.runtime.State<LocationState> {
    val state = remember { mutableStateOf<LocationState>(LocationState.Idle) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val fine = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            // Permission granted -> fetch location
            // trigger via LaunchedEffect below by updating a key
            state.value = LocationState.Idle
        } else {
            state.value = LocationState.PermissionDenied
        }
    }

    // Request permission once
    LaunchedEffect(requestOnStart) {
        if (requestOnStart) {
            launcher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // After permission granted, fetch location
    LaunchedEffect(state.value) {
        // If permission denied, don't try
        if (state.value is LocationState.PermissionDenied) return@LaunchedEffect

        // If still idle, attempt to fetch (assumes permission is granted)
        if (state.value == LocationState.Idle) {
            val loc = runCatching { context.getOneShotLocation() }.getOrNull()
            state.value = if (loc != null) {
                LocationState.Success(loc.latitude, loc.longitude)
            } else {
                LocationState.Error("Unable to get current location.")
            }
        }
    }

    return state
}

@SuppressLint("MissingPermission")
private suspend fun Context.getOneShotLocation(): Location? {
    val client = LocationServices.getFusedLocationProviderClient(this)

    return suspendCancellableCoroutine { cont ->
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resume(null) }
    }
}