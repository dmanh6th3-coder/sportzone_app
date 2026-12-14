package com.devpro.sportzone.feature.admin.customer.presentation.list

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import com.devpro.sportzone.databinding.DialogEditRoleBinding
import com.devpro.sportzone.feature.admin.customer.domain.model.AdminUser

class EditRoleDialog(
    context: Context,
    private val user: AdminUser,
    private val onUpdate: (String) -> Unit
) : Dialog(context) {

    private lateinit var binding: DialogEditRoleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogEditRoleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        
        binding.tvUserName.text = "Người dùng: ${user.name}"
        
        if (user.role == "admin") {
            binding.rbAdmin.isChecked = true
        } else {
            binding.rbUser.isChecked = true
        }

        binding.btnUpdate.setOnClickListener {
            val newRole = if (binding.rbAdmin.isChecked) "admin" else "user"
            onUpdate(newRole)
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }
}
