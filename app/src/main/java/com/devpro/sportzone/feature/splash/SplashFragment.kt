package com.devpro.sportzone.feature.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.R
import com.devpro.sportzone.core.datastore.TokenManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : Fragment() {

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launch {
            delay(2000) // Hiển thị logo trong 2 giây
            
            val token = tokenManager.authToken.first()
            if (token.isNullOrEmpty()) {
                navigateToLogin()
            } else {
                // Kiểm tra role để điều hướng đúng
                try {
                    val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
                    if (uid != null) {
                        // Thử lấy role với timeout 5s để tránh treo máy nếu mạng lỗi
                        val roleTask = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                            .collection("users").document(uid).get()
                        
                        val doc = withTimeoutOrNull(5000) {
                            roleTask.await()
                        }
                        
                        if (doc != null && doc.exists()) {
                            val role = doc.getString("role") ?: "user"
                            if (role == "admin") {
                                findNavController().navigate(R.id.adminDashboardFragment)
                            } else {
                                findNavController().navigate(R.id.homeFragment)
                            }
                        } else {
                            // Không lấy được doc hoặc doc không tồn tại hoặc timeout
                            navigateToLogin()
                        }
                    } else {
                        navigateToLogin()
                    }
                } catch (e: Exception) {
                    navigateToLogin()
                }
            }
        }
    }

    private fun navigateToLogin() {
        if (isAdded) {
            findNavController().navigate(R.id.action_splashFragment_to_auth_nav_graph)
        }
    }
}
