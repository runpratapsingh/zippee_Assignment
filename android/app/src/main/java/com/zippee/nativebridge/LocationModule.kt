package com.zippee.nativebridge

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.facebook.react.bridge.*
import com.zippee.location.LocationProvider
import com.zippee.repository.PlacesRepository
import com.zippee.viewmodel.LocationViewModel
import com.zippee.viewmodel.UiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LocationModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    private val locationProvider = LocationProvider(reactContext)
    private val repository = PlacesRepository(locationProvider)
    private val viewModel = LocationViewModel(repository)
    private val scope = CoroutineScope(Dispatchers.Main)

    override fun getName(): String = "LocationModule"

    @ReactMethod
    fun getNearbyPlaces(promise: Promise) {
        // Check permission first
        if (!hasLocationPermission()) {
            promise.reject("PERMISSION_DENIED", "Location permission denied")
            return
        }

        scope.launch {
            viewModel.fetchNearbyPlaces()
            when (val state = viewModel.uiState.value) {
                is UiState.Success -> {
                    val array = Arguments.createArray()
                    state.data.forEach { place ->
                        val map = Arguments.createMap().apply {
                            putString("id", place.id)
                            putString("name", place.name)
                            putDouble("latitude", place.latitude)
                            putDouble("longitude", place.longitude)
                            putString("distance", place.distance)
                        }
                        array.pushMap(map)
                    }
                    promise.resolve(array)
                }
                is UiState.Error -> {
                    promise.reject("FETCH_ERROR", state.message)
                }
                is UiState.Loading -> {
                    // This shouldn't happen after await, but just in case
                }
            }
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(reactApplicationContext, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(reactApplicationContext, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }
}
