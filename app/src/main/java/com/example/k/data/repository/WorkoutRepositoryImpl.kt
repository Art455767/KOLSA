package com.example.k.data.repository

import com.example.k.data.api.ApiService
import com.example.k.data.mappers.toDomain
import com.example.k.domain.models.Workout
import com.example.k.domain.repository.WorkoutRepository
import javax.inject.Inject

class WorkoutRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : WorkoutRepository {

    private companion object {
        const val BASE_URL = "https://ref.test.kolsa.ru"
        const val INVALID_WORKOUT_ID_ERROR = "ID тренировки не указан"
    }

    override suspend fun getWorkouts(): Result<List<Workout>> = try {
        val response = apiService.getWorkouts()
        if (response.isSuccessful) {
            val dataWorkouts = response.body() ?: emptyList()
            Result.success(dataWorkouts.toDomain())
        } else {
            Result.failure(Exception("Ошибка сервера: ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Ошибка сети: ${e.message}"))
    }

    override suspend fun getWorkoutById(workoutId: Int): Result<Workout> {
        if (workoutId == -1) {
            return Result.failure(Exception(INVALID_WORKOUT_ID_ERROR))
        }

        return try {
            val response = apiService.getWorkouts()
            if (response.isSuccessful) {
                val workout = response.body()?.find { it.id == workoutId }
                if (workout != null) {
                    Result.success(workout.toDomain())
                } else {
                    Result.failure(Exception("Тренировка не найдена"))
                }
            } else {
                Result.failure(Exception("Ошибка сервера: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка сети: ${e.message}"))
        }
    }

    override suspend fun getVideoUrl(workoutId: Int): Result<String> {
        if (workoutId == -1) {
            return Result.failure(Exception(INVALID_WORKOUT_ID_ERROR))
        }

        return try {
            val response = apiService.getVideo(workoutId)
            if (response.isSuccessful) {
                val video = response.body()
                when {
                    video?.link?.startsWith("http") == true -> Result.success(video.link)
                    video?.link?.startsWith("/") == true -> Result.success("$BASE_URL${video.link}")
                    else -> Result.failure(Exception("Некорректный формат видео"))
                }
            } else {
                Result.failure(Exception("Ошибка сервера: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка сети: ${e.message}"))
        }
    }
}