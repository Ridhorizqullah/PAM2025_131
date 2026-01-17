package com.example.tugasakhir.view.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.tugasakhir.AlorentApplication
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.admin.AdminKameraViewModel
import com.example.tugasakhir.viewmodel.admin.KameraState
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color
import java.io.File
import java.io.FileOutputStream

/**
 * Screen Admin Kamera Form
 * 
 * Form untuk tambah atau edit kamera
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminKameraFormScreen(
    cameraId: Int?, // null = tambah, ada ID = edit
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEditMode = cameraId != null
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: AdminKameraViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // State untuk input
    var cameraName by remember { mutableStateOf("") }
    var dailyPrice by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("TERSEDIA") }
    var expanded by remember { mutableStateOf(false) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imagePath by remember { mutableStateOf("") }
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageUri = it
            // Copy image to internal storage
            try {
                val inputStream = context.contentResolver.openInputStream(it)
                val fileName = "camera_${System.currentTimeMillis()}.jpg"
                val file = File(context.filesDir, fileName)
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()
                imagePath = file.absolutePath
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal menyimpan gambar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    // Observe camera data jika edit mode
    val camera = if (isEditMode) {
        viewModel.getCameraById(cameraId!!).observeAsState().value
    } else null
    
    // Load data saat edit mode
    LaunchedEffect(camera) {
        camera?.let {
            cameraName = it.cameraName
            dailyPrice = it.dailyPrice.toString()
            quantity = it.quantity.toString()
            status = it.status
            imagePath = it.imagePath ?: ""
            if (imagePath.isNotEmpty()) {
                imageUri = Uri.fromFile(File(imagePath))
            }
        }
    }
    
    // Observe kamera state
    val kameraState by viewModel.kameraState.collectAsState()
    
    // Handle kamera state
    LaunchedEffect(kameraState) {
        when (val state = kameraState) {
            is KameraState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                onNavigateBack()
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
                title = { Text(if (isEditMode) "Edit Kamera" else "Tambah Kamera") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isEditMode) "Edit Data Kamera" else "Tambah Kamera Baru",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = AlorentOrange
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Camera name field
            OutlinedTextField(
                value = cameraName,
                onValueChange = { cameraName = it },
                label = { Text("Nama Kamera") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Canon EOS 90D") },
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Daily price field
            OutlinedTextField(
                value = dailyPrice,
                onValueChange = { dailyPrice = it },
                label = { Text("Harga Sewa per Hari") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("150000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                supportingText = { Text("Masukkan angka tanpa titik atau koma") }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Quantity field
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Jumlah Unit/Stok") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("3") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                supportingText = { Text("Berapa unit kamera yang tersedia?") }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Image picker section
            Text(
                text = "Gambar Produk",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, AlorentOrangeLight, RoundedCornerShape(12.dp))
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "Preview gambar produk",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Tambah gambar",
                            modifier = Modifier.size(48.dp),
                            tint = AlorentOrange
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap untuk pilih gambar",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Status dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = status,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("TERSEDIA") },
                        onClick = {
                            status = "TERSEDIA"
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("DISEWA") },
                        onClick = {
                            status = "DISEWA"
                            expanded = false
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Submit button
            Button(
                onClick = {
                    if (isEditMode && camera != null) {
                        viewModel.updateCamera(camera, cameraName, dailyPrice, quantity, status, imagePath)
                    } else {
                        viewModel.addCamera(cameraName, dailyPrice, quantity, imagePath)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = kameraState !is KameraState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AlorentOrange,
                    contentColor = Color.White
                )
            ) {
                if (kameraState is KameraState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditMode) "Update Kamera" else "Tambah Kamera", fontSize = 16.sp)
                }
            }
        }
    }
}
