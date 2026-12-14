package com.devpro.sportzone.feature.customer.product.domain.repository

import com.devpro.sportzone.feature.customer.product.domain.model.Product
import kotlinx.coroutines.flow.Flow
import com.devpro.sportzone.core.common.Resource

interface ProductRepository {
    fun getProducts(): Flow<Resource<List<Product>>>
    fun getProductById(productId: String): Flow<Resource<Product>>
    fun searchProducts(query: String): Flow<Resource<List<Product>>>
}
