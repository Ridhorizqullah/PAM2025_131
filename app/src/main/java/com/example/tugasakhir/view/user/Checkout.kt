package com.example.tugasakhir.view.user

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.tugasakhir.AlorentApplication
import com.example.tugasakhir.utils.SessionManager
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.user.CheckoutState
import com.example.tugasakhir.viewmodel.user.CheckoutViewModel
import com.example.tugasakhir.viewmodel.user.KeranjangViewModel
import java.text.NumberFormat
import java.util.Locale
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*

/**
 * Screen Checkout
 * 
 * Untuk checkout item dari keranjang menjadi transaksi
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onNavigateBack: () -> Unit,
    onCheckoutSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userId = sessionManager.getUserId()
    
    // Get ViewModels
    val application = context.applicationContext as AlorentApplication
    val checkoutViewModel: CheckoutViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    val keranjangViewModel: KeranjangViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe cart items
    val cartItems by keranjangViewModel.getCartItems(userId).observeAsState(emptyList())
    
    // State untuk input
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var paymentProofPath by remember { mutableStateOf("") }
    
    // Calculate days and total
    val days = if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
        checkoutViewModel.calculateDays(startDate, endDate)
    } else 0L
    
    val totalPrice = if (days > 0) {
        cartItems.sumOf { it.dailyPrice * days }
    } else 0.0
    
    // Observe checkout state
    val checkoutState by checkoutViewModel.checkoutState.collectAsState()
    
    // Handle checkout state
    LaunchedEffect(checkoutState) {
        when (val state = checkoutState) {
            is CheckoutState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                onCheckoutSuccess()
                checkoutViewModel.resetState()
            }
            is CheckoutState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                checkoutViewModel.resetState()
            }
            else -> {}
        }
    }
    
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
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
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Item summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardSurface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Ringkasan Pesanan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.cameraName,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = formatter.format(item.dailyPrice),
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Date inputs
            Text(
                text = "Tanggal Sewa",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Date Picker States
            val datePickerStateStart = rememberDatePickerState(
                initialSelectedDateMillis = System.currentTimeMillis(),
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        return utcTimeMillis >= System.currentTimeMillis() - 86400000 // Allow today
                    }
                }
            )
            val datePickerStateEnd = rememberDatePickerState(
                initialSelectedDateMillis = System.currentTimeMillis() + 86400000, // Tomorrow
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        return utcTimeMillis >= System.currentTimeMillis() - 86400000 // Allow today
                    }
                }
            )
            
            var showStartDatePicker by remember { mutableStateOf(false) }
            var showEndDatePicker by remember { mutableStateOf(false) }
            
            // Date Formatter
            fun convertMillisToDate(millis: Long): String {
                val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                return formatter.format(java.util.Date(millis))
            }

            // Start Date Field
            OutlinedTextField(
                value = startDate,
                onValueChange = { },
                label = { Text("Tanggal Mulai") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showStartDatePicker = true },
                placeholder = { Text("Pilih tanggal mulai") },
                singleLine = true,
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showStartDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // End Date Field
            OutlinedTextField(
                value = endDate,
                onValueChange = { },
                label = { Text("Tanggal Selesai") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showEndDatePicker = true },
                placeholder = { Text("Pilih tanggal selesai") },
                singleLine = true,
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showEndDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            )

            // Start Date Picker Dialog
            if (showStartDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showStartDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerStateStart.selectedDateMillis?.let { millis ->
                                startDate = convertMillisToDate(millis)
                            }
                            showStartDatePicker = false
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showStartDatePicker = false }) {
                            Text("Batal")
                        }
                    }
                ) {
                    DatePicker(state = datePickerStateStart)
                }
            }

            // End Date Picker Dialog
            if (showEndDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showEndDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerStateEnd.selectedDateMillis?.let { millis ->
                                endDate = convertMillisToDate(millis)
                            }
                            showEndDatePicker = false
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEndDatePicker = false }) {
                            Text("Batal")
                        }
                    }
                ) {
                    DatePicker(state = datePickerStateEnd)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Calculation result
            if (days > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Jumlah Hari:", fontSize = 14.sp)
                            Text("$days hari", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Harga:", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                formatter.format(totalPrice),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlorentOrange
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Payment proof
            Text(
                text = "Bukti Pembayaran",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Image Picker Logic
            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri: Uri? ->
                uri?.let {
                    // Save image to internal storage
                    val inputStream = context.contentResolver.openInputStream(it)
                    val fileName = "payment_proof_${System.currentTimeMillis()}.jpg"
                    val file = java.io.File(context.filesDir, fileName)
                    
                    inputStream?.use { input ->
                        java.io.FileOutputStream(file).use { output ->
                            input.copyTo(output)
                        }
                    }
                    
                    paymentProofPath = file.absolutePath
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (paymentProofPath.isNotEmpty()) {
                    AsyncImage(
                        model = paymentProofPath,
                        contentDescription = "Preview Bukti Bayar",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Gray),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = { 
                        launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (paymentProofPath.isEmpty()) "Upload Bukti Pembayaran" else "Ganti Foto")
                }
                
                if (paymentProofPath.isEmpty()) {
                    Text(
                        text = "*Wajib upload bukti transfer",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Checkout button
            Button(
                onClick = {
                    val cartData = cartItems.map { it.cameraId to it.dailyPrice }
                    checkoutViewModel.checkout(
                        userId = userId,
                        cartItems = cartData,
                        startDate = startDate,
                        endDate = endDate,
                        paymentProofPath = paymentProofPath
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = checkoutState !is CheckoutState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AlorentOrange,
                    contentColor = Color.White
                )
            ) {
                if (checkoutState is CheckoutState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Konfirmasi Checkout", fontSize = 16.sp)
                }
            }
        }
    }
}
