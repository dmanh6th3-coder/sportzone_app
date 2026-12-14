package com.devpro.sportzone.feature.customer.cart.di

import com.devpro.sportzone.feature.customer.cart.data.repository.CartRepositoryImpl
import com.devpro.sportzone.feature.customer.cart.domain.repository.CartRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CartModule {

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        cartRepositoryImpl: CartRepositoryImpl
    ): CartRepository
}
