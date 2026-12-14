package com.devpro.sportzone.feature.customer.cart.presentation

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
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.core.ui.dialog.SuccessDialog
import com.devpro.sportzone.databinding.FragmentCartBinding
import com.devpro.sportzone.feature.customer.cart.presentation.adapter.CartAdapter
import com.devpro.sportzone.feature.customer.cart.presentation.viewmodel.CartViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels()
    
    private val cartAdapter by lazy {
        CartAdapter(
            onItemSelected = { viewModel.toggleSelection(it) },
            onQtyChanged = { id, qty -> viewModel.updateQuantity(id, qty) }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        binding.rvCartItems.adapter = cartAdapter
        
        binding.selectAllBar.setOnClickListener {
            val items = viewModel.cartItems.value
            val selectedCount = viewModel.selectedCount.value
            val isAllSelected = items.isNotEmpty() && items.size == selectedCount
            viewModel.toggleSelectAll(!isAllSelected)
        }

        binding.cbSelectAll.setOnClickListener {
            viewModel.toggleSelectAll(binding.cbSelectAll.isChecked)
        }

        binding.tvDelete.setOnClickListener {
            viewModel.deleteSelected()
        }

        binding.btnCheckout.setOnClickListener {
            if (viewModel.selectedCount.value > 0) {
                findNavController().navigate(R.id.action_cartFragment_to_checkoutFragment)
            } else {
                Toast.makeText(requireContext(), "Vui lòng chọn sản phẩm", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observe Cart Items
                launch {
                    viewModel.cartItems.collectLatest { items ->
                        val isEmpty = items.isEmpty()
                        binding.layoutEmpty.isVisible = isEmpty
                        binding.selectAllBar.isVisible = !isEmpty
                        binding.bottomBar.isVisible = !isEmpty
                        binding.rvCartItems.isVisible = !isEmpty
                        
                        if (!isEmpty) {
                            cartAdapter.submitList(items)
                            binding.tvSelectAllLabel.text = "Tất cả (${items.size} sản phẩm)"
                            
                            val selectedCount = items.count { it.isSelected }
                            binding.cbSelectAll.isChecked = items.isNotEmpty() && selectedCount == items.size
                        }
                    }
                }

                // Observe Total Price
                launch {
                    viewModel.totalPrice.collectLatest { total ->
                        binding.tvTotalPrice.text = PriceUtils.formatPrice(total)
                    }
                }

                // Observe Selected Count
                launch {
                    viewModel.selectedCount.collectLatest { count ->
                        binding.btnCheckout.text = "Mua hàng ($count)"
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
