package com.devpro.sportzone.feature.customer.home.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sportzone.databinding.ItemCategoryChipBinding

class CategoryChipAdapter(
    private val categories: List<String>,
    private var selectedCategory: String,
    private val onCategoryClick: (String) -> Unit
) : RecyclerView.Adapter<CategoryChipAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCategoryChipBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryChipBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = categories[position]
        holder.binding.tvCategoryName.text = category
        holder.binding.tvCategoryName.isSelected = (category == selectedCategory)

        holder.itemView.setOnClickListener {
            if (selectedCategory != category) {
                val oldIndex = categories.indexOf(selectedCategory)
                selectedCategory = category
                notifyItemChanged(oldIndex)
                notifyItemChanged(position)
                onCategoryClick(category)
            }
        }
    }

    override fun getItemCount() = categories.size
}
