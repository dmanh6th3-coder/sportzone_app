package com.devpro.sportzone.feature.admin.customer.presentation.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.devpro.sportzone.databinding.FragmentAdminUserListBinding
import com.devpro.sportzone.feature.admin.customer.domain.model.AdminUser
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@AndroidEntryPoint
class AdminUserListFragment : Fragment() {

    private var _binding: FragmentAdminUserListBinding? = null
    private val binding get() = _binding!!

    private val userAdapter by lazy {
        AdminUserAdapter { user ->
            showEditRoleDialog(user)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminUserListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        fetchUsers()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener { findNavController().popBackStack() }
        binding.rvUsers.adapter = userAdapter
    }

    private fun fetchUsers() {
        lifecycleScope.launch {
            binding.progressBar.isVisible = true
            try {
                val snapshot = FirebaseFirestore.getInstance()
                    .collection("users")
                    .get()
                    .await()
                
                val users = snapshot.documents.map { doc ->
                    AdminUser(
                        uid = doc.id,
                        name = doc.getString("name") ?: "Không tên",
                        email = doc.getString("email") ?: "Không email",
                        role = doc.getString("role") ?: "user",
                        avatarUrl = doc.getString("avatarUrl") ?: ""
                    )
                }
                
                userAdapter.submitList(users)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.isVisible = false
            }
        }
    }

    private fun showEditRoleDialog(user: AdminUser) {
        val currentAdminUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: return
        
        lifecycleScope.launch {
            binding.progressBar.isVisible = true
            try {
                // Kiểm tra xem admin hiện tại có quyền isProtected không
                val doc = FirebaseFirestore.getInstance().collection("users")
                    .document(currentAdminUid).get().await()
                
                val isProtected = doc.getBoolean("isProtected") ?: false
                
                if (isProtected) {
                    EditRoleDialog(
                        context = requireContext(),
                        user = user,
                        onUpdate = { newRole ->
                            updateUserRole(user.uid, newRole)
                        }
                    ).show()
                } else {
                    Toast.makeText(requireContext(), "Bạn không có quyền thực hiện chức năng này (Yêu cầu Protected Admin)", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Lỗi kiểm tra quyền: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.isVisible = false
            }
        }
    }

    private fun updateUserRole(uid: String, newRole: String) {
        lifecycleScope.launch {
            binding.progressBar.isVisible = true
            try {
                FirebaseFirestore.getInstance().collection("users")
                    .document(uid)
                    .update("role", newRole)
                    .await()
                
                Toast.makeText(requireContext(), "Đã cập nhật quyền thành công", Toast.LENGTH_SHORT).show()
                fetchUsers() // Tải lại danh sách
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Lỗi cập nhật: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.isVisible = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
