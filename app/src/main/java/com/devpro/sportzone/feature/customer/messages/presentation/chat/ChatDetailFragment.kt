package com.devpro.sportzone.feature.customer.messages.presentation.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sportzone.core.domain.model.ChatMessage
import com.devpro.sportzone.databinding.FragmentChatDetailBinding
import com.devpro.sportzone.feature.customer.messages.presentation.adapter.MessageAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@AndroidEntryPoint
class ChatDetailFragment : Fragment() {

    private var _binding: FragmentChatDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: MessageAdapter
    private val db = FirebaseFirestore.getInstance()
    private val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid
    private var currentUserRole: String = "user"
    private var listenerRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    
    private var receiverId: String? = null
    private var receiverName: String? = null

    private val ADMIN_SUPPORT_ID = "SPORTZONE_ADMIN_SUPPORT"

    // Lưu ID thật của user đang dùng (để check tin nhắn bên phải/trái)
    private var myEffectiveId: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        receiverId = arguments?.getString("receiverId")
        receiverName = arguments?.getString("receiverName")
        
        lifecycleScope.launch {
            fetchCurrentUserRole()
            myEffectiveId = getEffectiveSenderId()
            setupUI()
            observeMessages()
            checkIfReceiverIsProtected()
        }
    }

    private suspend fun fetchCurrentUserRole() {
        val uid = currentUserUid ?: return
        try {
            val doc = db.collection("users").document(uid).get().await()
            currentUserRole = doc.getString("role") ?: "user"
        } catch (e: Exception) {
            currentUserRole = "user"
        }
    }

    private fun getEffectiveSenderId(): String {
        return if (currentUserRole == "admin") ADMIN_SUPPORT_ID else (currentUserUid ?: "")
    }

    private fun checkIfReceiverIsProtected() {
        val rid = receiverId ?: return
        if (rid == ADMIN_SUPPORT_ID) {
            binding.tvChatSubtitle.visibility = View.VISIBLE
            binding.ivVerified.visibility = View.VISIBLE
            return
        }
        db.collection("users").document(rid).get().addOnSuccessListener { doc ->
            val isProtected = doc.getBoolean("isProtected") ?: false
            val role = doc.getString("role") ?: "user"
            if (isAdded && _binding != null) {
                binding.tvChatSubtitle.visibility = if (isProtected) View.VISIBLE else View.GONE
                binding.ivVerified.visibility = if (isProtected || role == "admin") View.VISIBLE else View.GONE
            }
        }
    }

    private fun setupUI() {
        binding.tvChatName.text = if (receiverId == ADMIN_SUPPORT_ID) "SportZone Official" else (receiverName ?: "Trò chuyện")
        
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        adapter = MessageAdapter(myEffectiveId)
        binding.rvMessages.adapter = adapter
        val layoutManager = LinearLayoutManager(requireContext())
        layoutManager.stackFromEnd = true
        binding.rvMessages.layoutManager = layoutManager

        binding.btnSend.setOnClickListener {
            val msgText = binding.etMessage.text.toString().trim()
            if (msgText.isNotEmpty() && receiverId != null && currentUserUid != null) {
                sendMessage(msgText)
                binding.etMessage.setText("")
            }
        }
    }

    private fun observeMessages() {
        if (currentUserUid == null || receiverId == null) return

        val chatId = getChatId(getEffectiveSenderId(), receiverId!!)
        
        listenerRegistration = db.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ChatMessage::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                
                if (isAdded && _binding != null) {
                    adapter.submitList(messages) {
                        if (messages.isNotEmpty()) {
                            binding.rvMessages.scrollToPosition(messages.size - 1)
                        }
                    }
                }
            }
    }

    private fun sendMessage(text: String) {
        val senderId = getEffectiveSenderId()
        val rid = receiverId!!
        val chatId = getChatId(senderId, rid)
        
        val message = ChatMessage(
            senderId = senderId,
            receiverId = rid,
            message = text,
            timestamp = System.currentTimeMillis()
        )
        
        db.collection("chats").document(chatId).collection("messages")
            .add(message)
            .addOnSuccessListener {
                updateChatRoom(chatId, text)
            }
            .addOnFailureListener { e ->
                if (isAdded) {
                    Toast.makeText(requireContext(), "Lỗi gửi tin nhắn", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun updateChatRoom(chatId: String, lastMessage: String) {
        val chatRoomData = hashMapOf(
            "participantIds" to listOf(getEffectiveSenderId(), receiverId),
            "lastMessage" to lastMessage,
            "lastMessageTimestamp" to System.currentTimeMillis()
        )
        db.collection("chats").document(chatId).set(chatRoomData, com.google.firebase.firestore.SetOptions.merge())
    }

    private fun getChatId(uid1: String, uid2: String): String {
        return if (uid1 < uid2) "${uid1}_$uid2" else "${uid2}_$uid1"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
        _binding = null
    }
}
