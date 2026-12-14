package com.devpro.sportzone.feature.admin.product.presentation.add_edit

import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import coil.load
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.repository.CloudinaryRepository
import com.devpro.sportzone.core.ui.dialog.SuccessDialog
import com.devpro.sportzone.core.utils.PriceUtils
import com.devpro.sportzone.databinding.FragmentAdminAddProductBinding
import com.devpro.sportzone.feature.admin.product.presentation.AdminProductViewModel
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class AdminAddProductFragment : Fragment() {

    private var _binding: FragmentAdminAddProductBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminProductViewModel by viewModels()

    @Inject
    lateinit var cloudinaryRepository: CloudinaryRepository

    private var selectedImageUri: Uri? = null
    private var editProductId: String? = null
    private var existingImageUrl: String? = null

    private val categories = listOf("Bóng đá", "Cầu lông", "Bóng rổ")

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { startCrop(it) }
    }

    private val cropResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val resultUri = UCrop.getOutput(result.data!!)
            resultUri?.let {
                selectedImageUri = it
                binding.ivProduct.load(it)
                binding.layoutAddImage.isVisible = false
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminAddProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCategorySpinner()
        setupPriceCalculation()
        setupUIFromArgs()
        observeViewModel()
        
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        binding.cardImage.setOnClickListener { imagePicker.launch("image/*") }
        binding.btnSave.setOnClickListener { validateAndSave() }
    }

    private fun setupPriceCalculation() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                calculateDiscountedPrice()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        binding.etPrice.addTextChangedListener(watcher)
        binding.etDiscount.addTextChangedListener(watcher)
    }

    private fun calculateDiscountedPrice() {
        val price = binding.etPrice.text.toString().toDoubleOrNull() ?: 0.0
        val discount = binding.etDiscount.text.toString().toIntOrNull() ?: 0
        if (price > 0) {
            val discountedPrice = price * (1 - discount / 100.0)
            binding.etDiscountedPrice.setText(PriceUtils.formatPrice(discountedPrice))
        } else {
            binding.etDiscountedPrice.setText("")
        }
    }

    private fun startCrop(uri: Uri) {
        val destinationUri = Uri.fromFile(File(requireContext().cacheDir, "cropped_${System.currentTimeMillis()}.jpg"))
        val uCrop = UCrop.of(uri, destinationUri)
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(1000, 1000)
        cropResultLauncher.launch(uCrop.getIntent(requireContext()))
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(adapter)
    }

    private fun setupUIFromArgs() {
        editProductId = arguments?.getString("productId")
        if (editProductId != null) {
            binding.tvTitle.text = "Sửa sản phẩm"
            binding.etName.setText(arguments?.getString("productName"))
            binding.etPrice.setText(arguments?.getFloat("productPrice")?.toLong()?.toString())
            binding.etDescription.setText(arguments?.getString("productDesc"))
            binding.actvCategory.setText(arguments?.getString("productCategory"), false)
            binding.etDiscount.setText(arguments?.getInt("productDiscount")?.toString())
            binding.etSize.setText(arguments?.getString("productSizes"))
            binding.etColor.setText(arguments?.getString("productColors"))
            existingImageUrl = arguments?.getString("productImage")
            if (!existingImageUrl.isNullOrEmpty()) {
                binding.ivProduct.load(existingImageUrl)
                binding.layoutAddImage.isVisible = false
            }
            calculateDiscountedPrice()
        }
    }

    private fun validateAndSave() {
        val name = binding.etName.text.toString().trim()
        val priceStr = binding.etPrice.text.toString().trim()
        val category = binding.actvCategory.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập đủ Tên, Giá và Phân loại", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            binding.progressBar.isVisible = true
            binding.btnSave.isEnabled = false
            
            var imageUrl = existingImageUrl ?: ""
            if (selectedImageUri != null) {
                val uploadResult = cloudinaryRepository.uploadImage(
                    requireContext().contentResolver,
                    requireContext().cacheDir,
                    selectedImageUri!!
                )
                uploadResult.onSuccess { imageUrl = it.secure_url }
                    .onFailure {
                        Toast.makeText(requireContext(), "Lỗi upload ảnh: ${it.message}", Toast.LENGTH_SHORT).show()
                        binding.progressBar.isVisible = false
                        binding.btnSave.isEnabled = true
                        return@launch
                    }
            }

            val productData = mutableMapOf<String, Any>(
                "name" to name,
                "price" to priceStr.toDouble(),
                "description" to binding.etDescription.text.toString().trim(),
                "category" to category,
                "discount" to (binding.etDiscount.text.toString().toIntOrNull() ?: 0),
                "sizes" to binding.etSize.text.toString().trim(),
                "colors" to binding.etColor.text.toString().trim(),
                "imageUrl" to imageUrl
            )

            if (editProductId == null) {
                viewModel.addProduct(Product(
                    id = "", 
                    name = name, 
                    price = priceStr.toDouble(), 
                    description = productData["description"] as String,
                    imageUrl = imageUrl, 
                    category = category,
                    rating = 0.0,
                    stock = 0,
                    discount = productData["discount"] as Int,
                    sizes = productData["sizes"] as String,
                    colors = productData["colors"] as String
                ))
            } else {
                viewModel.updateProduct(editProductId!!, productData)
            }
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.saveState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBar.isVisible = true
                            binding.btnSave.isEnabled = false
                        }
                        is Resource.Success -> {
                            binding.progressBar.isVisible = false
                            SuccessDialog(requireContext(), "Thành công", "Đã lưu sản phẩm!") {
                                findNavController().popBackStack()
                            }.show()
                        }
                        is Resource.Error -> {
                            binding.progressBar.isVisible = false
                            binding.btnSave.isEnabled = true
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
