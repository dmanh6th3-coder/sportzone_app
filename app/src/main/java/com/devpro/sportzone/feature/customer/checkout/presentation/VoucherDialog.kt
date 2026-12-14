package com.devpro.sportzone.feature.customer.checkout.presentation

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.DialogVoucherSelectionBinding
import com.devpro.sportzone.feature.customer.checkout.domain.model.Voucher
import com.google.firebase.firestore.FirebaseFirestore

class VoucherDialog(
    context: Context,
    private val subtotal: Double,
    private val onVoucherSelected: (Voucher?) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogVoucherSelectionBinding
    private val db = FirebaseFirestore.getInstance()
    private var availableVouchers = mutableListOf<Voucher>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogVoucherSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        setupListeners()
        fetchVouchers()
    }

    private fun setupListeners() {
        binding.btnApplyCode.setOnClickListener {
            val code = binding.etVoucherCode.text.toString().trim().uppercase()
            if (code.isEmpty()) return@setOnClickListener
            
            checkVoucherByCode(code)
        }

        binding.btnConfirm.setOnClickListener {
            val checkedId = binding.rgVouchers.checkedRadioButtonId
            if (checkedId != -1) {
                val selectedVoucher = availableVouchers.find { it.id.hashCode() == checkedId }
                onVoucherSelected(selectedVoucher)
            } else {
                onVoucherSelected(null)
            }
            dismiss()
        }
    }

    private fun fetchVouchers() {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("vouchers").get()
            .addOnSuccessListener { snapshot ->
                binding.progressBar.visibility = View.GONE
                availableVouchers.clear()
                
                val vouchers = snapshot.documents.mapNotNull { doc ->
                    val v = doc.toObject(Voucher::class.java)?.copy(id = doc.id)
                    if (v != null && subtotal >= v.minOrderAmount) v else null
                }
                
                if (vouchers.isNotEmpty()) {
                    availableVouchers.addAll(vouchers)
                    binding.layoutVoucherList.visibility = View.VISIBLE
                    addVouchersToRadioGroup(vouchers)
                } else {
                    binding.layoutVoucherList.visibility = View.GONE
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                binding.layoutVoucherList.visibility = View.GONE
            }
    }

    private fun addVouchersToRadioGroup(vouchers: List<Voucher>) {
        binding.rgVouchers.removeAllViews()
        
        vouchers.forEach { voucher ->
            val rb = RadioButton(context).apply {
                id = voucher.id.hashCode()
                val typeLabel = if (voucher.isShippingVoucher) "[Vận chuyển] " else "[Đơn hàng] "
                text = "$typeLabel${voucher.description} (Giảm ${PriceUtils.formatPrice(voucher.discountAmount)})"
                setPadding(20, 20, 20, 20)
            }
            binding.rgVouchers.addView(rb)
        }
        
        val rbNone = RadioButton(context).apply {
            id = View.generateViewId()
            text = "Không sử dụng"
            setPadding(20, 20, 20, 20)
        }
        binding.rgVouchers.addView(rbNone)
    }

    private fun checkVoucherByCode(code: String) {
        binding.progressBar.visibility = View.VISIBLE
        db.collection("vouchers")
            .whereEqualTo("code", code)
            .get()
            .addOnSuccessListener { snapshot ->
                binding.progressBar.visibility = View.GONE
                if (!snapshot.isEmpty) {
                    val voucher = snapshot.documents[0].toObject(Voucher::class.java)?.copy(id = snapshot.documents[0].id)
                    if (voucher != null) {
                        if (subtotal >= voucher.minOrderAmount) {
                            Toast.makeText(context, "Đã áp dụng mã: ${voucher.code}", Toast.LENGTH_SHORT).show()
                            onVoucherSelected(voucher)
                            dismiss()
                        } else {
                            Toast.makeText(context, "Đơn hàng chưa đủ tối thiểu ${PriceUtils.formatPrice(voucher.minOrderAmount)}", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Mã giảm giá không tồn tại", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(context, "Lỗi kiểm tra mã", Toast.LENGTH_SHORT).show()
            }
    }
}
