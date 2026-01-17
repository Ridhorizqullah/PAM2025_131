package com.example.tugasakhir.view.admin

import android.widget.Toast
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
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.admin.AdminTransaksiViewModel
import com.example.tugasakhir.viewmodel.admin.TransaksiState
import java.text.NumberFormat
import java.util.Locale
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Screen Admin Transaksi
 * 
 * Untuk verifikasi pembayaran transaksi
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTransaksiScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: AdminTransaksiViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe pending transactions
    val pendingTransactions by viewModel.getPendingTransactions().observeAsState(emptyList())
    
    // Observe transaksi state
    val transaksiState by viewModel.transaksiState.collectAsState()
    
    // Handle transaksi state
    LaunchedEffect(transaksiState) {
        when (val state = transaksiState) {
            is TransaksiState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            is TransaksiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verifikasi Pembayaran") },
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
        }
    ) { paddingValues ->
        if (pendingTransactions.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Tidak Ada Transaksi Pending",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Semua transaksi sudah diverifikasi",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            // List of pending transactions
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pendingTransactions) { transaction ->
                    AdminTransactionCard(
                        transaction = transaction,
                        onApprove = { viewModel.approvePayment(transaction) },
                        onReject = { viewModel.rejectPayment(transaction, transaction.transactionId) }
                    )
                }
            }
        }
    }
}

/**
 * Komponen card untuk transaksi pending
 */
@Composable
fun AdminTransactionCard(
    transaction: Transaction,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    var showApproveDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }
    
    // Approve confirmation dialog
    if (showApproveDialog) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = false },
            title = { Text("Setujui Pembayaran") },
            text = { Text("Apakah Anda yakin ingin menyetujui pembayaran transaksi #${transaction.transactionId}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onApprove()
                        showApproveDialog = false
                    }
                ) {
                    Text("Setujui", color = AlorentOrange)
                }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
    
    // Reject confirmation dialog
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Tolak Pembayaran") },
            text = { Text("Apakah Anda yakin ingin menolak pembayaran transaksi #${transaction.transactionId}? Kamera akan kembali tersedia.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReject()
                        showRejectDialog = false
                    }
                ) {
                    Text("Tolak", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Batal")
                }
            }
        )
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
            // Transaction header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Transaksi #${transaction.transactionId}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                
                Surface(
                    color = WarningOrangeLight,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = transaction.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = WarningOrange
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Divider()
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Transaction details
            InfoRow(label = "User ID", value = transaction.userId.toString())
            Spacer(modifier = Modifier.height(8.dp))
            
            InfoRow(label = "Tanggal Sewa", value = "${transaction.startDate} s/d ${transaction.endDate}")
            Spacer(modifier = Modifier.height(8.dp))
            
            InfoRow(label = "Total Harga", value = formatter.format(transaction.totalPrice))
            Spacer(modifier = Modifier.height(8.dp))
            
            InfoRow(label = "Bukti Bayar", value = transaction.paymentProofPath)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showRejectDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ErrorRed
                    )
                ) {
                    Text("Tolak")
                }
                
                Button(
                    onClick = { showApproveDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlorentOrange,
                        contentColor = Color.White
                    )
                ) {
                    Text("Setujui")
                }
            }
        }
    }
}

/**
 * Komponen untuk menampilkan info row
 */
@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            fontSize = 14.sp,
            color = TextSecondary
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}
