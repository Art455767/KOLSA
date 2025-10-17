package com.example.k.data.api

import com.example.k.data.models.VideoWorkout
import com.example.k.data.models.Workout
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query


interface ApiService {
    @GET("get_workouts")
    suspend fun getWorkouts(): Response<List<Workout>>

    @GET("get_video")
    suspend fun getVideo(@Query("id") id: Int): Response<VideoWorkout>

    companion object {
        private const val BASE_URL = "https://ref.test.kolsa.ru/"

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}