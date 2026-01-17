package com.example.tugasakhir.view.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.tugasakhir.room.entity.Camera
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.admin.AdminKameraViewModel
import com.example.tugasakhir.viewmodel.admin.KameraState
import java.text.NumberFormat
import java.util.Locale
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Screen Admin Kamera List
 * 
 * Menampilkan semua kamera dengan opsi edit dan hapus
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminKameraListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int?) -> Unit, // null untuk tambah, ID untuk edit
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: AdminKameraViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe cameras
    val cameras by viewModel.getAllCameras().observeAsState(emptyList())
    
    // Observe kamera state
    val kameraState by viewModel.kameraState.collectAsState()
    
    // Handle kamera state
    LaunchedEffect(kameraState) {
        when (val state = kameraState) {
            is KameraState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            is KameraState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelola Kamera") },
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToForm(null) },
                containerColor = AlorentOrange
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kamera")
            }
        }
    ) { paddingValues ->
        if (cameras.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Belum Ada Kamera",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tambahkan kamera dengan tombol + di bawah",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            // List of cameras
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cameras) { camera ->
                    AdminCameraCard(
                        camera = camera,
                        onEdit = { onNavigateToForm(camera.cameraId) },
                        onDelete = { viewModel.deleteCamera(camera) }
                    )
                }
            }
        }
    }
}

/**
 * Komponen card untuk kamera (admin)
 */
@Composable
fun AdminCameraCard(
    camera: Camera,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Kamera") },
            text = { Text("Apakah Anda yakin ingin menghapus ${camera.cameraName}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = camera.cameraName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = "${formatter.format(camera.dailyPrice)} / hari",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = AlorentOrange
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Surface(
                        color = if (camera.status == "TERSEDIA") 
                            SuccessGreenLight 
                        else 
                            ErrorRedLight,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (camera.status == "TERSEDIA") "Tersedia" else "Disewa",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (camera.status == "TERSEDIA") 
                                SuccessGreen 
                            else 
                                ErrorRed
                        )
                    }
                }
                
                // Action buttons
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = AlorentOrange
                        )
                    }
                    
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = ErrorRed
                        )
                    }
                }
            }
        }
    }
}
