package com.vyapar.customer.data.repository

import com.vyapar.customer.domain.model.CartItem
import com.vyapar.customer.domain.model.Category
import com.vyapar.customer.domain.model.Product
import com.vyapar.customer.domain.model.Shop
import com.vyapar.customer.domain.repository.CartRepository
import com.vyapar.customer.domain.repository.ProductRepository
import com.vyapar.customer.domain.repository.ShopRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockShopRepository @Inject constructor() : ShopRepository {
    private val shops = listOf(
        Shop(
            id = "11111111-1111-1111-1111-111111111111",
            name = "Kumar Grocery",
            imageUrl = "https://loremflickr.com/400/300/shop,store/all",
            distanceKm = 1.2,
            isOpen = true,
            tagline = "Trusted since 2015"
        ),
        Shop(
            id = "22222222-2222-2222-2222-222222222222",
            name = "FreshMart Express",
            imageUrl = "https://loremflickr.com/400/300/supermarket,store/all",
            distanceKm = 2.5,
            isOpen = true,
            tagline = "Fresh everyday"
        )
    )

    override fun getShopsNearMe(): Flow<List<Shop>> = flowOf(shops)

    override fun getShopById(shopId: String): Flow<Shop?> = flowOf(shops.find { it.id == shopId })
}

@Singleton
class MockProductRepository @Inject constructor() : ProductRepository {
    private val categories = listOf(
        Category("1", "Grocery", "https://cdn-icons-png.flaticon.com/512/3724/3724720.png"),
        Category("2", "Dairy & Breakfast", "https://cdn-icons-png.flaticon.com/512/869/869599.png"),
        Category("3", "Fruits & Veggies", "https://cdn-icons-png.flaticon.com/512/1651/1651918.png"),
        Category("4", "Snacks", "https://cdn-icons-png.flaticon.com/512/2553/2553642.png"),
        Category("5", "Beverages", "https://cdn-icons-png.flaticon.com/512/1047/1047503.png"),
        Category("6", "Personal Care", "https://cdn-icons-png.flaticon.com/512/2000/2000889.png")
    )

    private val defaultShopId = "11111111-1111-1111-1111-111111111111"
    private val defaultShopName = "Kumar Grocery"
    
    // Add one product from another shop to test cart guard
    private val altShopId = "22222222-2222-2222-2222-222222222222"
    private val altShopName = "FreshMart Express"

    private val products = listOf(
        Product("101", "Amul Taaza Milk", "Amul", "500 ml", 27.0, 28.0, 3, "2", "https://loremflickr.com/200/200/milk,carton/all", defaultShopId, defaultShopName),
        Product("102", "Aashirvaad Atta", "Aashirvaad", "5 kg", 240.0, 260.0, 7, "1", "https://loremflickr.com/200/200/flour,bag/all", defaultShopId, defaultShopName),
        Product("103", "Maggi 2-Minute Noodles", "Nestle", "140 g", 28.0, 30.0, null, "4", "https://loremflickr.com/200/200/noodles,packet/all", defaultShopId, defaultShopName),
        Product("104", "Tata Salt", "Tata", "1 kg", 24.0, 25.0, 4, "1", "https://loremflickr.com/200/200/salt,packet/all", defaultShopId, defaultShopName),
        Product("105", "Britannia Good Day", "Britannia", "250 g", 45.0, 50.0, 10, "4", "https://loremflickr.com/200/200/cookies,biscuits/all", defaultShopId, defaultShopName),
        Product("106", "Surf Excel Easy Wash", "Surf Excel", "1 kg", 125.0, 135.0, 7, "6", "https://loremflickr.com/200/200/detergent,soap/all", defaultShopId, defaultShopName),
        Product("107", "Fortune Sunflower Oil", "Fortune", "1 L", 145.0, 175.0, 17, "1", "https://loremflickr.com/200/200/oil,bottle/all", defaultShopId, defaultShopName),
        Product("108", "Coca-Cola", "Coca-Cola", "750 ml", 40.0, 40.0, null, "5", "https://loremflickr.com/200/200/cola,bottle/all", altShopId, altShopName),
        Product("109", "India Gate Basmati Rice", "India Gate", "1 kg", 120.0, 150.0, 20, "1", "https://loremflickr.com/200/200/rice,bag/all", altShopId, altShopName)
    )

