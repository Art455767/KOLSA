package com.example.k.data.repository

import com.example.k.data.api.ApiService
import com.example.k.data.models.ApiResult
import com.example.k.data.models.Workout

class WorkoutRepository(private val apiService: ApiService) {

    private companion object {
        const val BASE_URL = "https://ref.test.kolsa.ru"
        const val INVALID_WORKOUT_ID_ERROR = "ID тренировки не указан"
    }

    suspend fun getWorkouts(): ApiResult<List<Workout>> = try {
        val response = apiService.getWorkouts()
        if (response.isSuccessful) {
            ApiResult.Success(response.body() ?: emptyList())
        } else {
            ApiResult.Failure(Exception("Ошибка сервера: ${response.code()}"))
        }
    } catch (e: Exception) {
        ApiResult.Failure(Exception("Ошибка сети: ${e.message}"))
    }

    suspend fun getWorkoutById(workoutId: Int): ApiResult<Workout> {
        if (workoutId == -1) {
            return ApiResult.Failure(Exception(INVALID_WORKOUT_ID_ERROR))
        }

        return try {
            val response = apiService.getWorkouts()
            if (response.isSuccessful) {
                val workout = response.body()?.find { it.id == workoutId }
                if (workout != null) {
                    ApiResult.Success(workout)
                } else {
                    ApiResult.Failure(Exception("Тренировка не найдена"))
                }
            } else {
                ApiResult.Failure(Exception("Ошибка сервера: ${response.code()}"))
            }
        } catch (e: Exception) {
            ApiResult.Failure(Exception("Ошибка сети: ${e.message}"))
        }
    }

    suspend fun getVideoUrl(workoutId: Int): ApiResult<String> {
        if (workoutId == -1) {
            return ApiResult.Failure(Exception(INVALID_WORKOUT_ID_ERROR))
        }

        return try {
            val response = apiService.getVideo(workoutId)
            if (response.isSuccessful) {
                val video = response.body()
                when {
                    video?.link?.startsWith("http") == true -> ApiResult.Success(video.link)
                    video?.link?.startsWith("/") == true -> ApiResult.Success("$BASE_URL${video.link}")
                    else -> ApiResult.Failure(Exception("Некорректный формат видео"))
                }
            } else {
                ApiResult.Failure(Exception("Ошибка сервера: ${response.code()}"))
            }
        } catch (e: Exception) {
            ApiResult.Failure(Exception("Ошибка сети: ${e.message}"))
        }
    }
}