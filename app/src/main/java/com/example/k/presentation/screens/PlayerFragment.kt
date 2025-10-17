package com.example.k.presentation.screens

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.k.R
import com.example.k.data.player.VideoPlayerManager
import com.google.android.exoplayer2.ui.PlayerView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PlayerFragment : Fragment() {

    private lateinit var playerView: PlayerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvTitle: TextView
    private lateinit var tvType: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvDescription: TextView

    private val viewModel: PlayerViewModel by viewModels()

    private lateinit var videoPlayerManager: VideoPlayerManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_player, container, false)

        playerView = view.findViewById(R.id.playerView)
        progressBar = view.findViewById(R.id.progressBar)
        tvTitle = view.findViewById(R.id.tvWorkoutTitle)
        tvType = view.findViewById(R.id.tvWorkoutType)
        tvDuration = view.findViewById(R.id.tvWorkoutDuration)
        tvDescription = view.findViewById(R.id.tvWorkoutDescription)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        videoPlayerManager = VideoPlayerManager(requireContext())

        playerView.setOnLongClickListener {
            videoPlayerManager.showQualitySpeedDialog()
            true
        }

        val workoutId = arguments?.getInt(ARG_WORKOUT_ID) ?: -1
        viewModel.loadWorkoutDetails(workoutId)

        setupObservers()
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.workoutDetails.collect { workout ->
                    workout?.let {
                        tvTitle.text = it.title
                        tvType.text = getTypeName(it.type)
                        tvDuration.text = it.duration
                        tvDescription.text = it.description ?: "Описание отсутствует"
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.videoUrl.collect { result ->
                    result?.let {
                        it.onSuccess { videoUrl ->
                            progressBar.visibility = View.GONE
                            videoPlayerManager.initializePlayer(playerView, videoUrl)
                        }.onFailure { exception ->
                            progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), exception.message, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.loading.collect { isLoading ->
                    progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun getTypeName(type: com.example.k.domain.models.WorkoutType): String {
        return when (type) {
            com.example.k.domain.models.WorkoutType.WORKOUT -> "Тренировка"
            com.example.k.domain.models.WorkoutType.LIVE -> "Эфир"
            com.example.k.domain.models.WorkoutType.COMPLEX -> "Комплекс"
        }
    }

    override fun onPause() {
        super.onPause()
        videoPlayerManager.getPlayer()?.playWhenReady = false
    }

    override fun onResume() {
        super.onResume()
        videoPlayerManager.getPlayer()?.playWhenReady = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        videoPlayerManager.releasePlayer()
    }

    companion object {
        private const val ARG_WORKOUT_ID = "workout_id"

        fun newInstance(workoutId: Int): PlayerFragment {
            return PlayerFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_WORKOUT_ID, workoutId)
                }
            }
        }
    }
}