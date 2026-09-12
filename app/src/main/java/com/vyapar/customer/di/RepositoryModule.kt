package com.vyapar.customer.di

import com.vyapar.customer.data.repository.MockCartRepository
import com.vyapar.customer.data.repository.MockProductRepository
import com.vyapar.customer.data.repository.MockShopRepository
import com.vyapar.customer.domain.repository.CartRepository
import com.vyapar.customer.domain.repository.ProductRepository
import com.vyapar.customer.domain.repository.ShopRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        mockProductRepository: MockProductRepository
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        mockCartRepository: MockCartRepository
    ): CartRepository

    @Binds
    @Singleton
    abstract fun bindShopRepository(
        mockShopRepository: MockShopRepository
    ): ShopRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        mockOrderRepository: com.vyapar.customer.data.repository.MockOrderRepository
    ): com.vyapar.customer.domain.repository.OrderRepository
}
