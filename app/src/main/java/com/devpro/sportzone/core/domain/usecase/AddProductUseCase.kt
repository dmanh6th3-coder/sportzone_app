package com.devpro.sportzone.core.domain.usecase

import com.devpro.sportzone.core.domain.repository.ProductRepository
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import javax.inject.Inject

class AddProductUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(product: Product) = repository.addProduct(product)
}
