package com.devpro.sportzone.feature.customer.product.presentation.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sportzone.R
import com.devpro.sportzone.databinding.FragmentCategoryProductsBinding
import com.devpro.sportzone.feature.customer.home.presentation.adapter.CategoryChipAdapter
import com.devpro.sportzone.feature.customer.home.presentation.adapter.ProductRecommendAdapter
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@AndroidEntryPoint
class CategoryProductsFragment : Fragment() {

    private var _binding: FragmentCategoryProductsBinding? = null
    private val binding get() = _binding!!

    private val categories = listOf("Bóng đá", "Cầu lông", "Bóng rổ")
    private lateinit var currentCategory: String

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        currentCategory = arguments?.getString("categoryName") ?: categories[0]
        
        setupUI()
        fetchProducts(currentCategory)
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        binding.ivCart.setOnClickListener { findNavController().navigate(R.id.cartFragment) }

        // Hiển thị danh mục dạng chip ngang
        binding.rvCategories.adapter = CategoryChipAdapter(categories, currentCategory) { category ->
            currentCategory = category
            fetchProducts(category)
        }
        binding.rvCategories.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        
        // Thiết lập Grid 2 cột cho sản phẩm
        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
    }

    private fun fetchProducts(categoryName: String) {
        lifecycleScope.launch {
            _binding?.progressBar?.isVisible = true
            try {
                // Lọc sản phẩm theo category được truyền sang
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("products")
                    .whereEqualTo("category", categoryName)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val products = snapshot.documents.map { doc ->
                    Product(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        price = doc.getDouble("price") ?: 0.0,
                        description = doc.getString("description") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        category = doc.getString("category") ?: "",
                        rating = doc.getDouble("rating") ?: 0.0,
                        stock = doc.getLong("stock")?.toInt() ?: 0,
                        discount = doc.getLong("discount")?.toInt() ?: 0,
                        soldCount = doc.getLong("soldCount")?.toInt() ?: 0,
                        sizes = doc.getString("sizes") ?: "",
                        colors = doc.getString("colors") ?: ""
                    )
                }

                // Cập nhật giao diện an toàn
                if (isAdded && _binding != null) {
                    binding.rvProducts.adapter = ProductRecommendAdapter(products) { product ->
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
                        findNavController().navigate(R.id.action_categoryProductsFragment_to_productDetailFragment, bundle)
                    }

                    if (products.isEmpty()) {
                        Toast.makeText(requireContext(), "Chưa có sản phẩm nào cho mục này", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                if (isAdded) {
                    Toast.makeText(requireContext(), "Lỗi tải dữ liệu: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } finally {
                _binding?.progressBar?.isVisible = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
