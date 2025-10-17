package com.example.k.domain.models

enum class WorkoutType(val id: Int) {
    WORKOUT(1),
    LIVE(2),
    COMPLEX(3);

    companion object {
        fun fromId(id: Int): WorkoutType {
            return values().find { it.id == id } ?: WORKOUT
        }
    }
}