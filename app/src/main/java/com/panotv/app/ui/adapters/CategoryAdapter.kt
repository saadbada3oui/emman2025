package com.panotv.app.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.panotv.app.data.model.Category
import com.panotv.app.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onCategoryClick: (Category) -> Unit
) : ListAdapter<Category, CategoryAdapter.CategoryViewHolder>(CategoryDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding, onCategoryClick)
    }
    
    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class CategoryViewHolder(
        private val binding: ItemCategoryBinding,
        private val onCategoryClick: (Category) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(category: Category) {
            binding.categoryName.text = category.getLocalizedDisplayName()
            
            // Set category color if available
            category.color?.let { color ->
                try {
                    val colorInt = android.graphics.Color.parseColor(color)
                    binding.categoryChip.chipBackgroundColor = 
                        android.content.res.ColorStateList.valueOf(colorInt)
                } catch (e: Exception) {
                    // Use default color if parsing fails
                    binding.categoryChip.chipBackgroundColor = 
                        android.content.res.ColorStateList.valueOf(
                            binding.root.context.getColor(com.panotv.app.R.color.accent)
                        )
                }
            }
            
            binding.root.setOnClickListener {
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