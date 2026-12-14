package com.devpro.sportzone.core.ui.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import com.devpro.sportzone.databinding.DialogConfirmBinding

class ConfirmDialog(
    context: Context,
    private val title: String,
    private val message: String,
    private val onConfirm: () -> Unit,
    private val onCancel: () -> Unit = {}
) : Dialog(context) {

    private lateinit var binding: DialogConfirmBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogConfirmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        setCancelable(true)

        binding.tvTitle.text = title
        binding.tvMessage.text = message
        
        binding.btnConfirm.setOnClickListener {
            onConfirm()
            dismiss()
        }
        
        binding.btnCancel.setOnClickListener {
            onCancel()
            dismiss()
        }
    }
}
