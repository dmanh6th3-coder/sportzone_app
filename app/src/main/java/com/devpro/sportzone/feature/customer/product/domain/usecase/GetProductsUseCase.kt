package com.devpro.sportzone.feature.customer.product.domain.usecase

import com.devpro.sportzone.feature.customer.product.domain.model.Product
import com.devpro.sportzone.feature.customer.product.domain.repository.ProductRepository
import com.devpro.sportzone.core.common.Resource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<Resource<List<Product>>> {
        return repository.getProducts()
    }
}
