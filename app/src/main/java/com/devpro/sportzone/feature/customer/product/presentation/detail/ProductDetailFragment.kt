package com.devpro.sportzone.feature.customer.product.presentation.detail

import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import coil.load
import kotlinx.coroutines.launch
import com.devpro.sportzone.R
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.FragmentProductDetailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProductDetailFragment : Fragment() {

    private var _binding: FragmentProductDetailBinding? = null
    private val productBinding get() = _binding!!

    private val viewModel: ProductDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return productBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val productId = arguments?.getString("productId") ?: ""
        val productName = arguments?.getString("productName") ?: "Sản phẩm"
        val productPrice = arguments?.getFloat("productPrice")?.toDouble() ?: 0.0
        val productDiscount = arguments?.getInt("productDiscount") ?: 0
        val productImage = arguments?.getString("productImage") ?: ""
        val productDesc = arguments?.getString("productDesc") ?: "Đang cập nhật..."
        val productSizes = arguments?.getString("productSizes") ?: ""
        val productColors = arguments?.getString("productColors") ?: ""

        with(productBinding) {
            tvProductName.text = productName
            tvDescription.text = productDesc
            tvSizes.text = if (productSizes.isNotEmpty()) "Kích thước: $productSizes" else "Kích thước: Mặc định"
            tvColors.text = if (productColors.isNotEmpty()) "Màu sắc: $productColors" else "Màu sắc: Mặc định"

            ivProductMain.load(productImage) {
                placeholder(R.drawable.img_placeholder)
                error(R.drawable.img_placeholder)
            }

            if (productDiscount > 0) {
                tvDiscountTag.visibility = View.VISIBLE
                tvDiscountTag.text = "-${productDiscount}%"
                
                tvOriginalPrice.visibility = View.VISIBLE
                tvOriginalPrice.text = PriceUtils.formatPrice(productPrice)
                tvOriginalPrice.paintFlags = tvOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                
                val discountedPrice = productPrice * (1 - productDiscount / 100.0)
                tvPrice.text = PriceUtils.formatPrice(discountedPrice)
            } else {
                tvDiscountTag.visibility = View.GONE
                tvOriginalPrice.visibility = View.GONE
                tvPrice.text = PriceUtils.formatPrice(productPrice)
            }

            ivBack.setOnClickListener {
                findNavController().popBackStack()
            }

            ivCart.setOnClickListener {
                findNavController().navigate(R.id.cartFragment)
            }

            btnAddToCart.setOnClickListener {
                viewLifecycleOwner.lifecycleScope.launch {
                    val finalPrice = if (productDiscount > 0) productPrice * (1 - productDiscount / 100.0) else productPrice
                    viewModel.addToCart(
                        id = productId,
                        name = productName,
                        price = finalPrice
                    )
                    Toast.makeText(requireContext(), "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show()
                }
            }

            btnBuyNow.setOnClickListener {
                val finalPrice = if (productDiscount > 0) productPrice * (1 - productDiscount / 100.0) else productPrice
                val bundle = Bundle().apply {
                    putString("buyNowProductId", productId)
                    putString("buyNowProductName", productName)
                    putFloat("buyNowProductPrice", finalPrice.toFloat())
                    putString("buyNowProductImage", productImage)
                    putString("buyNowProductVariant", "Size: ${productSizes.ifEmpty { "Mặc định" }} | Màu: ${productColors.ifEmpty { "Mặc định" }}")
                }
                findNavController().navigate(R.id.action_productDetailFragment_to_checkoutFragment, bundle)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
