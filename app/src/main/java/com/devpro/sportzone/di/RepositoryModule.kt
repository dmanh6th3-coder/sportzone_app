package com.devpro.sportzone.di

import com.devpro.sportzone.core.data.repository.BannerRepositoryImpl
import com.devpro.sportzone.core.data.repository.OrderRepositoryImpl
import com.devpro.sportzone.core.data.repository.ProductRepositoryImpl
import com.devpro.sportzone.core.data.repository.UserRepositoryImpl
import com.devpro.sportzone.core.domain.repository.BannerRepository
import com.devpro.sportzone.core.domain.repository.OrderRepository
import com.devpro.sportzone.core.domain.repository.ProductRepository
import com.devpro.sportzone.core.domain.repository.UserRepository
import com.devpro.sportzone.feature.customer.notification.data.repository.NotificationRepositoryImpl
import com.devpro.sportzone.feature.customer.notification.domain.repository.NotificationRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
@Suppress("unused")
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        productRepositoryImpl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        orderRepositoryImpl: OrderRepositoryImpl
    ): OrderRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindBannerRepository(
        bannerRepositoryImpl: BannerRepositoryImpl
    ): BannerRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: NotificationRepositoryImpl
    ): NotificationRepository

    companion object {
        @Provides
        @Singleton
        fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
    }
}
