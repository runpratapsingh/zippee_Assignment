package com.zippee.viewmodel

import androidx.lifecycle.ViewModel
import com.zippee.model.Place
import com.zippee.repository.PlacesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed class UiState {
    object Loading : UiState()
    data class Success(val data: List<Place>) : UiState()
    data class Error(val message: String) : UiState()
}

class LocationViewModel(private val repository: PlacesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    suspend fun fetchNearbyPlaces() {
        _uiState.value = UiState.Loading
        repository.getNearbyPlaces()
            .onSuccess { places ->
                _uiState.value = UiState.Success(places)
            }
            .onFailure { error ->
                _uiState.value = UiState.Error(error.message ?: "UNKNOWN_ERROR")
            }
    }
}
