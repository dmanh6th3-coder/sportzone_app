package com.devpro.sportzone.feature.authentication.presentation.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.R
import com.devpro.sportzone.app.navgraph.authnavgraph.AuthNavGraph
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.datastore.TokenManager
import com.devpro.sportzone.core.ui.dialog.SuccessDialog
import com.devpro.sportzone.databinding.FragmentLoginBinding
import com.devpro.sportzone.feature.authentication.presentation.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {

    @Inject
    lateinit var tokenManager: TokenManager

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private lateinit var authNavGraph: AuthNavGraph
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authNavGraph = AuthNavGraph(findNavController())

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                showInfoDialog("Thông báo", "Vui lòng nhập Email và Mật khẩu")
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        binding.tvSignUp.setOnClickListener {
            authNavGraph.navigateToRegister()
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
                // Theo dõi trạng thái Đăng nhập
                launch {
                    viewModel.loginState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.progressBar.isVisible = true
                                binding.btnLogin.isEnabled = false
                            }
                            is Resource.Success -> {
                                // Chỉ lưu token, việc điều hướng sẽ do roleState quyết định
                                tokenManager.saveToken(resource.data ?: "")
                            }
                            is Resource.Error -> {
                                binding.progressBar.isVisible = false
                                binding.btnLogin.isEnabled = true
                                showInfoDialog("Lỗi", resource.message ?: "Đăng nhập thất bại")
                            }
                        }
                    }
                }

                // Theo dõi trạng thái Vai trò (Role) từ Firestore
                launch {
                    viewModel.roleState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                binding.progressBar.isVisible = true
                            }
                            is Resource.Success -> {
                                binding.progressBar.isVisible = false
                                binding.btnLogin.isEnabled = true
                                val role = resource.data ?: "user"
                                
                                if (role == "admin") {
                                    showInfoDialog("Chào Quản trị viên", "Đang chuyển đến trang quản trị...") {
                                        findNavController().navigate(R.id.adminDashboardFragment)
                                    }
                                } else {
                                    showInfoDialog("Đăng nhập thành công", "Chào mừng bạn quay trở lại SportZone!") {
                                        authNavGraph.navigateToHome()
                                    }
                                }
                            }
                            is Resource.Error -> {
                                binding.progressBar.isVisible = false
                                binding.btnLogin.isEnabled = true
                                showInfoDialog("Lỗi", "Không thể xác định quyền truy cập: ${resource.message}")
                            }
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
