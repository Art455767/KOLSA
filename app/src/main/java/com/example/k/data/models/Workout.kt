package com.example.k.data.models

data class Workout(
    val id: Int,
    val title: String,
    val description: String?,
    val type: Int,
    val duration: String
) {
    fun getTypeName(): String = when(type) {
        1 -> "Тренировка"
        2 -> "Эфир"
        3 -> "Комплекс"
        else -> "Неизвестно"
    }
}