package com.vyapar.customer.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vyapar.customer.domain.model.Order
import com.vyapar.customer.domain.model.OrderStatus
import com.vyapar.customer.domain.model.PaymentMethod
import com.vyapar.customer.domain.repository.CartRepository
import com.vyapar.customer.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _address = MutableStateFlow("")
    val address: StateFlow<String> = _address

    private val _paymentMethod = MutableStateFlow(PaymentMethod.COD)
    val paymentMethod: StateFlow<PaymentMethod> = _paymentMethod

    fun updateAddress(newAddress: String) {
        _address.value = newAddress
    }

    fun updatePaymentMethod(method: PaymentMethod) {
        _paymentMethod.value = method
    }

    fun placeOrder(onOrderPlaced: (String) -> Unit) {
        viewModelScope.launch {
            val cartItems = cartRepository.getCartItems().first()
            if (cartItems.isEmpty()) return@launch

            val subtotal = cartItems.sumOf { it.product.price * it.quantity }
            val deliveryFee = 20.0
            val totalAmount = subtotal + deliveryFee
            val firstProduct = cartItems.first().product
            
            val order = Order(
                id = UUID.randomUUID().toString(),
                shopId = firstProduct.shopId,
                shopName = firstProduct.shopName,
                shopImageUrl = null, // Or lookup via shopRepository if needed
                items = cartItems,
                subtotal = subtotal,
                deliveryFee = deliveryFee,
                totalAmount = totalAmount,
                deliveryAddress = _address.value,
                paymentMethod = _paymentMethod.value,
                status = OrderStatus.INCOMING
            )

            val orderId = orderRepository.placeOrder(order)
            cartRepository.clearCart()
            onOrderPlaced(orderId)
        }
    }
}
