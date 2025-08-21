package com.panotv.app.ui.player

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.panotv.app.R
import com.panotv.app.data.model.Channel
import com.panotv.app.databinding.ActivityPlayerBinding

class PlayerActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityPlayerBinding
    private lateinit var viewModel: PlayerViewModel
    private var player: ExoPlayer? = null
    
    companion object {
        const val EXTRA_CHANNEL_ID = "extra_channel_id"
        
        fun start(context: Context, channelId: String) {
            val intent = Intent(context, PlayerActivity::class.java).apply {
                putExtra(EXTRA_CHANNEL_ID, channelId)
            }
            context.startActivity(intent)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Set fullscreen
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupViewModel()
        setupPlayer()
        setupUI()
        observeData()
        
        // Get channel ID from intent
        val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID)
        if (channelId != null) {
            viewModel.loadChannel(channelId)
        } else {
            finish()
        }
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[PlayerViewModel::class.java]
    }
    
    private fun setupPlayer() {
        player = ExoPlayer.Builder(this).build().apply {
            addListener(playerListener)
            binding.playerView.player = this
        }
    }
    
    private fun setupUI() {
        // Back button
        binding.backButton.setOnClickListener {
            onBackPressed()
        }
        
        // Fullscreen button
        binding.fullscreenButton.setOnClickListener {
            toggleFullscreen()
        }
        
        // Favorite button
        binding.favoriteButton.setOnClickListener {
            viewModel.toggleFavorite()
        }
        
        // Retry button
        binding.retryButton.setOnClickListener {
            viewModel.retryPlayback()
        }
    }
    
    private fun observeData() {
        viewModel.channel.observe(this) { channel ->
            channel?.let { updateChannelInfo(it) }
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            binding.loadingView.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        viewModel.error.observe(this) { error ->
            error?.let {
                binding.errorView.visibility = View.VISIBLE
                binding.errorText.text = it
            } ?: run {
                binding.errorView.visibility = View.GONE
            }
        }
        
        viewModel.isFavorite.observe(this) { isFavorite ->
            binding.favoriteButton.setImageResource(
                if (isFavorite) R.drawable.ic_favorite_filled
                else R.drawable.ic_favorite_border
            )
        }
    }
    
    private fun updateChannelInfo(channel: Channel) {
        binding.channelName.text = channel.getDisplayName()
        binding.channelCategory.text = channel.getCategoryDisplayName()
        
        // Load channel logo
        binding.channelLogo.setImageResource(R.drawable.ic_channel_placeholder)
        
        // Start playback
        startPlayback(channel.streamUrl)
    }
    
    private fun startPlayback(streamUrl: String) {
        try {
            val mediaSource = HlsMediaSource.Factory(DefaultHttpDataSource.Factory())
                .createMediaSource(MediaItem.fromUri(streamUrl))
            
            player?.apply {
                setMediaSource(mediaSource)
                prepare()
                play()
            }
        } catch (e: Exception) {
            viewModel.setError("Erreur de lecture: ${e.message}")
        }
    }
    
    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    binding.loadingView.visibility = View.VISIBLE
                }
                Player.STATE_READY -> {
                    binding.loadingView.visibility = View.GONE
                    binding.errorView.visibility = View.GONE
                }
                Player.STATE_ENDED -> {
                    // Handle playback ended
                }
                Player.STATE_IDLE -> {
                    // Handle idle state
                }
            }
        }
        
        override fun onPlayerError(error: com.google.android.exoplayer2.PlaybackException) {
            viewModel.setError("Erreur de lecture: ${error.message}")
        }
    }
    
    private fun toggleFullscreen() {
        if (binding.playerView.isFullscreen) {
            binding.playerView.exitFullscreen()
            binding.fullscreenButton.setImageResource(R.drawable.ic_fullscreen)
        } else {
            binding.playerView.enterFullscreen()
            binding.fullscreenButton.setImageResource(R.drawable.ic_fullscreen_exit)
        }
    }
    
    override fun onResume() {
        super.onResume()
        player?.play()
    }
    
    override fun onPause() {
        super.onPause()
        player?.pause()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
    
    override fun onBackPressed() {
        if (binding.playerView.isFullscreen) {
            binding.playerView.exitFullscreen()
        } else {
            super.onBackPressed()
        }
    }
}