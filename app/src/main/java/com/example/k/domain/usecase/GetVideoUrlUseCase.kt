package com.example.k.domain.usecase

import com.example.k.domain.repository.WorkoutRepository
import javax.inject.Inject

class GetVideoUrlUseCase @Inject constructor(
    private val repository: WorkoutRepository
) {
    suspend operator fun invoke(workoutId: Int): Result<String> {
        return repository.getVideoUrl(workoutId)
    }
}