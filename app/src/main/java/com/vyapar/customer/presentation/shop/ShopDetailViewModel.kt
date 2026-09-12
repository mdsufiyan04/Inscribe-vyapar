package com.vyapar.customer.presentation.shop

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vyapar.customer.domain.model.CartItem
import com.vyapar.customer.domain.model.Category
import com.vyapar.customer.domain.model.Product
import com.vyapar.customer.domain.model.Shop
import com.vyapar.customer.domain.repository.CartRepository
import com.vyapar.customer.domain.repository.ProductRepository
import com.vyapar.customer.domain.repository.ShopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShopDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val shopRepository: ShopRepository,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val shopId: String = checkNotNull(savedStateHandle["shopId"])

    private val _shop = MutableStateFlow<Shop?>(null)
    val shop: StateFlow<Shop?> = _shop

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    val categories: StateFlow<List<Category>> = productRepository.getCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val cartItems: StateFlow<List<CartItem>> = cartRepository.getCartItems()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        
    val cartError: StateFlow<String?> = cartRepository.cartError
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    init {
        viewModelScope.launch {
            shopRepository.getShopById(shopId).collectLatest { s ->
                _shop.value = s
            }
        }
        viewModelScope.launch {
            productRepository.getProductsByShop(shopId).collectLatest { p ->
                _products.value = p
            }
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            cartRepository.addToCart(product)
        }
    }

    fun incrementQuantity(productId: String) {
        val item = cartItems.value.find { it.product.id == productId }
        if (item != null) {
            viewModelScope.launch {
                cartRepository.updateQuantity(productId, item.quantity + 1)
            }
        }
    }

    fun decrementQuantity(productId: String) {
        val item = cartItems.value.find { it.product.id == productId }
        if (item != null) {
            viewModelScope.launch {
                cartRepository.updateQuantity(productId, item.quantity - 1)
            }
        }
    }
    
    fun clearCartError() {
        cartRepository.clearCartError()
    }
}
