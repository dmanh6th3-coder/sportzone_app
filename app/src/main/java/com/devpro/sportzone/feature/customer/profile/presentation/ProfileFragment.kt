package com.devpro.sportzone.feature.customer.profile.presentation

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import coil.load
import coil.transform.CircleCropTransformation
import com.devpro.sportzone.R
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.datastore.TokenManager
import com.devpro.sportzone.core.domain.model.UserProfile
import com.devpro.sportzone.core.ui.dialog.AccountSettingsDialog
import com.devpro.sportzone.core.ui.dialog.ConfirmDialog
import com.devpro.sportzone.databinding.FragmentProfileBinding
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    @Inject
    lateinit var tokenManager: TokenManager

    private val viewModel: ProfileViewModel by viewModels()

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private var currentProfile: UserProfile? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { startCrop(it) }
    }

    private val cropResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val resultUri = UCrop.getOutput(result.data!!)
            resultUri?.let { uri ->
                Toast.makeText(requireContext(), "Đang cập nhật ảnh đại diện...", Toast.LENGTH_SHORT).show()
                viewModel.uploadAvatar(
                    contentResolver = requireContext().contentResolver,
                    cacheDir = requireContext().cacheDir,
                    uri = uri
                )
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.userProfileState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Success -> {
                                resource.data?.let { profile ->
                                    currentProfile = profile
                                    updateUIWithUserData(profile)
                                }
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), resource.message ?: "Lỗi tải thông tin", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Loading -> Unit
                        }
                    }
                }

                launch {
                    viewModel.avatarUploadState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Cập nhật ảnh đại diện thành công!", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), resource.message ?: "Lỗi tải ảnh", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Loading -> Unit
                        }
                    }
                }

                launch {
                    viewModel.updateProfileState.collectLatest { resource ->
                        when (resource) {
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Cập nhật thông tin thành công!", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), resource.message ?: "Lỗi cập nhật", Toast.LENGTH_SHORT).show()
                            }
                            is Resource.Loading -> Unit
                        }
                    }
                }
            }
        }
    }

    private fun startCrop(uri: Uri) {
        val destinationUri = Uri.fromFile(File(requireContext().cacheDir, "avatar_${System.currentTimeMillis()}.jpg"))
        val uCrop = UCrop.of(uri, destinationUri)
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(500, 500)

        cropResultLauncher.launch(uCrop.getIntent(requireContext()))
    }

    private fun updateUIWithUserData(profile: UserProfile) {
        binding.tvUserName.text = profile.name.ifEmpty { "Người dùng" }
        binding.tvUserEmail.text = profile.email.ifEmpty { viewModel.currentEmail.ifEmpty { "Chưa cập nhật" } }
        binding.tvUserPhone.text = profile.phone.ifEmpty { "Chưa cập nhật" }
        binding.tvUserDob.text = profile.dateOfBirth.ifEmpty { "Chưa cập nhật" }
        binding.tvUserAddress.text = profile.address.ifEmpty { "Chưa cập nhật" }

        if (profile.avatarUrl.isNotEmpty()) {
            binding.ivAvatar.load(profile.avatarUrl) {
                placeholder(R.drawable.img_placeholder)
                error(R.drawable.img_placeholder)
                transformations(CircleCropTransformation())
            }
        }
    }

    private fun setupListeners() {
        binding.ivAvatar.setOnClickListener {
            imagePicker.launch("image/*")
        }

        binding.ivEditProfile.setOnClickListener {
            imagePicker.launch("image/*")
        }

        val openAccountSettings = {
            val profile = currentProfile
            AccountSettingsDialog(
                context = requireContext(),
                currentName = profile?.name.orEmpty(),
                currentPhone = profile?.phone.orEmpty(),
                currentDob = profile?.dateOfBirth.orEmpty(),
                currentAddress = profile?.address.orEmpty(),
                onSave = { name, phone, dob, address ->
                    viewModel.updateAccountInfo(name, phone, dob, address)
                }
            ).show()
        }

        binding.btnEditInfo.setOnClickListener { openAccountSettings() }
        binding.ivSettings.setOnClickListener { openAccountSettings() }

        binding.btnLogout.setOnClickListener {
            ConfirmDialog(
                context = requireContext(),
                title = "Đăng xuất",
                message = "Bạn có chắc chắn muốn đăng xuất?",
                onConfirm = { logout() }
            ).show()
        }
    }

    private fun logout() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.signOut()
            tokenManager.deleteToken()
            val navOptions = NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build()
            findNavController().navigate(R.id.auth_nav_graph, null, navOptions)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
