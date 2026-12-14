package com.devpro.sportzone.core.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import com.devpro.sportzone.databinding.DialogSuccessBinding

class SuccessDialog(
    context: Context,
    private val title: String,
    private val message: String,
    private val onConfirm: () -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setCancelable(false)

        binding.tvTitle.text = title
        binding.tvMessage.text = message
        binding.btnOk.setOnClickListener {
            dismiss()
            onConfirm()
        }
    }
}
