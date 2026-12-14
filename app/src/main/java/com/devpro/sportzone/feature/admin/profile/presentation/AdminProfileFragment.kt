package com.devpro.sportzone.feature.admin.profile.presentation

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
import com.devpro.sportzone.databinding.FragmentAdminProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@AndroidEntryPoint
class AdminProfileFragment : Fragment() {

    private var _binding: FragmentAdminProfileBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var cloudinaryRepository: CloudinaryRepository

    private val currentUser = FirebaseAuth.getInstance().currentUser
    private val db = FirebaseFirestore.getInstance()

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { uploadAvatar(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        loadAdminInfo()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.fabEditAvatar.setOnClickListener { pickImageLauncher.launch("image/*") }
        
        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        lifecycleScope.launch {
            FirebaseAuth.getInstance().signOut()
            // Xóa token trong DataStore nếu cần (có inject tokenManager)
            // findNavController().navigate(R.id.auth_nav_graph, null, NavOptions...)
            Toast.makeText(requireContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show()
            
            val navOptions = androidx.navigation.NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build()
            
            findNavController().navigate(R.id.auth_nav_graph, null, navOptions)
        }
    }

    private fun loadAdminInfo() {
        val uid = currentUser?.uid ?: return
        db.collection("users").document(uid).addSnapshotListener { snapshot, _ ->
            if (snapshot != null && snapshot.exists() && isAdded) {
                binding.tvAdminName.text = snapshot.getString("name") ?: "Admin"
                binding.tvAdminEmail.text = snapshot.getString("email") ?: ""
                val avatarUrl = snapshot.getString("avatarUrl") ?: ""
                if (avatarUrl.isNotEmpty()) {
                    Glide.with(this).load(avatarUrl).circleCrop().into(binding.ivAvatar)
                }
            }
        }
    }

    private fun uploadAvatar(uri: Uri) {
        lifecycleScope.launch {
            binding.progressBar.isVisible = true
            val result = cloudinaryRepository.uploadImage(
                requireContext().contentResolver,
                requireContext().cacheDir,
                uri
            )

            if (result.isSuccess) {
                val imageUrl = result.getOrNull()?.secure_url ?: ""
                updateAvatarInFirestore(imageUrl)
            } else {
                binding.progressBar.isVisible = false
                Toast.makeText(requireContext(), "Lỗi tải ảnh: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateAvatarInFirestore(imageUrl: String) {
        val uid = currentUser?.uid ?: return
        db.collection("users").document(uid)
            .update("avatarUrl", imageUrl)
            .addOnSuccessListener {
                if (isAdded) {
                    binding.progressBar.isVisible = false
                    Toast.makeText(requireContext(), "Cập nhật ảnh đại diện thành công", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                if (isAdded) {
                    binding.progressBar.isVisible = false
                    Toast.makeText(requireContext(), "Lỗi cập nhật Firestore", Toast.LENGTH_SHORT).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
