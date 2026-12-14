package com.devpro.sportzone.feature.customer.messages.presentation.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sportzone.R
import com.devpro.sportzone.core.domain.model.ChatRoom
import com.devpro.sportzone.databinding.FragmentChatSearchBinding
import com.devpro.sportzone.feature.admin.customer.domain.model.AdminUser
import com.devpro.sportzone.feature.customer.messages.presentation.adapter.ChatRoomAdapter
import com.devpro.sportzone.feature.customer.messages.presentation.adapter.SearchUserAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@AndroidEntryPoint
class ChatSearchFragment : Fragment() {

    private var _binding: FragmentChatSearchBinding? = null
    private val binding get() = _binding!!

    private lateinit var searchAdapter: SearchUserAdapter
    private lateinit var roomAdapter: ChatRoomAdapter
    private val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid
    private var currentUserRole: String = "user"
    private val ADMIN_SUPPORT_ID = "SPORTZONE_ADMIN_SUPPORT"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchCurrentUserRole()
        setupUI()
        setupSearchView()
    }

    private fun fetchCurrentUserRole() {
        val uid = currentUserUid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                currentUserRole = doc.getString("role") ?: "user"
                observeChatRooms() // Chỉ observe sau khi biết role
            }
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        searchAdapter = SearchUserAdapter { user ->
            val bundle = Bundle().apply {
                // Nếu User chat với Admin (isProtected), dùng ID chung
                if (user.isProtected) {
                    putString("receiverId", ADMIN_SUPPORT_ID)
                    putString("receiverName", user.name)
                } else {
                    putString("receiverId", user.uid)
                    putString("receiverName", user.name)
                }
            }
            findNavController().navigate(R.id.chatDetailFragment, bundle)
        }
        binding.rvUsers.adapter = searchAdapter
        binding.rvUsers.layoutManager = LinearLayoutManager(requireContext())

        roomAdapter = ChatRoomAdapter { room ->
            val bundle = Bundle().apply {
                putString("receiverId", room.receiverId)
                putString("receiverName", room.receiverName)
            }
            findNavController().navigate(R.id.chatDetailFragment, bundle)
        }
        binding.rvChatRooms.adapter = roomAdapter
        binding.rvChatRooms.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    binding.rvUsers.isVisible = true
                    binding.layoutChatRooms.isVisible = false
                    searchUsers(query)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (!newText.isNullOrEmpty()) {
                    binding.rvUsers.isVisible = true
                    binding.layoutChatRooms.isVisible = false
                    searchUsers(newText)
                } else {
                    binding.rvUsers.isVisible = false
                    binding.layoutChatRooms.isVisible = true
                    searchAdapter.submitList(emptyList())
                }
                return true
            }
        })
    }

    private fun observeChatRooms() {
        if (currentUserUid == null) return

        val firestore = FirebaseFirestore.getInstance()
        val query = if (currentUserRole == "admin") {
            // Admin thấy tất cả các phòng chat có chứa ADMIN_SUPPORT_ID
            firestore.collection("chats")
                .whereArrayContains("participantIds", ADMIN_SUPPORT_ID)
        } else {
            // User thấy các phòng chat cá nhân của mình
            firestore.collection("chats")
                .whereArrayContains("participantIds", currentUserUid)
        }

        query.orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null || snapshot == null) return@addSnapshotListener

                lifecycleScope.launch {
                    val rooms = snapshot.documents.mapNotNull { doc ->
                        val ids = doc.get("participantIds") as? List<String> ?: return@mapNotNull null
                        
                        // Xác định đối phương để hiển thị tên/avatar
                        val receiverId = if (currentUserRole == "admin") {
                            // Nếu mình là Admin, đối phương là User (ID không phải ADMIN_SUPPORT_ID)
                            ids.find { it != ADMIN_SUPPORT_ID } ?: return@mapNotNull null
                        } else {
                            // Nếu mình là User, đối phương là người còn lại
                            ids.find { it != currentUserUid } ?: return@mapNotNull null
                        }
                        
                        // Lấy thông tin đối phương từ Firestore
                        val userDoc = firestore.collection("users").document(receiverId).get().await()
                        
                        ChatRoom(
                            id = doc.id,
                            participantIds = ids,
                            lastMessage = doc.getString("lastMessage") ?: "",
                            lastMessageTimestamp = doc.getLong("lastMessageTimestamp") ?: 0L,
                            receiverId = receiverId,
                            receiverName = if (receiverId == ADMIN_SUPPORT_ID) "SportZone Official" else (userDoc.getString("name") ?: "Người dùng"),
                            receiverAvatar = userDoc.getString("avatarUrl") ?: ""
                        )
                    }
                    if (isAdded && _binding != null) {
                        roomAdapter.submitList(rooms)
                    }
                }
            }
    }

    private fun searchUsers(query: String) {
        val lowerQuery = query.lowercase()
        lifecycleScope.launch {
            _binding?.progressBar?.isVisible = true
            try {
                val db = FirebaseFirestore.getInstance()
                val allResults = mutableListOf<AdminUser>()

                // 1. Nếu tìm "sportzone", ưu tiên tìm tất cả Admin trước
                if (lowerQuery.contains("sportzone")) {
                    val adminSnapshot = db.collection("users")
                        .whereEqualTo("role", "admin")
                        .get()
                        .await()
                    
                    if (adminSnapshot.isEmpty) {
                        android.util.Log.d("ChatSearch", "Không tìm thấy user nào có role là admin")
                    }

                    val adminUsers = adminSnapshot.documents.mapNotNull { doc ->
                        val name = doc.getString("name") ?: ""
                        if (name.lowercase().contains("sportzone")) {
                            AdminUser(
                                uid = doc.id,
                                name = name,
                                email = doc.getString("email") ?: "",
                                role = "admin",
                                avatarUrl = doc.getString("avatarUrl") ?: "",
                                isProtected = doc.getBoolean("isProtected") ?: false
                            )
                        } else null
                    }
                    allResults.addAll(adminUsers)
                }

                // 2. Tìm kiếm thông thường (Prefix search với nhiều biến thể chữ hoa/thường)
                val searchVariations = listOf(
                    query,
                    query.lowercase(),
                    query.replaceFirstChar { it.uppercase() },
                    query.uppercase()
                ).distinct()

                for (q in searchVariations) {
                    if (q.isEmpty()) continue
                    val snapshot = db.collection("users")
                        .whereGreaterThanOrEqualTo("name", q)
                        .whereLessThanOrEqualTo("name", q + "\uf8ff")
                        .limit(10)
                        .get()
                        .await()

                    val users = snapshot.documents.mapNotNull { doc ->
                        if (doc.id == currentUserUid) return@mapNotNull null
                        AdminUser(
                            uid = doc.id,
                            name = doc.getString("name") ?: "Không tên",
                            email = doc.getString("email") ?: "",
                            role = doc.getString("role") ?: "user",
                            avatarUrl = doc.getString("avatarUrl") ?: "",
                            isProtected = doc.getBoolean("isProtected") ?: false
                        )
                    }
                    allResults.addAll(users)
                }

                val distinctResults = allResults.distinctBy { it.uid }
                if (isAdded && _binding != null) {
                    searchAdapter.submitList(distinctResults)
                    binding.tvNoResults.isVisible = distinctResults.isEmpty()
                }

            } catch (e: Exception) {
                if (isAdded && _binding != null) {
                    binding.tvNoResults.isVisible = true
                }
            } finally {
                _binding?.progressBar?.isVisible = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
