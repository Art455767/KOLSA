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
import com.example.k.R
import com.example.k.data.models.ApiResult
import com.example.k.data.player.VideoPlayerManager
import com.google.android.exoplayer2.ui.PlayerView

class PlayerFragment : Fragment() {

    private lateinit var playerView: PlayerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvTitle: TextView
    private lateinit var tvType: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvDescription: TextView

    private val viewModel: PlayerViewModel by viewModels {
        PlayerViewModelFactory(
            workoutId = arguments?.getInt(ARG_WORKOUT_ID) ?: -1
        )
    }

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

        setupObservers()
    }

    private fun setupObservers() {
        viewModel.workoutDetails.observe(viewLifecycleOwner) { workout ->
            workout?.let {
                tvTitle.text = it.title
                tvType.text = it.getTypeName()
                tvDuration.text = it.duration
                tvDescription.text = it.description ?: "Описание отсутствует"
            }
        }

        viewModel.videoUrl.observe(viewLifecycleOwner) { result ->
            when (result) {
                is ApiResult.Success -> {
                    progressBar.visibility = View.GONE
                    videoPlayerManager.initializePlayer(playerView, result.data)
                }
                is ApiResult.Failure -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), result.exception.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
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