package com.example.k.domain.usecase

import com.example.k.domain.models.Workout
import com.example.k.domain.repository.WorkoutRepository
import javax.inject.Inject

class GetWorkoutsUseCase @Inject constructor(
    private val repository: WorkoutRepository
) {
    suspend operator fun invoke(): Result<List<Workout>> {
        return repository.getWorkouts()
    }
}