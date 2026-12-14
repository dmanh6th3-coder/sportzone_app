package com.devpro.sportzone.feature.customer.notification.presentation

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
import com.devpro.sportzone.R
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.databinding.FragmentNotificationsBinding
import com.devpro.sportzone.feature.customer.notification.presentation.adapter.NotificationAdapter
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NotificationsViewModel by viewModels()
    private lateinit var adapter: NotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        adapter = NotificationAdapter { notification ->
            viewModel.markAsRead(notification.id)
            if (notification.type == "order" && notification.relatedId.isNotEmpty()) {
                navigateToOrderDetail(notification.relatedId)
            }
        }
        binding.rvNotifications.adapter = adapter
        binding.rvNotifications.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun navigateToOrderDetail(orderId: String) {
        lifecycleScope.launch {
            binding.progressBar.isVisible = true
            val order = viewModel.getOrderById(orderId)
            binding.progressBar.isVisible = false
            
            if (order != null) {
                val bundle = Bundle().apply {
                    putString("orderJson", Gson().toJson(order))
                }
                findNavController().navigate(R.id.action_notificationsFragment_to_orderDetailFragment, bundle)
            } else {
                Toast.makeText(requireContext(), "Không thể tải chi tiết đơn hàng", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.notificationsState.collectLatest { resource ->
                    when (resource) {
                        is Resource.Loading -> binding.progressBar.isVisible = true
                        is Resource.Success -> {
                            binding.progressBar.isVisible = false
                            val list = resource.data ?: emptyList()
                            adapter.submitList(list)
                            binding.tvEmpty.isVisible = list.isEmpty()
                        }
                        is Resource.Error -> {
                            binding.progressBar.isVisible = false
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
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
