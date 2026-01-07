package com.zippee.repository

import android.location.Location
import com.zippee.model.Place
import com.zippee.location.LocationProvider
import java.util.UUID

class PlacesRepository(private val locationProvider: LocationProvider) {

    suspend fun getNearbyPlaces(): Result<List<Place>> {
        if (!locationProvider.isLocationEnabled()) {
            return Result.failure(Exception("LOCATION_SERVICES_OFF"))
        }

        val currentLocation = locationProvider.getCurrentLocation() 
            ?: return Result.failure(Exception("LOCATION_FETCH_FAILED"))

        // Mock data near common coordinates or current location
        val mockPlaces = listOf(
            MockData("Coffee Shop", currentLocation.latitude + 0.001, currentLocation.longitude + 0.001),
            MockData("Pizzeria", currentLocation.latitude - 0.002, currentLocation.longitude + 0.002),
            MockData("Public Park", currentLocation.latitude + 0.003, currentLocation.longitude - 0.001),
            MockData("Library", currentLocation.latitude - 0.001, currentLocation.longitude - 0.003),
            MockData("Tech Hub", currentLocation.latitude + 0.005, currentLocation.longitude + 0.005)
        )

        val places = mockPlaces.map { mock ->
            val placeLocation = Location("").apply {
                latitude = mock.lat
                longitude = mock.lng
            }
            val distanceMeters = currentLocation.distanceTo(placeLocation)
            val distanceKm = String.format("%.2f km", distanceMeters / 1000)

            Place(
                id = UUID.randomUUID().toString(),
                name = mock.name,
                latitude = mock.lat,
                longitude = mock.lng,
                distance = distanceKm
            )
        }

        return Result.success(places)
    }

    private data class MockData(val name: String, val lat: Double, val lng: Double)
}