    override fun getCategories(): Flow<List<Category>> = flowOf(categories)

    override fun getQuickPicks(): Flow<List<Product>> = flowOf(
        products.filter { it.id in listOf("101", "103", "108", "105", "107") }
    )

    override fun getEverydayEssentials(): Flow<List<Product>> = flowOf(
        products.filter { it.id in listOf("102", "104", "106", "109", "101") }
    )

    override fun searchProducts(query: String): Flow<List<Product>> = flowOf(
        products.filter { it.name.contains(query, ignoreCase = true) || it.brand.contains(query, ignoreCase = true) }
    )

    override fun getProductsByShop(shopId: String): Flow<List<Product>> = flowOf(
        products.filter { it.shopId == shopId }
    )
}

@Singleton
class MockCartRepository @Inject constructor() : CartRepository {
    private val cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    
    private val _cartError = MutableStateFlow<String?>(null)
    override val cartError: StateFlow<String?> = _cartError

    override fun clearCartError() {
        _cartError.value = null
    }

    override fun getCartItems(): Flow<List<CartItem>> = cartItems

    override suspend fun addToCart(product: Product) {
        val current = cartItems.value.toMutableList()
        
        // Cart Shop Guard
        if (current.isNotEmpty() && current.first().product.shopId != product.shopId) {
            _cartError.value = "Your cart has items from another shop — clear cart to add this?"
            return
        }

        val existing = current.find { it.product.id == product.id }
        if (existing != null) {
            val index = current.indexOf(existing)
            current[index] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(CartItem(product, 1))
        }
        cartItems.value = current
    }

    override suspend fun removeFromCart(productId: String) {
        val current = cartItems.value.toMutableList()
        current.removeAll { it.product.id == productId }
        cartItems.value = current
        if (cartItems.value.isEmpty()) {
            _cartError.value = null
        }
    }

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId)
            return
        }
        val current = cartItems.value.toMutableList()
        val existing = current.find { it.product.id == productId }
        if (existing != null) {
            val index = current.indexOf(existing)
            current[index] = existing.copy(quantity = quantity)
            cartItems.value = current
        }
    }

    override suspend fun clearCart() {
        cartItems.value = emptyList()
        _cartError.value = null
    }
}

@Singleton
class MockOrderRepository @Inject constructor() : com.vyapar.customer.domain.repository.OrderRepository {
    private val orders = MutableStateFlow<List<com.vyapar.customer.domain.model.Order>>(emptyList())
    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default)

    override suspend fun placeOrder(order: com.vyapar.customer.domain.model.Order): String {
        val current = orders.value.toMutableList()
        current.add(order)
        orders.value = current
        simulateOrderProgress(order.id)
        return order.id
    }

    override fun getOrderById(orderId: String): Flow<com.vyapar.customer.domain.model.Order?> {
        return kotlinx.coroutines.flow.flow {
            orders.collect { list ->
                emit(list.find { it.id == orderId })
            }
        }
    }

    private fun simulateOrderProgress(orderId: String) {
        scope.launch {
            val statuses = com.vyapar.customer.domain.model.OrderStatus.values()
            for (i in 1 until statuses.size) {
                kotlinx.coroutines.delay(4000) // Advance every 4 seconds
                val currentOrders = orders.value.toMutableList()
                val index = currentOrders.indexOfFirst { it.id == orderId }
                if (index != -1) {
                    val order = currentOrders[index]
                    currentOrders[index] = order.copy(status = statuses[i])
                    orders.value = currentOrders
                }
            }
        }
    }
}
