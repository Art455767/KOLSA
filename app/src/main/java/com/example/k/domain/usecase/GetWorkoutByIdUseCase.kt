package com.example.k.domain.usecase

import com.example.k.domain.models.Workout
import com.example.k.domain.repository.WorkoutRepository
import javax.inject.Inject

class GetWorkoutByIdUseCase @Inject constructor(
    private val repository: WorkoutRepository
) {
    suspend operator fun invoke(workoutId: Int): Result<Workout> {
        return repository.getWorkoutById(workoutId)
    }
}