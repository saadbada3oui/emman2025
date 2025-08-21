package com.panotv.app.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.panotv.app.R
import com.panotv.app.databinding.ActivityMainBinding
import com.panotv.app.ui.home.HomeFragment
import com.panotv.app.ui.favorites.FavoritesFragment
import com.panotv.app.ui.settings.SettingsFragment

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var viewPagerAdapter: MainViewPagerAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupViewModel()
        setupViewPager()
        setupBottomNavigation()
        setupNavigationListener()
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
    }
    
    private fun setupViewPager() {
        viewPagerAdapter = MainViewPagerAdapter(this)
        viewPagerAdapter.addFragment(HomeFragment(), getString(R.string.nav_home))
        viewPagerAdapter.addFragment(FavoritesFragment(), getString(R.string.nav_favorites))
        viewPagerAdapter.addFragment(SettingsFragment(), getString(R.string.nav_settings))
        
        binding.viewPager.adapter = viewPagerAdapter
        binding.viewPager.isUserInputEnabled = false // Disable swipe
    }
    
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    binding.viewPager.currentItem = 0
                    true
                }
                R.id.nav_favorites -> {
                    binding.viewPager.currentItem = 1
                    true
                }
                R.id.nav_settings -> {
                    binding.viewPager.currentItem = 2
                    true
                }
                else -> false
            }
        }
    }
    
    private fun setupNavigationListener() {
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                when (position) {
                    0 -> binding.bottomNavigation.selectedItemId = R.id.nav_home
                    1 -> binding.bottomNavigation.selectedItemId = R.id.nav_favorites
                    2 -> binding.bottomNavigation.selectedItemId = R.id.nav_settings
                }
            }
        })
    }
    
    override fun onBackPressed() {
        if (binding.viewPager.currentItem != 0) {
            binding.viewPager.currentItem = 0
        } else {
            super.onBackPressed()
        }
    }
}