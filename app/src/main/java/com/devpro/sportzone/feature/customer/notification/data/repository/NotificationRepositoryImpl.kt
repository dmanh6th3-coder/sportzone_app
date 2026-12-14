package com.devpro.sportzone.feature.customer.notification.data.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.devpro.sportzone.feature.customer.notification.domain.model.NotificationModel
import com.devpro.sportzone.feature.customer.notification.domain.repository.NotificationRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : NotificationRepository {

    override fun getNotifications(userId: String): Flow<Resource<List<NotificationModel>>> = callbackFlow {
        trySend(Resource.Loading())
        val listener = firestore.collection("notifications")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    trySend(Resource.Error(e.message ?: "Lỗi tải thông báo"))
                    return@addSnapshotListener
                }
                val notifications = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(NotificationModel::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(Resource.Success(notifications))
            }

        awaitClose { listener.remove() }
    }

    override suspend fun markAsRead(notificationId: String): Resource<Unit> {
        return try {
            firestore.collection("notifications")
                .document(notificationId)
                .update("isRead", true)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi cập nhật thông báo")
        }
    }

    override suspend fun getOrderById(orderId: String): Resource<Order?> {
        return try {
            val snapshot = firestore.collection("orders").document(orderId).get().await()
            val order = snapshot.toObject(Order::class.java)?.copy(orderId = snapshot.id)
            Resource.Success(order)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi lấy thông tin đơn hàng")
        }
    }
}

