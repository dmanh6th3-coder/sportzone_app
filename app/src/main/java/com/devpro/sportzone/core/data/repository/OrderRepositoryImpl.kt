package com.devpro.sportzone.core.data.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.repository.OrderRepository
import com.devpro.sportzone.feature.customer.checkout.domain.model.Order
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class OrderRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : OrderRepository {

    override suspend fun placeOrder(order: Order): Resource<Unit> {
        return try {
            val db = firestore
            // 1. Save order
            db.collection("orders").add(order).await()

            // 2. Update stock/soldCount logic can be here or in a UseCase
            order.items.forEach { item ->
                db.collection("products").document(item.id)
                    .update("soldCount", com.google.firebase.firestore.FieldValue.increment(item.quantity.toLong()))
            }
            
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi đặt hàng")
        }
    }

    override fun getOrders(userId: String): Flow<Resource<List<Order>>> = callbackFlow {
        trySend(Resource.Loading())
        
        val subscription = firestore.collection("orders")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Lỗi tải đơn hàng"))
                    return@addSnapshotListener
                }
                
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)?.copy(orderId = doc.id)
                } ?: emptyList()
                
                trySend(Resource.Success(orders))
            }
            
        awaitClose { subscription.remove() }
    }

    override fun getAllOrders(): Flow<Resource<List<Order>>> = callbackFlow {
        trySend(Resource.Loading())
        val subscription = firestore.collection("orders")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Lỗi tải danh sách đơn hàng"))
                    return@addSnapshotListener
                }
                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)?.copy(orderId = doc.id)
                } ?: emptyList()
                trySend(Resource.Success(orders))
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun updateOrderStatus(
        orderId: String,
        status: String,
        reason: String
    ): Resource<Unit> {
        return try {
            val updates = hashMapOf<String, Any>(
                "status" to status,
                "rejectionReason" to reason
            )
            firestore.collection("orders").document(orderId).update(updates).await()

            // Tạo thông báo cho User
            val orderSnapshot = firestore.collection("orders").document(orderId).get().await()
            val userId = orderSnapshot.getString("userId") ?: ""
            if (userId.isNotEmpty()) {
                val notification = hashMapOf(
                    "userId" to userId,
                    "title" to "Cập nhật đơn hàng",
                    "message" to if (status == "Đã xác nhận") "Đơn hàng #$orderId đã được xác nhận." else "Đơn hàng #$orderId đã bị từ chối. Lý do: $reason",
                    "type" to "order",
                    "relatedId" to orderId,
                    "isRead" to false,
                    "createdAt" to System.currentTimeMillis()
                )
                firestore.collection("notifications").add(notification).await()
            }

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi cập nhật đơn hàng")
        }
    }

    override suspend fun cancelOrder(orderId: String): Resource<Unit> {
        return try {
            firestore.collection("orders").document(orderId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi hủy đơn hàng")
        }
    }
}
