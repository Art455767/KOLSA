package com.example.k.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.k.domain.models.Workout
import com.example.k.domain.usecase.GetWorkoutsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutsViewModel @Inject constructor(
    private val getWorkoutsUseCase: GetWorkoutsUseCase
) : ViewModel() {

    private val _workouts = MutableStateFlow<List<Workout>>(emptyList())
    val workouts: StateFlow<List<Workout>> = _workouts.asStateFlow()

    private val _filteredWorkouts = MutableStateFlow<List<Workout>>(emptyList())
    val filteredWorkouts: StateFlow<List<Workout>> = _filteredWorkouts.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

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
            getWorkoutsUseCase().onSuccess { workouts ->
                allWorkouts = workouts
                applyFilters()
                _loading.value = false
            }.onFailure { exception ->
                _error.value = exception.message
                _loading.value = false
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
            filtered = filtered.filter { it.type.id == type }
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