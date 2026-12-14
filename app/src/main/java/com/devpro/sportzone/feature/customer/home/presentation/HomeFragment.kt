package com.devpro.sportzone.feature.customer.home.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sportzone.R
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.databinding.FragmentHomeBinding
import com.devpro.sportzone.feature.customer.home.presentation.adapter.Category
import com.devpro.sportzone.feature.customer.home.presentation.adapter.CategoryAdapter
import com.devpro.sportzone.feature.customer.home.presentation.adapter.ProductRecommendAdapter
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private var currentCategory: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCategories()
        observeViewModel()

        binding.ivCart.setOnClickListener {
            findNavController().navigate(R.id.cartFragment)
        }

        binding.searchContainer.setOnClickListener {
            findNavController().navigate(R.id.productSearchFragment)
        }
    }

    private fun setupCategories() {
        val categories = listOf(
            Category("Bóng đá", R.drawable.ic_football),
            Category("Cầu lông", R.drawable.ic_badminton_racket),
            Category("Bóng rổ", R.drawable.ic_basketball)
        )
        binding.rvCategories.adapter = CategoryAdapter(categories) { category ->
            // Chuyển sang màn hình phân loại chi tiết
            val bundle = Bundle().apply {
                putString("categoryName", category.name)
            }
            findNavController().navigate(R.id.action_homeFragment_to_categoryProductsFragment, bundle)
        }
        binding.rvCategories.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.productsState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.progressBar.isVisible = true
                            }
                            is Resource.Success -> {
                                binding.progressBar.isVisible = false
                                updateProductList(resource.data ?: emptyList())
                            }
                            is Resource.Error -> {
                                binding.progressBar.isVisible = false
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                launch {
                    viewModel.bannerUrl.collectLatest { imageUrl ->
                        if (isAdded && _binding != null && !imageUrl.isNullOrEmpty()) {
                            com.bumptech.glide.Glide.with(this@HomeFragment)
                                .load(imageUrl)
                                .placeholder(R.drawable.img_banner_sale)
                                .into(binding.ivBanner)
                        }
                    }
                }
            }
        }
    }

    private fun updateProductList(products: List<Product>) {
        binding.rvRecommend.adapter = ProductRecommendAdapter(products) { product ->
            val bundle = Bundle().apply {
                putString("productId", product.id)
                putString("productName", product.name)
                putFloat("productPrice", product.price.toFloat())
                putInt("productDiscount", product.discount)
                putString("productImage", product.imageUrl)
                putString("productDesc", product.description)
                putString("productSizes", product.sizes)
                putString("productColors", product.colors)
            }
            findNavController().navigate(R.id.action_homeFragment_to_productDetailFragment, bundle)
        }
        binding.rvRecommend.layoutManager = GridLayoutManager(requireContext(), 2)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
