package com.devpro.sportzone.feature.admin.order.presentation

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.ui.dialog.ConfirmDialog
import com.devpro.sportzone.feature.admin.order.presentation.dialog.RejectOrderDialog
import com.devpro.sportzone.databinding.FragmentAdminOrderListBinding
import com.devpro.sportzone.feature.admin.order.presentation.adapter.AdminOrderAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AdminOrderListFragment : Fragment() {

    private var _binding: FragmentAdminOrderListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminOrderViewModel by viewModels()
    private lateinit var adapter: AdminOrderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminOrderListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        adapter = AdminOrderAdapter(
            onConfirmClick = { order ->
                showConfirmDialog(order.orderId)
            },
            onRejectClick = { order ->
                showRejectDialog(order.orderId)
            }
        )

        binding.rvOrders.adapter = adapter
        binding.rvOrders.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun showConfirmDialog(orderId: String) {
        ConfirmDialog(
            requireContext(),
            "Xác nhận đơn hàng",
            "Bạn có chắc chắn muốn xác nhận đơn hàng này?",
            onConfirm = {
                viewModel.confirmOrder(orderId)
            }
        ).show()
    }

    private fun showRejectDialog(orderId: String) {
        RejectOrderDialog(requireContext()) { reason ->
            viewModel.rejectOrder(orderId, reason)
        }.show()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.ordersState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.progressBar.isVisible = true
                            }
                            is Resource.Success -> {
                                binding.progressBar.isVisible = false
                                val orders = resource.data ?: emptyList()
                                adapter.submitList(orders)
                                binding.tvEmpty.isVisible = orders.isEmpty()
                            }
                            is Resource.Error -> {
                                binding.progressBar.isVisible = false
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                
                launch {
                    viewModel.updateState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Loading -> binding.progressBar.isVisible = true
                            is Resource.Success -> {
                                binding.progressBar.isVisible = false
                                Toast.makeText(requireContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Error -> {
                                binding.progressBar.isVisible = false
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                            }
                            null -> {}
                        }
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
