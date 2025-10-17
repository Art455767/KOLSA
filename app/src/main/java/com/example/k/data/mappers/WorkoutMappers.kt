package com.example.k.data.mappers

import com.example.k.data.models.Workout as DataWorkout
import com.example.k.domain.models.Workout as DomainWorkout
import com.example.k.domain.models.WorkoutType

fun DataWorkout.toDomain(): DomainWorkout {
    return DomainWorkout(
        id = id,
        title = title,
        description = description,
        type = WorkoutType.fromId(type),
        duration = duration
    )
}

fun List<DataWorkout>.toDomain(): List<DomainWorkout> {
    return map { it.toDomain() }
}