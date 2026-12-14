package com.devpro.sportzone.feature.authentication.data.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.authentication.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override fun register(email: String, password: String, name: String): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = task.result?.user?.uid ?: ""
                    val userData = hashMapOf(
                        "email" to email,
                        "name" to name,
                        "role" to "user"
                    )
                    
                    FirebaseFirestore.getInstance().collection("users")
                        .document(uid)
                        .set(userData)
                        .addOnSuccessListener {
                            trySend(Resource.Success(uid))
                        }
                        .addOnFailureListener { e ->
                            trySend(Resource.Error(e.message ?: "Lỗi lưu thông tin người dùng"))
                        }
                } else {
                    trySend(Resource.Error(task.exception?.message ?: "Unknown error"))
                }
            }
        awaitClose { }
    }

    override fun login(email: String, password: String): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    trySend(Resource.Success(task.result?.user?.uid ?: ""))
                } else {
                    trySend(Resource.Error(task.exception?.message ?: "Unknown error"))
                }
            }
        awaitClose { }
    }

    override fun getUserRole(uid: String): Flow<Resource<String>> = callbackFlow {
        trySend(Resource.Loading())
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val role = document.getString("role") ?: "user"
                    trySend(Resource.Success(role))
                } else {
                    trySend(Resource.Error("Không tìm thấy thông tin người dùng"))
                }
            }
            .addOnFailureListener { e ->
                trySend(Resource.Error(e.message ?: "Lỗi lấy thông tin vai trò"))
            }
        awaitClose { }
    }
}
