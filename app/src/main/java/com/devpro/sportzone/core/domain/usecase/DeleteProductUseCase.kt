package com.devpro.sportzone.core.domain.usecase

import com.devpro.sportzone.core.domain.repository.ProductRepository
import javax.inject.Inject

class DeleteProductUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(productId: String) = repository.deleteProduct(productId)
}
