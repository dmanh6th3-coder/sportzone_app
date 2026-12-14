package com.devpro.sportzone.feature.customer.checkout.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.devpro.sportzone.R
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.ItemCheckoutProductBinding
import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem

class CheckoutProductAdapter(
    private val items: List<CartItem>
) : RecyclerView.Adapter<CheckoutProductAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCheckoutProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCheckoutProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvName.text = item.name
            tvPrice.text = PriceUtils.formatPrice(item.price)
            tvQuantity.text = "x${item.quantity}"
            tvVariant.text = item.variantInfo
            ivProduct.load(item.imageUrl) {
                placeholder(R.drawable.img_placeholder)
                error(R.drawable.img_placeholder)
            }
        }
    }

    override fun getItemCount() = items.size
}
