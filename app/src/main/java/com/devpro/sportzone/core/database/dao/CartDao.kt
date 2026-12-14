package com.devpro.sportzone.core.database.dao

import androidx.room.*
import com.devpro.sportzone.core.database.entity.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_table")
    fun getAllCartItems(): Flow<List<CartItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Delete
    suspend fun deleteCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_table")
    suspend fun clearAll()

    @Query("SELECT * FROM cart_table WHERE id = :itemId")
    suspend fun getItemById(itemId: String): CartItemEntity?
}
