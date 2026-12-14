package com.devpro.sportzone.feature.customer.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devpro.sportzone.core.common.Resource
import com.devpro.sportzone.core.domain.usecase.GetProductsUseCase
import com.devpro.sportzone.core.domain.usecase.banner.GetBannerUseCase
import com.devpro.sportzone.feature.customer.product.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase,
    private val getBannerUseCase: GetBannerUseCase
) : ViewModel() {

    private val _productsState = MutableStateFlow<Resource<List<Product>>>(Resource.Loading())
    val productsState: StateFlow<Resource<List<Product>>> = _productsState.asStateFlow()

    private val _bannerUrl = MutableStateFlow<String?>(null)
    val bannerUrl: StateFlow<String?> = _bannerUrl.asStateFlow()

    init {
        fetchProducts()
        fetchBanner()
    }

    private fun fetchBanner() {
        viewModelScope.launch {
            getBannerUseCase().collect { resource ->
                if (resource is Resource.Success) {
                    _bannerUrl.value = resource.data
                }
            }
        }
    }

    fun fetchProducts(category: String? = null) {
        viewModelScope.launch {
            getProductsUseCase(category).collect {
                _productsState.value = it
            }
        }
    }
}
