package com.example.tugasakhir.view.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.tugasakhir.room.entity.Transaction
import com.example.tugasakhir.utils.SessionManager
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.user.RiwayatViewModel
import java.text.NumberFormat
import java.util.Locale
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Screen Riwayat Transaksi
 * 
 * Menampilkan riwayat transaksi user
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatTransaksiScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToKeranjang: () -> Unit,
    onNavigateToProfil: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userId = sessionManager.getUserId()
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: RiwayatViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe transactions
    val transactions by viewModel.getTransactionHistory(userId).observeAsState(emptyList())
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Transaksi") },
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
            UserBottomNavBar(
                currentRoute = "riwayat",
                onNavigateToHome = onNavigateToHome,
                onNavigateToKeranjang = onNavigateToKeranjang,
                onNavigateToRiwayat = { /* Already on Riwayat */ },
                onNavigateToProfil = onNavigateToProfil
            )
        }
    ) { paddingValues ->
        if (transactions.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Belum Ada Transaksi",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Riwayat transaksi Anda akan muncul di sini",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            // List of transactions
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(transactions) { transaction ->
                    TransactionCard(transaction = transaction)
                }
            }
        }
    }
}

/**
 * Komponen card untuk transaksi
 */
@Composable
fun TransactionCard(
    transaction: Transaction,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    
    // Warna status
    val statusColor = when (transaction.status) {
        "MENUNGGU" -> WarningOrange
        "LUNAS" -> SuccessGreen
        "BATAL" -> ErrorRed
        else -> TextSecondary
    }
    
    val statusBgColor = when (transaction.status) {
        "MENUNGGU" -> WarningOrangeLight
        "LUNAS" -> SuccessGreenLight
        "BATAL" -> ErrorRedLight
        else -> Grey100
    }
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Transaction ID
            Text(
                text = "Transaksi #${transaction.transactionId}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Divider()
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Dates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Tanggal Sewa:",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "${transaction.startDate} s/d ${transaction.endDate}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Total price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total:",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Text(
                    text = formatter.format(transaction.totalPrice),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlorentOrange
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Status
            Surface(
                color = statusBgColor,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = transaction.status,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = statusColor
                )
            }
        }
    }
}
