package com.devpro.sportzone.feature.customer.home.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sportzone.databinding.ItemFlashSaleBinding
import com.devpro.sportzone.feature.customer.product.domain.model.Product

class FlashSaleAdapter(
    private val products: List<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<FlashSaleAdapter.FlashSaleViewHolder>() {

    class FlashSaleViewHolder(val binding: ItemFlashSaleBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlashSaleViewHolder {
        val binding = ItemFlashSaleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FlashSaleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FlashSaleViewHolder, position: Int) {
        val product = products[position]
        holder.binding.tvPrice.text = "₫${String.format("%,.0f", product.price)}"
        holder.binding.tvDiscount.text = "-${(10..50).random()}%"
        
        holder.itemView.setOnClickListener {
            onProductClick(product)
        }
    }

    override fun getItemCount(): Int = products.size
}
