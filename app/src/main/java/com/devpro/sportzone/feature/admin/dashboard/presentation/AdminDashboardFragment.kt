package com.devpro.sportzone.feature.admin.dashboard.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.R
import com.devpro.sportzone.core.datastore.TokenManager
import com.devpro.sportzone.databinding.FragmentAdminDashboardBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AdminDashboardFragment : Fragment() {

    @Inject
    lateinit var tokenManager: TokenManager

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeOrdersBadge()
    }

    private fun observeOrdersBadge() {
        FirebaseFirestore.getInstance().collection("orders")
            .whereEqualTo("status", "Chờ xác nhận")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val count = snapshot?.size() ?: 0
                if (_binding != null) {
                    if (count > 0) {
                        binding.tvOrderBadge.isVisible = true
                        binding.tvOrderBadge.text = if (count > 99) "99+" else count.toString()
                    } else {
                        binding.tvOrderBadge.isVisible = false
                    }
                }
            }
    }

    private fun setupListeners() {
        binding.cardManageProducts.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_adminProductListFragment)
        }

        binding.cardManageOrders.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_adminOrderListFragment)
        }

        binding.cardRevenue.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_adminRevenueFragment)
        }

        binding.cardManageBanner.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_adminBannerFragment)
        }

        binding.cardManageUsers.setOnClickListener {
            findNavController().navigate(R.id.adminUserListFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
