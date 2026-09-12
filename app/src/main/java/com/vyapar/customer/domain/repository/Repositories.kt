package com.vyapar.customer.domain.repository

import com.vyapar.customer.domain.model.CartItem
import com.vyapar.customer.domain.model.Category
import com.vyapar.customer.domain.model.Product
import com.vyapar.customer.domain.model.Shop
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ProductRepository {
    fun getCategories(): Flow<List<Category>>
    fun getQuickPicks(): Flow<List<Product>>
    fun getEverydayEssentials(): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    fun getProductsByShop(shopId: String): Flow<List<Product>>
}

interface CartRepository {
    val cartError: StateFlow<String?>
    fun clearCartError()
    fun getCartItems(): Flow<List<CartItem>>
    suspend fun addToCart(product: Product)
    suspend fun removeFromCart(productId: String)
    suspend fun updateQuantity(productId: String, quantity: Int)
    suspend fun clearCart()
}

interface ShopRepository {
    fun getShopsNearMe(): Flow<List<Shop>>
    fun getShopById(shopId: String): Flow<Shop?>
}

interface OrderRepository {
    suspend fun placeOrder(order: com.vyapar.customer.domain.model.Order): String
    fun getOrderById(orderId: String): Flow<com.vyapar.customer.domain.model.Order?>
}
