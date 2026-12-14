package com.devpro.sportzone.feature.customer.checkout.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.R
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.payment.zalopay.ZaloPayManager
import com.devpro.sportzone.core.ui.dialog.EditAddressDialog
import com.devpro.sportzone.core.ui.dialog.SuccessDialog
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.FragmentCheckoutBinding
import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem
import com.devpro.sportzone.feature.customer.cart.presentation.viewmodel.CartViewModel
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import vn.zalopay.sdk.ZaloPayError
import vn.zalopay.sdk.listeners.PayOrderListener
import javax.inject.Inject

@AndroidEntryPoint
class CheckoutFragment : Fragment() {

    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!

    private val cartViewModel: CartViewModel by viewModels()
    private val checkoutViewModel: CheckoutViewModel by viewModels()
    
    @Inject
    lateinit var zaloPayManager: ZaloPayManager
    
    private var currentSubtotal = 0.0
    private var currentShipPrice = 35000.0
    private var currentShipDiscount = 0.0
    private var currentVoucherDiscount = 0.0
    private var selectedPaymentMethod = "Thanh toán khi nhận hàng (COD)"
    private var checkoutItems = mutableListOf<CartItem>()

    private var currentName = ""
    private var currentPhone = ""
    private var currentAddress = ""

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions.values.any { it }) {
                showEditAddressDialog()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.checkout_location_permission_denied),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeCheckoutState()
        
        val buyNowId = arguments?.getString("buyNowProductId")
        if (buyNowId != null) {
            setupBuyNowMode()
        } else {
            observeCartViewModel()
        }
    }

    override fun onStart() {
        super.onStart()
        checkoutViewModel.loadUserProfile()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        binding.rbExpress.isChecked = true
        binding.rbCod.isChecked = true 
        
        binding.rgDelivery.setOnCheckedChangeListener { _, checkedId ->
            currentShipPrice = if (checkedId == binding.rbExpress.id) 35000.0 else 15000.0
            updateTotalPrices()
        }

        binding.rgPayment.setOnCheckedChangeListener { _, checkedId ->
            selectedPaymentMethod = when (checkedId) {
                binding.rbZaloPay.id -> "ZaloPay"
                else -> "Thanh toán khi nhận hàng (COD)"
            }
        }

        binding.cardVoucher.setOnClickListener {
            VoucherDialog(requireContext(), currentSubtotal) { voucher ->
                if (voucher != null) {
                    if (voucher.isShippingVoucher) {
                        currentShipDiscount = voucher.discountAmount
                        currentVoucherDiscount = 0.0
                        binding.tvAppliedVoucher.text = getString(
                            R.string.checkout_shipping_voucher,
                            PriceUtils.formatPrice(voucher.discountAmount)
                        )
                    } else {
                        currentVoucherDiscount = voucher.discountAmount
                        currentShipDiscount = 0.0
                        binding.tvAppliedVoucher.text = getString(
                            R.string.checkout_order_voucher,
                            PriceUtils.formatPrice(voucher.discountAmount)
                        )
                    }
                } else {
                    currentShipDiscount = 0.0
                    currentVoucherDiscount = 0.0
                    binding.tvAppliedVoucher.text = getString(R.string.checkout_choose_voucher)
                }
                updateTotalPrices()
            }.show()
        }

        binding.tvEditAddress.setOnClickListener { showEditAddressDialog() }
        binding.tvAddress.setOnClickListener { showEditAddressDialog() }

        binding.btnPlaceOrder.setOnClickListener {
            if (currentAddress.isBlank() ||
                binding.tvAddress.text.toString().trim() == getString(R.string.checkout_address_not_updated)
            ) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.checkout_address_required),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (selectedPaymentMethod == "ZaloPay") {
                payViaZaloPay()
            } else {
                saveOrderToDb()
            }
        }
    }

    private fun updateAddressUI() {
        val userInfoText = buildString {
            if (currentName.isNotEmpty()) append(currentName)
            if (currentPhone.isNotEmpty()) {
                if (isNotEmpty()) append(" | ")
                append(currentPhone)
            }
        }
        binding.tvUserInfo.text = userInfoText.ifEmpty { getString(R.string.checkout_default_user) }

        if (currentAddress.isBlank()) {
            binding.tvAddress.text = getString(R.string.checkout_address_not_updated)
            binding.tvAddress.setTextColor("#F44336".toColorInt())
        } else {
            binding.tvAddress.text = currentAddress
            binding.tvAddress.setTextColor("#666666".toColorInt())
        }
    }

    private fun showEditAddressDialog() {
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }

        EditAddressDialog(
            context = requireContext(),
            currentAddress = currentAddress,
            onSave = { newAddress ->
                checkoutViewModel.updateAddress(newAddress)
            }
        ).show()
    }

    private fun hasLocationPermission(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
        )
    }

    private fun payViaZaloPay() {
        val finalTotal = (currentSubtotal + currentShipPrice - currentShipDiscount - currentVoucherDiscount)
        lifecycleScope.launch {
            binding.btnPlaceOrder.isEnabled = false
            val token = zaloPayManager.createOrder(finalTotal)
            if (token != null) {
                zaloPayManager.pay(requireActivity(), token, object : PayOrderListener {
                    override fun onPaymentSucceeded(transactionId: String?, transToken: String?, appTransID: String?) {
                        saveOrderToDb() 
                    }
                    override fun onPaymentCanceled(zpTransToken: String?, appTransID: String?) {
                        Toast.makeText(requireContext(), "Bạn đã hủy thanh toán", Toast.LENGTH_SHORT).show()
                        resetUIState()
                    }
                    override fun onPaymentError(zaloPayError: ZaloPayError?, zpTransToken: String?, appTransID: String?) {
                        Toast.makeText(requireContext(), "Lỗi thanh toán ZaloPay", Toast.LENGTH_SHORT).show()
                        resetUIState()
                    }
                })
            } else {
                Toast.makeText(requireContext(), "Lỗi khởi tạo ZaloPay. Hãy thử lại.", Toast.LENGTH_SHORT).show()
                resetUIState()
            }
        }
    }

    private fun saveOrderToDb() {
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return
        val totalAmount = (currentSubtotal + currentShipPrice - currentShipDiscount - currentVoucherDiscount).coerceAtLeast(0.0)
        
        val order = Order(
            userId = currentUser.uid,
            items = checkoutItems,
            subtotal = currentSubtotal,
            shipPrice = currentShipPrice,
            shipDiscount = currentShipDiscount,
            voucherDiscount = currentVoucherDiscount,
            totalAmount = totalAmount,
            paymentMethod = selectedPaymentMethod,
            address = binding.tvAddress.text.toString(),
            status = if (selectedPaymentMethod == "ZaloPay") "Đã thanh toán" else "Chờ xác nhận"
        )
        checkoutViewModel.placeOrder(order)
    }

    private fun observeCheckoutState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    checkoutViewModel.orderState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.btnPlaceOrder.isEnabled = false
                            }
                            is Resource.Success -> {
                                if (arguments?.getString("buyNowProductId") == null) {
                                    checkoutItems.forEach { cartViewModel.deleteItem(it) }
                                }
                                SuccessDialog(requireContext(), "Đặt hàng thành công", "Đơn hàng của bạn đã được ghi nhận!") {
                                    findNavController().navigate(R.id.homeFragment)
                                }.show()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show()
                                resetUIState()
                            }
                        }
                    }
                }

                launch {
                    checkoutViewModel.userProfileState.collectLatest { resource ->
                        if (resource is Resource.Success && resource.data != null) {
                            val profile = resource.data
                            currentName = profile.name
                            currentPhone = profile.phone
                            currentAddress = profile.address
                            updateAddressUI()
                        }
                    }
                }

                launch {
                    checkoutViewModel.updateAddressState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Đã cập nhật địa chỉ giao hàng!", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), resource.message ?: "Lỗi cập nhật địa chỉ", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Loading -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun resetUIState() {
        binding.btnPlaceOrder.isEnabled = true
    }

    private fun setupBuyNowMode() {
        val id = arguments?.getString("buyNowProductId") ?: ""
        val name = arguments?.getString("buyNowProductName") ?: ""
        val price = arguments?.getFloat("buyNowProductPrice")?.toDouble() ?: 0.0
        val image = arguments?.getString("buyNowProductImage") ?: ""
        val variant = arguments?.getString("buyNowProductVariant") ?: ""
        val buyNowItem = CartItem(id = id, name = name, price = price, quantity = 1, imageUrl = image, variantInfo = variant)
        checkoutItems = mutableListOf(buyNowItem)
        binding.rvProducts.adapter = CheckoutProductAdapter(checkoutItems)
        currentSubtotal = price
        updateTotalPrices()
    }

    private fun observeCartViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                cartViewModel.cartItems.collectLatest { items ->
                    val selectedItems = items.filter { it.isSelected }
                    checkoutItems = selectedItems.toMutableList()
                    binding.rvProducts.adapter = CheckoutProductAdapter(checkoutItems)
                    currentSubtotal = selectedItems.sumOf { it.price * it.quantity }
                    updateTotalPrices()
                }
            }
        }
    }

    private fun updateTotalPrices() {
        binding.tvSubtotal.text = PriceUtils.formatPrice(currentSubtotal)
        binding.tvShipPrice.text = PriceUtils.formatPrice(currentShipPrice)
        binding.tvShipDiscount.text = if (currentShipDiscount > 0) "- ${PriceUtils.formatPrice(currentShipDiscount)}" else "0đ"
        binding.tvVoucherDiscount.text = if (currentVoucherDiscount > 0) "- ${PriceUtils.formatPrice(currentVoucherDiscount)}" else "0đ"
        val finalTotal = (currentSubtotal + currentShipPrice - currentShipDiscount - currentVoucherDiscount).coerceAtLeast(0.0)
        binding.tvFinalTotalDetail.text = PriceUtils.formatPrice(finalTotal)
        binding.tvFinalTotalBottom.text = PriceUtils.formatPrice(finalTotal)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
