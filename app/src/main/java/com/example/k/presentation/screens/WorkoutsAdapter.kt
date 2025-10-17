package com.example.k.presentation.screens

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.k.R
import com.example.k.domain.models.Workout

class WorkoutsAdapter(
    private var workouts: List<Workout>,
    private val onItemClick: (Workout) -> Unit
) : RecyclerView.Adapter<WorkoutsAdapter.WorkoutViewHolder>() {

    class WorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val type: TextView = itemView.findViewById(R.id.tvType)
        val duration: TextView = itemView.findViewById(R.id.tvDuration)
        val description: TextView = itemView.findViewById(R.id.tvDescription)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkoutViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout, parent, false)
        return WorkoutViewHolder(view)
    }

    override fun onBindViewHolder(holder: WorkoutViewHolder, position: Int) {
        val workout = workouts[position]

        holder.title.text = workout.title
        holder.type.text = getTypeName(workout.type)
        holder.duration.text = workout.duration
        holder.description.text = workout.description ?: "Описание отсутствует"

        holder.itemView.setOnClickListener {
            onItemClick(workout)
        }
    }

    private fun getTypeName(type: com.example.k.domain.models.WorkoutType): String {
        return when (type) {
            com.example.k.domain.models.WorkoutType.WORKOUT -> "Тренировка"
            com.example.k.domain.models.WorkoutType.LIVE -> "Эфир"
            com.example.k.domain.models.WorkoutType.COMPLEX -> "Комплекс"
        }
    }

    override fun getItemCount(): Int = workouts.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newWorkouts: List<Workout>) {
        workouts = newWorkouts
        notifyDataSetChanged()
    }
}