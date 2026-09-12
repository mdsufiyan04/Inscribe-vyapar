package com.vyapar.customer.presentation.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vyapar.customer.domain.model.PaymentMethod

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onNavigateBack: () -> Unit,
    onNavigateToOrderTracking: (String) -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel()
) {
    val address by viewModel.address.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = { viewModel.placeOrder(onNavigateToOrderTracking) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = address.isNotBlank()
                ) {
                    Text("Place Order")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("Delivery Address", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = address,
                onValueChange = { viewModel.updateAddress(it) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter your full address") },
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = paymentMethod == PaymentMethod.COD,
                        onClick = { viewModel.updatePaymentMethod(PaymentMethod.COD) }
                    )
                    Text("Cash on Delivery")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = paymentMethod == PaymentMethod.UPI,
                        onClick = { viewModel.updatePaymentMethod(PaymentMethod.UPI) }
                    )
                    Text("UPI")
                }
            }
        }
    }
}
