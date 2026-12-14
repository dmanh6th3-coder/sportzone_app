package com.devpro.sportzone.core.domain.usecase

import com.devpro.sportzone.core.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    operator fun invoke(category: String? = null) = repository.getProducts(category)
}
