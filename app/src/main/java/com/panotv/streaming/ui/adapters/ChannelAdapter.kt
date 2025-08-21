package com.panotv.streaming.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.panotv.streaming.R
import com.panotv.streaming.data.model.Channel
import com.panotv.streaming.databinding.ItemChannelBinding

class ChannelAdapter(
    private val onChannelClick: (Channel) -> Unit,
    private val onFavoriteClick: (Channel) -> Unit,
    private val isFavorite: (String) -> Boolean
) : ListAdapter<Channel, ChannelAdapter.ChannelViewHolder>(ChannelDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val binding = ItemChannelBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ChannelViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    inner class ChannelViewHolder(
        private val binding: ItemChannelBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(channel: Channel) {
            binding.channelNameTextView.text = channel.name
            binding.channelDescriptionTextView.text = channel.description
            
            // Load channel logo with Glide
            Glide.with(binding.channelLogoImageView.context)
                .load(channel.logoUrl)
                .placeholder(R.drawable.ic_logo)
                .error(R.drawable.ic_logo)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(binding.channelLogoImageView)
            
            // Update favorite icon
            updateFavoriteIcon(channel)
            
            // Set click listeners
            binding.root.setOnClickListener {
                onChannelClick(channel)
            }
            
            binding.favoriteButton.setOnClickListener {
                onFavoriteClick(channel)
            }
            
            // Add live indicator if channel is live
            binding.liveIndicator.visibility = if (channel.isLive) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
            
            // Set quality badge
            binding.qualityBadge.text = channel.quality
        }
        
        private fun updateFavoriteIcon(channel: Channel) {
            val context = binding.root.context
            if (isFavorite(channel.id)) {
                binding.favoriteButton.setImageDrawable(
                    context.getDrawable(R.drawable.ic_favorite_filled)
                )
                binding.favoriteButton.setColorFilter(
                    context.getColor(R.color.accent_orange)
                )
            } else {
                binding.favoriteButton.setImageDrawable(
                    context.getDrawable(R.drawable.ic_favorite_border)
                )
                binding.favoriteButton.setColorFilter(
                    context.getColor(R.color.medium_gray)
                )
            }
        }
    }
    
    private class ChannelDiffCallback : DiffUtil.ItemCallback<Channel>() {
        override fun areItemsTheSame(oldItem: Channel, newItem: Channel): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Channel, newItem: Channel): Boolean {
            return oldItem == newItem
        }
    }
}