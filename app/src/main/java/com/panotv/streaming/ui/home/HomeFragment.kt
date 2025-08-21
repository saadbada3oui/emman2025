package com.panotv.streaming.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.panotv.streaming.R
import com.panotv.streaming.data.local.PreferencesManager
import com.panotv.streaming.data.model.Channel
import com.panotv.streaming.data.model.Category
import com.panotv.streaming.data.repository.ChannelRepository
import com.panotv.streaming.data.repository.FavoritesRepository
import com.panotv.streaming.databinding.FragmentHomeBinding
import com.panotv.streaming.ui.adapters.CategoryAdapter
import com.panotv.streaming.ui.adapters.ChannelAdapter
import com.panotv.streaming.ui.player.VideoPlayerActivity

class HomeFragment : Fragment() {
    
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: HomeViewModel
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var channelAdapter: ChannelAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupRecyclerViews()
        setupObservers()
        setupSwipeRefresh()
        setupSearchView()
        
        // Load initial data
        viewModel.loadChannels()
    }
    
    private fun setupViewModel() {
        val preferencesManager = PreferencesManager(requireContext())
        val channelRepository = ChannelRepository(requireContext())
        val favoritesRepository = FavoritesRepository(preferencesManager)
        
        val factory = HomeViewModelFactory(channelRepository, favoritesRepository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }
    
    private fun setupRecyclerViews() {
        // Categories RecyclerView
        categoryAdapter = CategoryAdapter { category ->
            viewModel.selectCategory(category.id)
        }
        
        binding.categoriesRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = categoryAdapter
            setHasFixedSize(true)
        }
        
        // Channels RecyclerView
        channelAdapter = ChannelAdapter(
            onChannelClick = { channel ->
                openVideoPlayer(channel)
            },
            onFavoriteClick = { channel ->
                viewModel.toggleFavorite(channel)
            },
            isFavorite = { channelId ->
                viewModel.isFavorite(channelId)
            }
        )
        
        binding.channelsRecyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = channelAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun setupObservers() {
        viewModel.categories.observe(viewLifecycleOwner) { categories ->
            categoryAdapter.submitList(categories)
        }
        
        viewModel.channels.observe(viewLifecycleOwner) { channels ->
            channelAdapter.submitList(channels)
        }
        
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.swipeRefreshLayout.isRefreshing = isLoading
            binding.progressBar.visibility = if (isLoading && channelAdapter.itemCount == 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
        
        viewModel.favoriteToggleResult.observe(viewLifecycleOwner) { result ->
            val message = if (result.second) {
                getString(R.string.added_to_favorites)
            } else {
                getString(R.string.removed_from_favorites)
            }
            Toast.makeText(context, "${result.first.name} $message", Toast.LENGTH_SHORT).show()
            
            // Refresh the adapter to update favorite icons
            channelAdapter.notifyDataSetChanged()
        }
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshChannels()
        }
        
        binding.swipeRefreshLayout.setColorSchemeResources(
            R.color.accent_orange,
            R.color.accent_orange_dark,
            R.color.accent_orange_light
        )
    }
    
    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.searchChannels(it) }
                return true
            }
            
            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    viewModel.clearSearch()
                } else if (newText.length >= 2) {
                    viewModel.searchChannels(newText)
                }
                return true
            }
        })
    }
    
    private fun openVideoPlayer(channel: Channel) {
        val intent = Intent(requireContext(), VideoPlayerActivity::class.java).apply {
            putExtra(VideoPlayerActivity.EXTRA_CHANNEL, channel)
        }
        startActivity(intent)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}