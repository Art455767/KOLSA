package com.example.k.presentation.screens

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.k.data.models.ApiResult
import com.example.k.data.models.Workout
import com.example.k.data.repository.WorkoutRepository
import kotlinx.coroutines.launch

class PlayerViewModel(
    private val repository: WorkoutRepository,
    private val workoutId: Int
) : ViewModel() {

    private val _workoutDetails = MutableLiveData<Workout?>()
    val workoutDetails: LiveData<Workout?> get() = _workoutDetails

    private val _videoUrl = MutableLiveData<ApiResult<String>>()
    val videoUrl: LiveData<ApiResult<String>> get() = _videoUrl

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading

    init {
        loadWorkoutDetailsAndVideo()
    }

    private fun loadWorkoutDetailsAndVideo() {

        _loading.value = true

        viewModelScope.launch {
            when (val workoutResult = repository.getWorkoutById(workoutId)) {
                is ApiResult.Success -> {
                    _workoutDetails.value = workoutResult.data
                }
                is ApiResult.Failure -> {
                    _videoUrl.value = ApiResult.Failure(workoutResult.exception)
                }
            }

            when (val videoResult = repository.getVideoUrl(workoutId)) {
                is ApiResult.Success -> {
                    _videoUrl.value = ApiResult.Success(videoResult.data)
                }
                is ApiResult.Failure -> {
                    if (_videoUrl.value == null) {
                        _videoUrl.value = ApiResult.Failure(videoResult.exception)
                    }
                }
            }

            _loading.value = false
        }
    }
}