package com.example.k.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.k.domain.models.Workout
import com.example.k.domain.usecase.GetVideoUrlUseCase
import com.example.k.domain.usecase.GetWorkoutByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val getWorkoutByIdUseCase: GetWorkoutByIdUseCase,
    private val getVideoUrlUseCase: GetVideoUrlUseCase
) : ViewModel() {

    private val _workoutDetails = MutableStateFlow<Workout?>(null)
    val workoutDetails: StateFlow<Workout?> = _workoutDetails.asStateFlow()

    private val _videoUrl = MutableStateFlow<Result<String>?>(null)
    val videoUrl: StateFlow<Result<String>?> = _videoUrl.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    fun loadWorkoutDetails(workoutId: Int) {
        _loading.value = true

        viewModelScope.launch {
            getWorkoutByIdUseCase(workoutId).onSuccess { workout ->
                _workoutDetails.value = workout
                loadVideoUrl(workoutId)
            }.onFailure { exception ->
                _loading.value = false
                _videoUrl.value = Result.failure(exception)
            }
        }
    }

    private suspend fun loadVideoUrl(workoutId: Int) {
        getVideoUrlUseCase(workoutId).onSuccess { url ->
            _videoUrl.value = Result.success(url)
            _loading.value = false
        }.onFailure { exception ->
            _videoUrl.value = Result.failure(exception)
            _loading.value = false
        }
    }
}