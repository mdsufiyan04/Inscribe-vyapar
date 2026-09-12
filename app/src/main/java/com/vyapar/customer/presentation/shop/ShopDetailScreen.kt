package com.vyapar.customer.presentation.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.SubcomposeAsyncImage
import com.vyapar.customer.core.components.CartBar
import com.vyapar.customer.core.components.ProductCard
import com.vyapar.customer.core.components.VyaparSearchBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCart: () -> Unit,
    viewModel: ShopDetailViewModel = hiltViewModel()
) {
    val shop by viewModel.shop.collectAsState()
    val products by viewModel.products.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val cartError by viewModel.cartError.collectAsState()
    
    val totalItems = cartItems.sumOf { it.quantity }
    val totalPrice = cartItems.sumOf { it.product.price * it.quantity }
    
    val snackbarHostState = androidx.compose.runtime.remember { SnackbarHostState() }

    LaunchedEffect(cartError) {
        if (cartError != null) {
            snackbarHostState.showSnackbar(cartError!!, duration = SnackbarDuration.Short)
            viewModel.clearCartError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(shop?.name ?: "Shop") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (totalItems > 0) {
                CartBar(
                    itemCount = totalItems,
                    totalPrice = totalPrice,
                    onViewCartClick = onNavigateToCart,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        if (shop == null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                // Shop Header
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    SubcomposeAsyncImage(
                        model = shop!!.imageUrl,
                        contentDescription = shop!!.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = shop!!.name, style = MaterialTheme.typography.titleLarge)
                        if (shop!!.tagline != null) {
                            Text(text = shop!!.tagline!!, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (shop!!.isOpen) Color(0xFF4CAF50) else Color.Red,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (shop!!.isOpen) "OPEN" else "CLOSED",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                
                VyaparSearchBar(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), onClick = {})
                
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(products) { product ->
                        val cartQuantity = cartItems.find { it.product.id == product.id }?.quantity ?: 0
                        ProductCard(
                            product = product,
                            cartQuantity = cartQuantity,
                            onAddClick = { viewModel.addToCart(product) },
                            onIncrement = { viewModel.incrementQuantity(product.id) },
                            onDecrement = { viewModel.decrementQuantity(product.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    // Spacer for bottom cart bar
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}
