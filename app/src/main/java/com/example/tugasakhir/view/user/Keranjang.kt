package com.example.tugasakhir.view.user

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugasakhir.AlorentApplication
import com.example.tugasakhir.room.dao.CartWithCamera
import com.example.tugasakhir.utils.SessionManager
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.user.CartOperationState
import com.example.tugasakhir.viewmodel.user.KeranjangViewModel
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import java.text.NumberFormat
import java.util.Locale

/**
 * Screen Keranjang
 * 
 * Menampilkan item dalam keranjang dan tombol checkout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeranjangScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCheckout: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToRiwayat: () -> Unit,
    onNavigateToProfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userId = sessionManager.getUserId()
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: KeranjangViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe cart items
    val cartItems by viewModel.getCartItems(userId).observeAsState(emptyList())
    
    // Observe cart operation state
    val cartState by viewModel.cartOperationState.collectAsState()
    
    // Handle cart state
    LaunchedEffect(cartState) {
        when (val state = cartState) {
            is CartOperationState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            is CartOperationState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }
    
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keranjang") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AlorentOrange,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Column {
                if (cartItems.isNotEmpty()) {
                    Surface(
                        shadowElevation = 8.dp,
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Button(
                                onClick = onNavigateToCheckout,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AlorentOrange,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Lanjut ke Checkout", fontSize = 16.sp)
                            }
                        }
                    }
                }
                UserBottomNavBar(
                    currentRoute = "keranjang",
                    onNavigateToHome = onNavigateToHome,
                    onNavigateToKeranjang = { /* Already on Keranjang */ },
                    onNavigateToRiwayat = onNavigateToRiwayat,
                    onNavigateToProfil = onNavigateToProfil
                )
            }
        }
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Keranjang Kosong",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tambahkan kamera dari katalog",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            // List of cart items
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems) { item ->
                    CartItemCard(
                        item = item,
                        formatter = formatter,
                        onDelete = {
                            viewModel.removeFromCart(item.cartId, item.userId, item.cameraId)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Komponen card untuk item keranjang
 */
@Composable
fun CartItemCard(
    item: CartWithCamera,
    formatter: NumberFormat,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.cameraName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "${formatter.format(item.dailyPrice)} / hari",
                    fontSize = 14.sp,
                    color = AlorentOrange
                )
            }
            
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = ErrorRed
                )
            }
        }
    }
}
