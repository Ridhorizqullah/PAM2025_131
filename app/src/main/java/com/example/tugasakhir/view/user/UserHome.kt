package com.example.tugasakhir.view.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tugasakhir.utils.SessionManager
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color

/**
 * Screen Home User
 * 
 * Halaman utama dengan Search Bar, Kategori, dan Popular Items
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserHomeScreen(
    onNavigateToKatalog: () -> Unit,
    onNavigateToKeranjang: () -> Unit,
    onNavigateToRiwayat: () -> Unit,
    onNavigateToProfil: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userName = sessionManager.getUserName()
    
    // Get ViewModel for catalog
    val application = context.applicationContext as com.example.tugasakhir.AlorentApplication
    val katalogViewModel: com.example.tugasakhir.viewmodel.user.KatalogViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = com.example.tugasakhir.viewmodel.ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe cameras
    val allCameras by katalogViewModel.availableCameras.observeAsState(emptyList())
    
    // State for search and filter
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("A-Z") }
    var isFilterExpanded by remember { mutableStateOf(false) }
    
    // Filter and sort cameras
    val filteredCameras = remember(allCameras, searchQuery, selectedFilter) {
        val filtered = if (searchQuery.isBlank()) {
            allCameras
        } else {
            allCameras.filter { it.cameraName.contains(searchQuery, ignoreCase = true) }
        }
        
        when (selectedFilter) {
            "A-Z" -> filtered.sortedBy { it.cameraName }
            "Harga Tertinggi" -> filtered.sortedByDescending { it.dailyPrice }
            "Harga Terendah" -> filtered.sortedBy { it.dailyPrice }
            else -> filtered
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Alorent Camera",
                        fontWeight = FontWeight.Bold
                    ) 
                },
                actions = {
                    IconButton(onClick = {
                        sessionManager.logout()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AlorentOrange,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            UserBottomNavBar(
                currentRoute = "user_home",
                onNavigateToHome = { /* Already on Home */ },
                onNavigateToKeranjang = onNavigateToKeranjang,
                onNavigateToRiwayat = onNavigateToRiwayat,
                onNavigateToProfil = onNavigateToProfil
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Welcome message
            Text(
                text = "Selamat Datang,",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            
            Text(
                text = userName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = AlorentOrange
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Search Bar (Functional)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari kamera...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Filter Dropdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Urutkan:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                
                ExposedDropdownMenuBox(
                    expanded = isFilterExpanded,
                    onExpandedChange = { isFilterExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedFilter,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isFilterExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .width(200.dp),
                        colors = OutlinedTextFieldDefaults.colors()
                    )
                    
                    ExposedDropdownMenu(
                        expanded = isFilterExpanded,
                        onDismissRequest = { isFilterExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("A-Z") },
                            onClick = {
                                selectedFilter = "A-Z"
                                isFilterExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Harga Tertinggi") },
                            onClick = {
                                selectedFilter = "Harga Tertinggi"
                                isFilterExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Harga Terendah") },
                            onClick = {
                                selectedFilter = "Harga Terendah"
                                isFilterExpanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Camera List
            if (filteredCameras.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "Belum ada kamera tersedia" else "Kamera tidak ditemukan",
                        color = TextSecondary
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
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
