package com.example.tugasakhir.view.user

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugasakhir.AlorentApplication
import com.example.tugasakhir.room.entity.Camera
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.user.KatalogViewModel
// Import Alorent Brand Colors dari theme
import com.example.tugasakhir.ui.theme.*
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import java.io.File


/**
 * Screen Katalog Kamera
 * 
 * Menampilkan daftar kamera yang tersedia untuk disewa dengan Material Design 3
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogKameraScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: KatalogViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe available cameras
    val allCameras by viewModel.availableCameras.observeAsState(emptyList())
    
    // Search state
    var searchQuery by remember { mutableStateOf("") }
    
    // Filter cameras based on search query
    val filteredCameras = remember(allCameras, searchQuery) {
        if (searchQuery.isBlank()) {
            allCameras
        } else {
            allCameras.filter { camera ->
                camera.cameraName.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = "Katalog Kamera",
                        fontWeight = FontWeight.Medium,
                        fontSize = 20.sp
                    ) 
                },
                actions = {
                    IconButton(onClick = { /* Navigate to profile */ }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profil pengguna",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AlorentOrange,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            SearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            
            // Camera List or Empty State
            if (filteredCameras.isEmpty()) {
                EmptyState(
                    message = if (searchQuery.isBlank()) {
                        "Belum ada kamera tersedia"
                    } else {
                        "Tidak ada kamera yang cocok dengan pencarian"
                    }
                )
            } else {
                LazyColumn(
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredCameras) { camera ->
                        CameraCard(
                            camera = camera,
                            onClick = { onNavigateToDetail(camera.cameraId) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Search Bar Component
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        placeholder = { 
            Text(
                text = "Cari kamera...",
                color = TextSecondary,
                fontSize = 16.sp
            ) 
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Cari",
                tint = TextSecondary
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AlorentOrangeLight,
            unfocusedBorderColor = AlorentOrangeLight,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = AlorentOrange
        ),
        shape = RoundedCornerShape(24.dp),
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(
            fontSize = 16.sp,
            color = TextPrimary
        )
    )
}

/**
 * Empty State Component
 */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                tint = Grey300
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = message,
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/**
 * Camera Card Component - Material Design 3 Style
 */
@Composable
fun CameraCard(
    camera: Camera,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    val isAvailable = camera.status == "TERSEDIA"
    
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Camera Image
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AlorentOrangeLight),
                contentAlignment = Alignment.Center
            ) {
                when {
                    // Priority 1: Drawable resource
                    camera.imageResId != 0 -> {
                        Image(
                            painter = painterResource(id = camera.imageResId),
                            contentDescription = camera.cameraName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    // Priority 2: Uploaded file path
                    camera.imagePath != null && File(camera.imagePath).exists() -> {
                        Image(
                            painter = rememberAsyncImagePainter(File(camera.imagePath)),
                            contentDescription = camera.cameraName,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    // Priority 3: Fallback to camera icon
                    else -> {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Camera image",
                            modifier = Modifier.size(48.dp),
                            tint = AlorentOrange
                        )
                    }
                }
            }
            
            // Camera Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Camera Name
                Text(
                    text = camera.cameraName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Price
                Text(
                    text = "${formatter.format(camera.dailyPrice)} / hari",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = AlorentOrange
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Status Badge and Stock Info
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (isAvailable) SuccessGreenLight else ErrorRedLight,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Status Dot
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isAvailable) SuccessGreen else ErrorRed)
                            )
                            
                            Text(
                                text = if (isAvailable) "Tersedia" else "Disewa",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isAvailable) SuccessGreen else ErrorRed
                            )
                        }
                    }
                    
                    // Stock Quantity Info (only show if available)
                    if (isAvailable && camera.quantity > 0) {
                        Text(
                            text = if (camera.quantity == 1) "Sisa 1 unit" else "Tersedia: ${camera.quantity} unit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (camera.quantity <= 2) WarningOrange else TextSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Detail Button
                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlorentOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text(
                        text = "Detail",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
