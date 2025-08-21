package com.panotv.app.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.panotv.app.R
import com.panotv.app.data.model.Channel
import com.panotv.app.databinding.ItemChannelBinding

class ChannelAdapter(
    private val onChannelClick: (Channel) -> Unit,
    private val onFavoriteClick: (Channel) -> Unit
) : ListAdapter<Channel, ChannelAdapter.ChannelViewHolder>(ChannelDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val binding = ItemChannelBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChannelViewHolder(binding, onChannelClick, onFavoriteClick)
    }
    
    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class ChannelViewHolder(
        private val binding: ItemChannelBinding,
        private val onChannelClick: (Channel) -> Unit,
        private val onFavoriteClick: (Channel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(channel: Channel) {
            binding.channelName.text = channel.getDisplayName()
            binding.channelCategory.text = channel.getCategoryDisplayName()
            
            // Load channel logo
            Glide.with(binding.root.context)
                .load(channel.logoUrl)
                .placeholder(R.drawable.ic_channel_placeholder)
                .error(R.drawable.ic_channel_placeholder)
                .into(binding.channelLogo)
            
            // Set favorite status
            binding.favoriteButton.setImageResource(
                if (channel.isFavorite) R.drawable.ic_favorite_filled
                else R.drawable.ic_favorite_border
            )
            
            // Set HD badge if applicable
            binding.hdBadge.visibility = if (channel.isHd) android.view.View.VISIBLE else android.view.View.GONE
            
            // Set click listeners
            binding.root.setOnClickListener {
                onChannelClick(channel)
            }
            
            binding.favoriteButton.setOnClickListener {
                onFavoriteClick(channel)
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