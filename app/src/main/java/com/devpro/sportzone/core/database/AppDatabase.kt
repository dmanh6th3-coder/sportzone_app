package com.devpro.sportzone.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.devpro.sportzone.core.database.dao.CartDao
import com.devpro.sportzone.core.database.entity.CartItemEntity

@Database(entities = [CartItemEntity::class], version = 4)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
}
