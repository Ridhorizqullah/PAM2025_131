package com.example.tugasakhir.view.user

import android.widget.Toast
import androidx.compose.foundation.layout.*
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
import com.example.tugasakhir.utils.SessionManager
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.user.CartOperationState
import com.example.tugasakhir.viewmodel.user.KatalogViewModel
import com.example.tugasakhir.viewmodel.user.KeranjangViewModel
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.rememberAsyncImagePainter
import java.io.File
import androidx.compose.material.icons.filled.CameraAlt

/**
 * Screen Detail Kamera
 * 
 * Menampilkan detail kamera dan tombol tambah ke keranjang
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailKameraScreen(
    cameraId: Int,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userId = sessionManager.getUserId()
    
    // Get ViewModels
    val application = context.applicationContext as AlorentApplication
    val katalogViewModel: KatalogViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    val keranjangViewModel: KeranjangViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe camera data
    val camera by katalogViewModel.getCameraById(cameraId).observeAsState()
    
    // Observe cart operation state
    val cartState by keranjangViewModel.cartOperationState.collectAsState()
    
    // Handle cart state
    LaunchedEffect(cartState) {
        when (val state = cartState) {
            is CartOperationState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                keranjangViewModel.resetState()
            }
            is CartOperationState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                keranjangViewModel.resetState()
            }
            else -> {}
        }
    }
    
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Kamera") },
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
        camera?.let { cam ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Camera info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Product Image
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AlorentOrangeLight),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                // Priority 1: Drawable resource
                                cam.imageResId != 0 -> {
                                    Image(
                                        painter = painterResource(id = cam.imageResId),
                                        contentDescription = cam.cameraName,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                // Priority 2: Uploaded file path
                                cam.imagePath != null && File(cam.imagePath).exists() -> {
                                    Image(
                                        painter = rememberAsyncImagePainter(File(cam.imagePath)),
                                        contentDescription = cam.cameraName,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                // Priority 3: Fallback to camera icon
                                else -> {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Camera image",
                                        modifier = Modifier.size(100.dp),
                                        tint = AlorentOrange
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Text(
                            text = cam.cameraName,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Divider()
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Price
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Harga Sewa:",
                                fontSize = 16.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "${formatter.format(cam.dailyPrice)} / hari",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlorentOrange
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Status:",
                                fontSize = 16.sp,
                                color = TextSecondary
                            )
                            Surface(
                                color = if (cam.status == "TERSEDIA") 
                                    SuccessGreenLight 
                                else 
                                    ErrorRedLight,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (cam.status == "TERSEDIA") "Tersedia" else "Disewa",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (cam.status == "TERSEDIA") 
                                        SuccessGreen 
                                    else 
                                        ErrorRed
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Add to cart button
                Button(
                    onClick = {
                        keranjangViewModel.addToCart(userId, cam.cameraId)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = cam.status == "TERSEDIA" && cartState !is CartOperationState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlorentOrange,
                        contentColor = Color.White
                    )
                ) {
                    if (cartState is CartOperationState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = if (cam.status == "TERSEDIA") 
                                "Tambah ke Keranjang" 
                            else 
                                "Tidak Tersedia",
                            fontSize = 16.sp
                        )
                    }
                }
            }
        } ?: run {
            // Loading state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
