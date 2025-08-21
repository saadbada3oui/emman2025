package com.panotv.app.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.panotv.app.R
import com.panotv.app.databinding.ActivitySplashBinding
import com.panotv.app.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySplashBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupAnimations()
        startSplashTimer()
    }
    
    private fun setupAnimations() {
        // Logo fade-in animation
        val fadeInAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.logoImage.startAnimation(fadeInAnimation)
        
        // App name slide-up animation
        val slideUpAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        slideUpAnimation.startOffset = 300
        binding.appNameText.startAnimation(slideUpAnimation)
        
        // Tagline fade-in animation
        val taglineAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        taglineAnimation.startOffset = 600
        binding.taglineText.startAnimation(taglineAnimation)
    }
    
    private fun startSplashTimer() {
        lifecycleScope.launch {
            delay(2500) // Show splash for 2.5 seconds
            navigateToMain()
        }
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
}