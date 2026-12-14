package com.devpro.sportzone.di

import android.content.Context
import androidx.room.Room
import com.devpro.sportzone.core.database.AppDatabase
import com.devpro.sportzone.core.database.dao.CartDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "sportzone_db_v3"
        )
        .fallbackToDestructiveMigration() // Tránh crash khi thay đổi schema (như tên bảng)
        .build()
    }

    @Provides
    @Singleton
    fun provideCartDao(database: AppDatabase): CartDao {
        return database.cartDao()
    }
}
