package com.example.k.data.models

import com.google.gson.annotations.SerializedName

data class VideoWorkout(
    @SerializedName("id")
    val id: Int,

    @SerializedName("duration")
    val duration: String,

    @SerializedName("link")
    val link: String
)