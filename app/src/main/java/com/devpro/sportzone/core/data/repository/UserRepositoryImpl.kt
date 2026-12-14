package com.devpro.sportzone.core.data.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.model.UserProfile
import com.devpro.sportzone.core.domain.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    override fun getUserProfile(uid: String): Flow<Resource<UserProfile>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("users")
            .document(uid)
            .addSnapshotListener { document, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Lỗi tải thông tin cá nhân"))
                    return@addSnapshotListener
                }

                if (document != null && document.exists()) {
                    val profile = UserProfile(
                        uid = uid,
                        name = document.getString("name").orEmpty(),
                        email = document.getString("email").orEmpty(),
                        phone = document.getString("phone").orEmpty(),
                        dateOfBirth = document.getString("dateOfBirth").orEmpty(),
                        address = document.getString("address").orEmpty(),
                        avatarUrl = document.getString("avatarUrl").orEmpty(),
                        role = document.getString("role") ?: "user"
                    )
                    trySend(Resource.Success(profile))
                } else {
                    trySend(Resource.Error("Không tìm thấy thông tin tài khoản"))
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun updateUserProfile(
        uid: String,
        name: String,
        phone: String,
        dob: String,
        address: String
    ): Resource<Unit> {
        return try {
            val updates = mapOf(
                "name" to name,
                "phone" to phone,
                "dateOfBirth" to dob,
                "address" to address
            )
            firestore.collection("users").document(uid).update(updates).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Cập nhật thông tin thất bại")
        }
    }

    override suspend fun updateUserAddress(uid: String, address: String): Resource<Unit> {
        return try {
            firestore.collection("users").document(uid).update("address", address).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Cập nhật địa chỉ thất bại")
        }
    }

    override suspend fun updateUserAvatar(uid: String, avatarUrl: String): Resource<Unit> {
        return try {
            firestore.collection("users").document(uid).update("avatarUrl", avatarUrl).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Cập nhật ảnh đại diện thất bại")
        }
    }
}

