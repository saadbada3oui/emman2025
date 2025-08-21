package com.panotv.streaming.ui.splash

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.panotv.streaming.R
import com.panotv.streaming.databinding.ActivitySplashBinding
import com.panotv.streaming.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySplashBinding
    
    companion object {
        private const val SPLASH_DURATION = 2500L // 2.5 seconds
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        startAnimations()
        navigateToMain()
    }
    
    private fun setupUI() {
        // Hide system bars for full immersion
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
    }
    
    private fun startAnimations() {
        // Logo fade in animation
        val logoFadeIn = ObjectAnimator.ofFloat(binding.logoImageView, "alpha", 0f, 1f).apply {
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
        }
        
        // Logo scale animation
        val logoScaleX = ObjectAnimator.ofFloat(binding.logoImageView, "scaleX", 0.8f, 1f).apply {
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
        }
        
        val logoScaleY = ObjectAnimator.ofFloat(binding.logoImageView, "scaleY", 0.8f, 1f).apply {
            duration = 1000
            interpolator = AccelerateDecelerateInterpolator()
        }
        
        // App name fade in animation (delayed)
        val appNameFadeIn = ObjectAnimator.ofFloat(binding.appNameTextView, "alpha", 0f, 1f).apply {
            duration = 800
            startDelay = 500
            interpolator = AccelerateDecelerateInterpolator()
        }
        
        // Tagline fade in animation (more delayed)
        val taglineFadeIn = ObjectAnimator.ofFloat(binding.taglineTextView, "alpha", 0f, 1f).apply {
            duration = 600
            startDelay = 1000
            interpolator = AccelerateDecelerateInterpolator()
        }
        
        // Combine all animations
        val animatorSet = AnimatorSet().apply {
            playTogether(logoFadeIn, logoScaleX, logoScaleY, appNameFadeIn, taglineFadeIn)
        }
        
        animatorSet.start()
    }
    
    private fun navigateToMain() {
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            // Add smooth transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, SPLASH_DURATION)
    }
    
    override fun onBackPressed() {
        // Disable back button on splash screen
    }
}