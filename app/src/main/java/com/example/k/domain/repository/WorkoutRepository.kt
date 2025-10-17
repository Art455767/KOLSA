package com.example.k.domain.repository

import com.example.k.domain.models.Workout

interface WorkoutRepository {
    suspend fun getWorkouts(): Result<List<Workout>>
    suspend fun getWorkoutById(workoutId: Int): Result<Workout>
    suspend fun getVideoUrl(workoutId: Int): Result<String>
}