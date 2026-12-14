package com.devpro.sportzone.core.domain.usecase

import com.devpro.sportzone.core.domain.repository.ProductRepository
import javax.inject.Inject

class UpdateProductUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(productId: String, data: Map<String, Any>) = 
        repository.updateProduct(productId, data)
}
