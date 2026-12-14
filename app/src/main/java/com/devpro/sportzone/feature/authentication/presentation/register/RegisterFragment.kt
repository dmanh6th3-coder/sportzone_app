package com.devpro.sportzone.feature.authentication.presentation.register

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.ui.dialog.SuccessDialog
import com.devpro.sportzone.databinding.FragmentRegisterBinding
import com.devpro.sportzone.feature.authentication.presentation.viewmodel.RegisterViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegisterViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showInfoDialog("Thông báo", "Vui lòng nhập đầy đủ thông tin")
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                showInfoDialog("Thông báo", "Mật khẩu không khớp")
                return@setOnClickListener
            }

            viewModel.register(email, password, name)
        }

        binding.tvLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun showInfoDialog(title: String, message: String, onConfirm: () -> Unit = {}) {
        SuccessDialog(
            context = requireContext(),
            title = title,
            message = message,
            onConfirm = onConfirm
        ).show()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.registerState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            binding.progressBar.isVisible = true
                            binding.btnRegister.isEnabled = false
                        }
                        is Resource.Success -> {
                            binding.progressBar.isVisible = false
                            binding.btnRegister.isEnabled = true
                            
                            showInfoDialog("Đăng ký thành công", "Chào mừng ${binding.etName.text.toString().trim()}! Hãy đăng nhập để bắt đầu.") {
                                findNavController().popBackStack()
                            }
                        }
                        is Resource.Error -> {
                            binding.progressBar.isVisible = false
                            binding.btnRegister.isEnabled = true
                            showInfoDialog("Lỗi", resource.message ?: "Có lỗi xảy ra")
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
