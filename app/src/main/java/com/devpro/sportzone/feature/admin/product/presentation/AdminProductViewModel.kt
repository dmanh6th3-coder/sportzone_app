package com.devpro.sportzone.feature.admin.product.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.usecase.AddProductUseCase
import com.devpro.sportzone.core.domain.usecase.DeleteProductUseCase
import com.devpro.sportzone.core.domain.usecase.GetProductsUseCase
import com.devpro.sportzone.core.domain.usecase.UpdateProductUseCase
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminProductViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val updateProductUseCase: UpdateProductUseCase,
    private val deleteProductUseCase: DeleteProductUseCase
) : ViewModel() {

    private val _productsState = MutableStateFlow<Resource<List<Product>>>(Resource.Loading())
    val productsState = _productsState.asStateFlow()

    private val _saveState = MutableSharedFlow<Resource<Unit>>()
    val saveState = _saveState.asSharedFlow()

    private val _deleteState = MutableSharedFlow<Resource<Unit>>()
    val deleteState = _deleteState.asSharedFlow()

    init {
        fetchProducts()
    }

    fun fetchProducts() {
        viewModelScope.launch {
            getProductsUseCase().collect {
                _productsState.value = it
            }
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            _saveState.emit(Resource.Loading())
            val result = addProductUseCase(product)
            _saveState.emit(result)
        }
    }

    fun updateProduct(productId: String, data: Map<String, Any>) {
        viewModelScope.launch {
            _saveState.emit(Resource.Loading())
            val result = updateProductUseCase(productId, data)
            _saveState.emit(result)
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            _deleteState.emit(Resource.Loading())
            val result = deleteProductUseCase(productId)
            _deleteState.emit(result)
        }
    }
}
