package com.panotv.streaming.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.panotv.streaming.R
import com.panotv.streaming.data.local.PreferencesManager
import com.panotv.streaming.data.model.Channel
import com.panotv.streaming.data.repository.FavoritesRepository
import com.panotv.streaming.databinding.FragmentFavoritesBinding
import com.panotv.streaming.ui.adapters.ChannelAdapter
import com.panotv.streaming.ui.player.VideoPlayerActivity

class FavoritesFragment : Fragment() {
    
    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: FavoritesViewModel
    private lateinit var channelAdapter: ChannelAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupSwipeToDelete()
        
        // Load favorites
        viewModel.loadFavorites()
    }
    
    private fun setupViewModel() {
        val preferencesManager = PreferencesManager(requireContext())
        val favoritesRepository = FavoritesRepository(preferencesManager)
        
        val factory = FavoritesViewModelFactory(favoritesRepository)
        viewModel = ViewModelProvider(this, factory)[FavoritesViewModel::class.java]
    }
    
    private fun setupRecyclerView() {
        channelAdapter = ChannelAdapter(
            onChannelClick = { channel ->
                openVideoPlayer(channel)
            },
            onFavoriteClick = { channel ->
                viewModel.removeFromFavorites(channel.id)
            },
            isFavorite = { true } // All items in favorites are favorite by definition
        )
        
        binding.favoritesRecyclerView.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = channelAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun setupObservers() {
        viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            channelAdapter.submitList(favorites)
            
            // Show/hide empty state
            if (favorites.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.favoritesRecyclerView.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.favoritesRecyclerView.visibility = View.VISIBLE
            }
        }
        
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
        
        viewModel.removeResult.observe(viewLifecycleOwner) { channelName ->
            if (channelName.isNotEmpty()) {
                Toast.makeText(
                    context, 
                    "$channelName ${getString(R.string.removed_from_favorites)}", 
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false
            
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val channel = channelAdapter.currentList[position]
                viewModel.removeFromFavorites(channel.id)
            }
        })
        
        itemTouchHelper.attachToRecyclerView(binding.favoritesRecyclerView)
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