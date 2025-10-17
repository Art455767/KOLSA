package com.example.k.presentation.screens

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.k.data.models.ApiResult
import com.example.k.data.models.Workout
import com.example.k.data.repository.WorkoutRepository
import kotlinx.coroutines.launch

class WorkoutsViewModel(private val repository: WorkoutRepository) : ViewModel() {

    private val _workouts = MutableLiveData<List<Workout>>()
    val workouts: LiveData<List<Workout>> = _workouts

    private val _filteredWorkouts = MutableLiveData<List<Workout>>()
    val filteredWorkouts: LiveData<List<Workout>> = _filteredWorkouts

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var allWorkouts: List<Workout> = emptyList()
    private var currentFilter: Int? = null
    private var currentSearchQuery: String = ""

    init {
        loadWorkouts()
    }

    fun loadWorkouts() {
        _loading.value = true
        _error.value = null

        viewModelScope.launch {
            when (val result = repository.getWorkouts()) {
                is ApiResult.Success -> {
                    allWorkouts = result.data
                    applyFilters()
                    _loading.value = false
                }
                is ApiResult.Failure -> {
                    _error.value = result.exception.message
                    _loading.value = false
                }
            }
        }
    }

    fun setFilter(type: Int?) {
        currentFilter = type
        applyFilters()
    }

    fun search(query: String) {
        currentSearchQuery = query
        applyFilters()
    }

    private fun applyFilters() {
        var filtered = allWorkouts

        currentFilter?.let { type ->
            filtered = filtered.filter { it.type == type }
        }

        if (currentSearchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(currentSearchQuery, ignoreCase = true)
            }
        }

        _filteredWorkouts.value = filtered
    }

    fun clearError() {
        _error.value = null
    }
}