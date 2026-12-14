package com.devpro.sportzone.feature.customer.home.presentation.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.devpro.sportzone.R
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.ItemProductRecommendBinding
import com.devpro.sportzone.feature.customer.product.domain.model.Product

class ProductRecommendAdapter(
    private val products: List<Product>,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductRecommendAdapter.ProductViewHolder>() {

    class ProductViewHolder(val binding: ItemProductRecommendBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductRecommendBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        with(holder.binding) {
            tvName.text = product.name
            ivProduct.load(product.imageUrl) {
                placeholder(R.drawable.img_placeholder)
                error(R.drawable.img_placeholder)
            }
            
            if (product.discount > 0) {
                // Có giảm giá
                tvDiscountTag.visibility = View.VISIBLE
                tvDiscountTag.text = "-${product.discount}%"
                
                tvOriginalPrice.visibility = View.VISIBLE
                tvOriginalPrice.text = PriceUtils.formatPrice(product.price)
                tvOriginalPrice.paintFlags = tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                
                val discountedPrice = product.price * (1 - product.discount / 100.0)
                tvPrice.text = PriceUtils.formatPrice(discountedPrice)
            } else {
                // Không giảm giá
                tvDiscountTag.visibility = View.GONE
                tvOriginalPrice.visibility = View.GONE
                tvPrice.text = PriceUtils.formatPrice(product.price)
            }
            
            if (product.soldCount > 0) {
                tvSales.visibility = View.VISIBLE
                tvSales.text = "Đã bán ${product.soldCount}"
            } else {
                tvSales.visibility = View.GONE
            }
            
            holder.itemView.setOnClickListener {
                onProductClick(product)
            }
        }
    }

    override fun getItemCount(): Int = products.size
}
