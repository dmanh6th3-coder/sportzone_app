package com.devpro.sportzone.feature.admin.banner.presentation

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.devpro.sportzone.R
import com.devpro.sportzone.core.repository.CloudinaryRepository
import com.devpro.sportzone.databinding.FragmentAdminBannerBinding
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AdminBannerFragment : Fragment() {

    private var _binding: FragmentAdminBannerBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var cloudinaryRepository: CloudinaryRepository

    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivBannerPreview.setImageURI(it)
            binding.btnSaveBanner.isEnabled = true
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminBannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadCurrentBanner()
        setupListeners()
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSaveBanner.setOnClickListener {
            uploadAndSaveBanner()
        }
    }

    private fun loadCurrentBanner() {
        FirebaseFirestore.getInstance().collection("config")
            .document("banner")
            .get()
            .addOnSuccessListener { document ->
                val imageUrl = document.getString("imageUrl")
                if (!imageUrl.isNullOrEmpty()) {
                    Glide.with(this).load(imageUrl).into(binding.ivBannerPreview)
                }
            }
    }

    private fun uploadAndSaveBanner() {
        val uri = selectedImageUri ?: return

        lifecycleScope.launch {
            binding.progressBar.isVisible = true
            binding.btnSaveBanner.isEnabled = false
            
            val result = cloudinaryRepository.uploadImage(
                requireContext().contentResolver,
                requireContext().cacheDir,
                uri
            )

            if (result.isSuccess) {
                val imageUrl = result.getOrNull()?.secure_url ?: ""
                saveBannerToFirestore(imageUrl)
            } else {
                binding.progressBar.isVisible = false
                binding.btnSaveBanner.isEnabled = true
                Toast.makeText(requireContext(), "Upload thất bại: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveBannerToFirestore(imageUrl: String) {
        val data = hashMapOf("imageUrl" to imageUrl)
        FirebaseFirestore.getInstance().collection("config")
            .document("banner")
            .set(data)
            .addOnSuccessListener {
                binding.progressBar.isVisible = false
                Toast.makeText(requireContext(), "Đã cập nhật banner thành công", Toast.LENGTH_SHORT).show()
                binding.btnSaveBanner.isEnabled = false
            }
            .addOnFailureListener { e ->
                binding.progressBar.isVisible = false
                binding.btnSaveBanner.isEnabled = true
                Toast.makeText(requireContext(), "Lỗi lưu Firestore: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
