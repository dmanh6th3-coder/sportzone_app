package com.devpro.sportzone.feature.customer.cart.data.repository

import com.devpro.sportzone.core.database.dao.CartDao
import com.devpro.sportzone.core.database.entity.CartItemEntity
import com.devpro.sportzone.feature.customer.cart.domain.model.CartItem
import com.devpro.sportzone.feature.customer.cart.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao
) : CartRepository {

    override fun getCartItems(): Flow<List<CartItem>> {
        return cartDao.getAllCartItems().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addToCart(item: CartItem) {
        val existing = cartDao.getItemById(item.id)
        val newQuantity = (existing?.quantity ?: 0) + item.quantity
        cartDao.upsertCartItem(item.toEntity().copy(quantity = newQuantity))
    }

    override suspend fun removeFromCart(item: CartItem) {
        cartDao.deleteCartItem(item.toEntity())
    }

    override suspend fun updateQuantity(itemId: String, quantity: Int) {
        val existing = cartDao.getItemById(itemId)
        existing?.let {
            cartDao.upsertCartItem(it.copy(quantity = quantity))
        }
    }

    override suspend fun clearCart() {
        cartDao.clearAll()
    }

    private fun CartItemEntity.toDomain() = CartItem(id, name, price, quantity, imageUrl, variantInfo)
    private fun CartItem.toEntity() = CartItemEntity(id, name, price, quantity, imageUrl, variantInfo)
}
