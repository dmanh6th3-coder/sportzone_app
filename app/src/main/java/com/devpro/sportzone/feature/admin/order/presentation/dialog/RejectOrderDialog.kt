package com.devpro.sportzone.feature.admin.order.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import android.widget.Toast
import com.devpro.sportzone.databinding.DialogRejectOrderBinding

class RejectOrderDialog(
    context: Context,
    private val onConfirm: (String) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogRejectOrderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogRejectOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setCancelable(true)

        binding.btnConfirmReject.setOnClickListener {
            val reason = binding.etReason.text.toString().trim()
            if (reason.isEmpty()) {
                Toast.makeText(context, "Vui lòng nhập lý do từ chối", Toast.LENGTH_SHORT).show()
            } else {
                onConfirm(reason)
                dismiss()
            }
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }
}
