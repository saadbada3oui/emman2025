package com.panotv.streaming.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.panotv.streaming.R
import com.panotv.streaming.data.model.Category
import com.panotv.streaming.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onCategoryClick: (Category) -> Unit
) : ListAdapter<Category, CategoryAdapter.CategoryViewHolder>(CategoryDiffCallback()) {
    
    private var selectedPosition = 0 // Default to first item (All)
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CategoryViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position), position == selectedPosition)
    }
    
    inner class CategoryViewHolder(
        private val binding: ItemCategoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(category: Category, isSelected: Boolean) {
            binding.categoryNameTextView.text = category.name
            
            // Update selection state
            val context = binding.root.context
            if (isSelected) {
                binding.categoryCard.setCardBackgroundColor(
                    context.getColor(R.color.accent_orange)
                )
                binding.categoryNameTextView.setTextColor(
                    context.getColor(R.color.white)
                )
            } else {
                binding.categoryCard.setCardBackgroundColor(
                    context.getColor(R.color.background_secondary)
                )
                binding.categoryNameTextView.setTextColor(
                    context.getColor(R.color.text_secondary)
                )
            }
            
            binding.root.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = adapterPosition
                
                // Notify changes for smooth animation
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                
                onCategoryClick(category)
            }
        }
    }
    
    private class CategoryDiffCallback : DiffUtil.ItemCallback<Category>() {
        override fun areItemsTheSame(oldItem: Category, newItem: Category): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Category, newItem: Category): Boolean {
            return oldItem == newItem
        }
    }
}