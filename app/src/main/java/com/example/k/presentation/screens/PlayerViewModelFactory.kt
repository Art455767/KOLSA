package com.example.k.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.k.data.api.ApiService
import com.example.k.data.repository.WorkoutRepository

class PlayerViewModelFactory(
    private val workoutId: Int
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlayerViewModel::class.java)) {
            val repository = WorkoutRepository(ApiService.Companion.create())
            return PlayerViewModel(repository, workoutId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}