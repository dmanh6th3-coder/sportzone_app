package com.devpro.sportzone.core.ui.dialog

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Window
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import com.devpro.sportzone.core.utils.AddressAutocompleteHelper
import com.devpro.sportzone.databinding.DialogAccountSettingsBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import java.util.Calendar
import java.util.Locale

class AccountSettingsDialog(
    context: Context,
    private val currentName: String,
    private val currentPhone: String,
    private val currentDob: String,
    private val currentAddress: String,
    private val onSave: (name: String, phone: String, dob: String, address: String) -> Unit,
) : Dialog(context) {

    private lateinit var binding: DialogAccountSettingsBinding
    private val dialogScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var autocompleteController: AddressAutocompleteHelper.Controller? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        binding = DialogAccountSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        setCancelable(true)

        binding.edtName.setText(currentName)
        binding.edtPhone.setText(currentPhone)
        binding.edtDob.setText(currentDob)
        binding.edtAddress.setText(currentAddress)

        autocompleteController = AddressAutocompleteHelper.setupAddressAutocomplete(
            context = context,
            autoCompleteTextView = binding.edtAddress,
            textInputLayout = binding.tilAddress,
            coroutineScope = dialogScope,
            threshold = 2,
            onSuggestionSelected = { /* address is automatically set into edtAddress */ }
        )

        binding.edtDob.setOnClickListener {
            showDatePicker()
        }

        binding.tilAddress.setEndIconOnClickListener {
            EditAddressDialog(
                context = context,
                currentAddress = binding.edtAddress.text.toString().trim(),
                onSave = { address -> binding.edtAddress.setText(address) }
            ).show()
        }

        binding.btnSave.setOnClickListener {
            val name = binding.edtName.text.toString().trim()
            val phone = binding.edtPhone.text.toString().trim()
            val dob = binding.edtDob.text.toString().trim()
            val address = binding.edtAddress.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(context, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            onSave(name, phone, dob, address)
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        setOnDismissListener {
            autocompleteController?.destroy()
            dialogScope.cancel()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        var year = calendar[Calendar.YEAR] - 20
        var month = calendar[Calendar.MONTH]
        var day = calendar[Calendar.DAY_OF_MONTH]

        val existingDob = binding.edtDob.text.toString().trim()
        if (existingDob.contains("/")) {
            try {
                val parts = existingDob.split("/")
                if (parts.size == 3) {
                    day = parts[0].toInt()
                    month = parts[1].toInt() - 1
                    year = parts[2].toInt()
                }
            } catch (_: Exception) { }
        }

        val datePickerDialog = DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDay = String.format(Locale.getDefault(), "%02d", selectedDay)
                val formattedMonth = String.format(Locale.getDefault(), "%02d", selectedMonth + 1)
                val formattedDate = "$formattedDay/$formattedMonth/$selectedYear"
                binding.edtDob.setText(formattedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }
}
