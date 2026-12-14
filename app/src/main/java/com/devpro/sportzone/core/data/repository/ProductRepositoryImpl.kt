package com.devpro.sportzone.core.data.repository

import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.repository.ProductRepository
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ProductRepository {

    override fun getProducts(category: String?): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading())
        
        var query: Query = firestore.collection("products")
            .orderBy("createdAt", Query.Direction.DESCENDING)
        
        if (category != null) {
            query = query.whereEqualTo("category", category)
        }

        val subscription = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.message ?: "Lỗi tải sản phẩm"))
                return@addSnapshotListener
            }
            
            val products = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.copy(id = doc.id)
            } ?: emptyList()
            
            trySend(Resource.Success(products))
        }
        
        awaitClose { subscription.remove() }
    }

    override suspend fun addProduct(product: Product): Resource<Unit> {
        return try {
            val data = hashMapOf(
                "name" to product.name,
                "price" to product.price,
                "description" to product.description,
                "imageUrl" to product.imageUrl,
                "category" to product.category,
                "discount" to product.discount,
                "sizes" to product.sizes,
                "colors" to product.colors,
                "createdAt" to System.currentTimeMillis(),
                "soldCount" to 0
            )
            firestore.collection("products").add(data).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi thêm sản phẩm")
        }
    }

    override suspend fun updateProduct(productId: String, data: Map<String, Any>): Resource<Unit> {
        return try {
            firestore.collection("products").document(productId).update(data).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi cập nhật sản phẩm")
        }
    }

    override suspend fun deleteProduct(productId: String): Resource<Unit> {
        return try {
            firestore.collection("products").document(productId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi xóa sản phẩm")
        }
    }

    override suspend fun incrementSoldCount(productId: String, quantity: Int): Resource<Unit> {
        return try {
            firestore.collection("products").document(productId)
                .update("soldCount", com.google.firebase.firestore.FieldValue.increment(quantity.toLong()))
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Lỗi cập nhật lượt bán")
        }
    }
}
