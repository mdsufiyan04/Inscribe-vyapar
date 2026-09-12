package com.vyapar.customer.di

import com.vyapar.customer.data.repository.MockCartRepository
import com.vyapar.customer.data.repository.OrderRepositoryImpl
import com.vyapar.customer.data.repository.ProductRepositoryImpl
import com.vyapar.customer.data.repository.ShopRepositoryImpl
import com.vyapar.customer.domain.repository.CartRepository
import com.vyapar.customer.domain.repository.OrderRepository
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
        productRepositoryImpl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        cartRepositoryImpl: MockCartRepository
    ): CartRepository
    
    @Binds
    @Singleton
    abstract fun bindShopRepository(
        shopRepositoryImpl: ShopRepositoryImpl
    ): ShopRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        orderRepositoryImpl: OrderRepositoryImpl
    ): OrderRepository
}
