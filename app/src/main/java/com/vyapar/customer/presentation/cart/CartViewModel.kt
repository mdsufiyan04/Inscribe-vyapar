package com.vyapar.customer.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vyapar.customer.domain.model.CartItem
import com.vyapar.customer.domain.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    val cartItems: StateFlow<List<CartItem>> = cartRepository.getCartItems()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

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
}
