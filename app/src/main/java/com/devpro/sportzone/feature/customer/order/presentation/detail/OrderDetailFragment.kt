package com.devpro.sportzone.feature.customer.order.presentation.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.R
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.ui.dialog.ConfirmDialog
import com.devpro.sportzone.core.ui.dialog.SuccessDialog
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.FragmentOrderDetailBinding
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.devpro.sportzone.feature.customer.checkout.presentation.CheckoutProductAdapter
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class OrderDetailFragment : Fragment() {

    private var _binding: FragmentOrderDetailBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: OrderDetailViewModel by viewModels()
    private var currentOrder: Order? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val orderJson = arguments?.getString("orderJson")
        if (orderJson != null) {
            currentOrder = Gson().fromJson(orderJson, Order::class.java)
            currentOrder?.let { setupUI(it) }
        }

        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        
        binding.btnCancelOrder.setOnClickListener {
            currentOrder?.let { order ->
                showCancelConfirmation(order)
            }
        }
        
        observeViewModel()
    }

    private fun setupUI(order: Order) {
        with(binding) {
            tvStatusDetail.text = order.status
            if (order.status == "Đã từ chối" && order.rejectionReason.isNotEmpty()) {
                tvRejectionReasonDetail.visibility = View.VISIBLE
                tvRejectionReasonDetail.text = "Lý do từ chối: ${order.rejectionReason}"
            } else {
                tvRejectionReasonDetail.visibility = View.GONE
            }

            // Đổi màu trạng thái
            tvStatusDetail.setTextColor(when(order.status) {
                "Đã xác nhận" -> android.graphics.Color.parseColor("#4CAF50")
                "Đã từ chối" -> android.graphics.Color.parseColor("#F44336")
                else -> android.graphics.Color.parseColor("#FB8C00")
            })

            tvOrderId.text = "#${order.orderId.takeLast(8).uppercase()}"
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            tvOrderTime.text = sdf.format(Date(order.createdAt))
            
            tvCustomerName.text = order.customerName
            tvAddress.text = order.address
            
            rvOrderProducts.adapter = CheckoutProductAdapter(order.items)
            
            tvSubtotal.text = PriceUtils.formatPrice(order.subtotal)
            tvShipPrice.text = PriceUtils.formatPrice(order.shipPrice)
            tvDiscount.text = "- ${PriceUtils.formatPrice(order.shipDiscount + order.voucherDiscount)}"
            tvTotalAmount.text = PriceUtils.formatPrice(order.totalAmount)
            
            tvPaymentMethod.text = "Thanh toán qua ${order.paymentMethod}"

            btnCancelOrder.visibility = if (order.status == "Chờ xác nhận") View.VISIBLE else View.GONE
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.cancelState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.btnCancelOrder.isEnabled = false
                        }
                        is Resource.Success -> {
                            SuccessDialog(
                                requireContext(),
                                "Thành công",
                                "Đơn hàng của bạn đã được hủy!"
                            ) {
                                findNavController().popBackStack()
                            }.show()
                        }
                        is Resource.Error -> {
                            binding.btnCancelOrder.isEnabled = true
                            Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun showCancelConfirmation(order: Order) {
        ConfirmDialog(
            requireContext(),
            "Hủy đơn hàng",
            "Bạn có chắc chắn muốn hủy đơn hàng này không?",
            onConfirm = {
                viewModel.cancelOrder(order.orderId)
            }
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
