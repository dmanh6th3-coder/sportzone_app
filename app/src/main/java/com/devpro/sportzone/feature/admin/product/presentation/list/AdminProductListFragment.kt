package com.devpro.sportzone.feature.admin.product.presentation.list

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
import com.devpro.sportzone.R
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.ui.dialog.ConfirmDialog
import com.devpro.sportzone.databinding.FragmentAdminProductListBinding
import com.devpro.sportzone.feature.admin.product.presentation.AdminProductViewModel
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AdminProductListFragment : Fragment() {

    private var _binding: FragmentAdminProductListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminProductViewModel by viewModels()

    private val productAdapter by lazy {
        AdminProductAdapter(
            onEditClick = { product ->
                val bundle = Bundle().apply {
                    putString("productId", product.id)
                    putString("productName", product.name)
                    putFloat("productPrice", product.price.toFloat())
                    putString("productImage", product.imageUrl)
                    putString("productCategory", product.category)
                    putString("productDesc", product.description)
                    putInt("productDiscount", product.discount)
                    putString("productSizes", product.sizes)
                    putString("productColors", product.colors)
                }
                findNavController().navigate(R.id.action_adminProductListFragment_to_adminAddProductFragment, bundle)
            },
            onDeleteClick = { product ->
                showDeleteConfirm(product)
            }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        binding.rvProducts.adapter = productAdapter
        
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_adminProductListFragment_to_adminAddProductFragment)
        }
        
        binding.btnAddManual.setOnClickListener {
            findNavController().navigate(R.id.action_adminProductListFragment_to_adminAddProductFragment)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observe product list
                launch {
                    viewModel.productsState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.progressBar.isVisible = true
                            }
                            is Resource.Success -> {
                                binding.progressBar.isVisible = false
                                val products = resource.data ?: emptyList()
                                productAdapter.submitList(products)
                                checkEmptyState(products.isEmpty())
                            }
                            is Resource.Error -> {
                                binding.progressBar.isVisible = false
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                // Observe delete state
                launch {
                    viewModel.deleteState.collectLatest { resource ->
                        if (resource is Resource.Success) {
                            Toast.makeText(requireContext(), "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                        } else if (resource is Resource.Error) {
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun checkEmptyState(isEmpty: Boolean) {
        binding.layoutEmpty.isVisible = isEmpty
        binding.rvProducts.isVisible = !isEmpty
    }

    private fun showDeleteConfirm(product: Product) {
        ConfirmDialog(
            requireContext(),
            "Xác nhận xóa",
            "Bạn có chắc muốn xóa sản phẩm ${product.name}?",
            onConfirm = {
                viewModel.deleteProduct(product.id)
            }
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
