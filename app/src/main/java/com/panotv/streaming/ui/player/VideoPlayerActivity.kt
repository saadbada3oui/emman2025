package com.panotv.streaming.ui.player

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSource
import com.google.android.exoplayer2.util.Util
import com.panotv.streaming.R
import com.panotv.streaming.data.model.Channel
import com.panotv.streaming.databinding.ActivityVideoPlayerBinding
import com.panotv.streaming.utils.BlurUtils

class VideoPlayerActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityVideoPlayerBinding
    private var player: ExoPlayer? = null
    private lateinit var channel: Channel
    private var isFullscreen = false
    private var playWhenReady = true
    private var currentWindow = 0
    private var playbackPosition = 0L
    
    companion object {
        const val EXTRA_CHANNEL = "extra_channel"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Get channel from intent
        channel = intent.getParcelableExtra(EXTRA_CHANNEL) ?: run {
            finish()
            return
        }
        
        setupUI()
        setupPlayerControls()
    }
    
    private fun setupUI() {
        // Set channel information
        binding.channelNameTextView.text = channel.name
        binding.channelDescriptionTextView.text = channel.description
        
        // Load channel logo and create blurred background
        loadChannelLogo()
        
        // Hide system UI for immersive experience
        hideSystemUI()
        
        // Keep screen on while playing
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    
    private fun loadChannelLogo() {
        // Load logo into ImageView
        Glide.with(this)
            .load(channel.logoUrl)
            .placeholder(R.drawable.ic_logo)
            .error(R.drawable.ic_logo)
            .into(binding.channelLogoImageView)
        
        // Load logo for blurred background
        Glide.with(this)
            .asBitmap()
            .load(channel.logoUrl)
            .into(object : CustomTarget<android.graphics.Bitmap>() {
                override fun onResourceReady(
                    resource: android.graphics.Bitmap,
                    transition: Transition<in android.graphics.Bitmap>?
                ) {
                    // Create blurred background
                    val blurredBitmap = BlurUtils.blur(this@VideoPlayerActivity, resource, 25f)
                    val drawable = BitmapDrawable(resources, blurredBitmap)
                    binding.backgroundImageView.setImageDrawable(drawable)
                }
                
                override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {
                    // Handle cleanup if needed
                }
            })
    }
    
    private fun setupPlayerControls() {
        binding.backButton.setOnClickListener {
            finish()
        }
        
        binding.fullscreenButton.setOnClickListener {
            toggleFullscreen()
        }
    }
    
    private fun initializePlayer() {
        if (player == null) {
            player = ExoPlayer.Builder(this)
                .build()
                .also { exoPlayer ->
                    binding.playerView.player = exoPlayer
                    
                    // Create HLS media source
                    val dataSourceFactory = DefaultDataSource.Factory(this)
                    val hlsMediaSource = HlsMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(MediaItem.fromUri(channel.streamUrl))
                    
                    exoPlayer.setMediaSource(hlsMediaSource)
                    exoPlayer.playWhenReady = playWhenReady
                    exoPlayer.seekTo(currentWindow, playbackPosition)
                    exoPlayer.prepare()
                    
                    // Add player listener
                    exoPlayer.addListener(object : Player.Listener {
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            when (playbackState) {
                                Player.STATE_BUFFERING -> {
                                    binding.loadingProgressBar.visibility = View.VISIBLE
                                    binding.bufferingTextView.visibility = View.VISIBLE
                                    binding.bufferingTextView.text = getString(R.string.player_buffering)
                                }
                                Player.STATE_READY -> {
                                    binding.loadingProgressBar.visibility = View.GONE
                                    binding.bufferingTextView.visibility = View.GONE
                                }
                                Player.STATE_ENDED -> {
                                    // Handle stream ended
                                    showError(getString(R.string.player_error_message))
                                }
                            }
                        }
                        
                        override fun onPlayerError(error: PlaybackException) {
                            binding.loadingProgressBar.visibility = View.GONE
                            binding.bufferingTextView.visibility = View.GONE
                            showError(getString(R.string.player_error_message))
                        }
                    })
                }
        }
    }
    
    private fun showError(message: String) {
        binding.errorLayout.visibility = View.VISIBLE
        binding.errorMessageTextView.text = message
        
        binding.retryButton.setOnClickListener {
            binding.errorLayout.visibility = View.GONE
            releasePlayer()
            initializePlayer()
        }
        
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    private fun toggleFullscreen() {
        if (isFullscreen) {
            exitFullscreen()
        } else {
            enterFullscreen()
        }
    }
    
    private fun enterFullscreen() {
        isFullscreen = true
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        
        // Hide channel info
        binding.channelInfoLayout.visibility = View.GONE
        
        // Update fullscreen button icon
        binding.fullscreenButton.setImageResource(R.drawable.ic_fullscreen_exit)
        
        hideSystemUI()
    }
    
    private fun exitFullscreen() {
        isFullscreen = false
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        // Show channel info
        binding.channelInfoLayout.visibility = View.VISIBLE
        
        // Update fullscreen button icon
        binding.fullscreenButton.setImageResource(R.drawable.ic_fullscreen)
        
        showSystemUI()
    }
    
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    
    private fun showSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        WindowInsetsControllerCompat(window, binding.root).show(WindowInsetsCompat.Type.systemBars())
    }
    
    override fun onStart() {
        super.onStart()
        if (Util.SDK_INT >= 24) {
            initializePlayer()
        }
    }
    
    override fun onResume() {
        super.onResume()
        if (Util.SDK_INT < 24 || player == null) {
            initializePlayer()
        }
    }
    
    override fun onPause() {
        super.onPause()
        if (Util.SDK_INT < 24) {
            releasePlayer()
        }
    }
    
    override fun onStop() {
        super.onStop()
        if (Util.SDK_INT >= 24) {
            releasePlayer()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        releasePlayer()
    }
    
    private fun releasePlayer() {
        player?.let { exoPlayer ->
            playbackPosition = exoPlayer.currentPosition
            currentWindow = exoPlayer.currentMediaItemIndex
            playWhenReady = exoPlayer.playWhenReady
            exoPlayer.release()
        }
        player = null
    }
    
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            if (!isFullscreen) {
                enterFullscreen()
            }
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            if (isFullscreen) {
                exitFullscreen()
            }
        }
    }
    
    override fun onBackPressed() {
        if (isFullscreen) {
            exitFullscreen()
        } else {
            super.onBackPressed()
        }
    }
}