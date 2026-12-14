package com.devpro.sportzone.core.domain.repository

import com.devpro.sportzone.feature.customer.product.domain.model.Product
import kotlinx.coroutines.flow.Flow
import com.devpro.sportzone.core.common.Resource

interface ProductRepository {
    fun getProducts(category: String? = null): Flow<Resource<List<Product>>>
    suspend fun addProduct(product: Product): Resource<Unit>
    suspend fun updateProduct(productId: String, data: Map<String, Any>): Resource<Unit>
    suspend fun deleteProduct(productId: String): Resource<Unit>
    suspend fun incrementSoldCount(productId: String, quantity: Int): Resource<Unit>
}
