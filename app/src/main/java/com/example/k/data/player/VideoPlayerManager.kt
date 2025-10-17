package com.example.k.data.player

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackParameters
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.material.button.MaterialButton
import android.widget.Spinner
import android.widget.ArrayAdapter

class VideoPlayerManager(private val context: Context) {

    private var player: ExoPlayer? = null
    private var trackSelector: DefaultTrackSelector? = null

    fun initializePlayer(playerView: PlayerView, videoUrl: String) {
        player?.release()

        trackSelector = DefaultTrackSelector(context).apply {
            setParameters(buildUponParameters().setMaxVideoSizeSd())
        }

        player = ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector!!)
            .build().apply {
                setMediaItem(MediaItem.fromUri(videoUrl))
                prepare()
                playWhenReady = true
            }

        playerView.player = player
        playerView.showController()

        setupPlayerControls(playerView)
    }

    private fun setupPlayerControls(playerView: PlayerView) {
        playerView.setOnLongClickListener {
            showQualitySpeedDialog()
            true
        }
    }

    fun showQualitySpeedDialog() {
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(com.example.k.R.layout.dialog_quality_speed, null)
        val speedSpinner = dialogView.findViewById<Spinner>(com.example.k.R.id.speedSpinner)
        val qualitySpinner = dialogView.findViewById<Spinner>(com.example.k.R.id.qualitySpinner)
        val btnApply = dialogView.findViewById<MaterialButton>(com.example.k.R.id.btnApply)

        val speedOptions = arrayOf("0.5x", "0.75x", "Нормальная (1.0x)", "1.25x", "1.5x", "2.0x")
        val speedAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, speedOptions)
        speedAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        speedSpinner.adapter = speedAdapter
        speedSpinner.setSelection(2)

        val qualityOptions = arrayOf("Авто", "1080p", "720p", "480p", "360p")
        val qualityAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, qualityOptions)
        qualityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        qualitySpinner.adapter = qualityAdapter

        val dialog = AlertDialog.Builder(context)
            .setTitle("Настройки воспроизведения")
            .setView(dialogView)
            .setNegativeButton("Отмена") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        btnApply.setOnClickListener {
            applySpeedSetting(speedSpinner.selectedItemPosition)
            applyQualitySetting(qualitySpinner.selectedItemPosition)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun applySpeedSetting(selectedPosition: Int) {
        val speed = when (selectedPosition) {
            0 -> 0.5f
            1 -> 0.75f
            2 -> 1.0f
            3 -> 1.25f
            4 -> 1.5f
            5 -> 2.0f
            else -> 1.0f
        }
        player?.playbackParameters = PlaybackParameters(speed)
    }

    private fun applyQualitySetting(selectedPosition: Int) {
        val parametersBuilder = trackSelector?.buildUponParameters()
        parametersBuilder?.let { builder ->
            when (selectedPosition) {
                0 -> builder.setMaxVideoSize(Integer.MAX_VALUE, Integer.MAX_VALUE) // Авто
                1 -> builder.setMaxVideoSize(1920, 1080) // 1080p
                2 -> builder.setMaxVideoSize(1280, 720)  // 720p
                3 -> builder.setMaxVideoSize(854, 480)   // 480p
                4 -> builder.setMaxVideoSize(640, 360)   // 360p
            }
            trackSelector?.setParameters(builder)
        }
    }

    fun increaseSpeed() {
        val currentSpeed = player?.playbackParameters?.speed ?: 1.0f
        val newSpeed = (currentSpeed + 0.25f).coerceAtMost(2.0f)
        player?.playbackParameters = PlaybackParameters(newSpeed)
    }

    fun decreaseSpeed() {
        val currentSpeed = player?.playbackParameters?.speed ?: 1.0f
        val newSpeed = (currentSpeed - 0.25f).coerceAtLeast(0.5f)
        player?.playbackParameters = PlaybackParameters(newSpeed)
    }

    fun getCurrentSpeed(): Float {
        return player?.playbackParameters?.speed ?: 1.0f
    }

    fun releasePlayer() {
        player?.release()
        player = null
        trackSelector = null
    }

    fun getPlayer(): ExoPlayer? {
        return player
    }
}