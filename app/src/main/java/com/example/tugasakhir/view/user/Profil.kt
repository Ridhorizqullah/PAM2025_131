package com.example.tugasakhir.view.user

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugasakhir.AlorentApplication
import com.example.tugasakhir.utils.SessionManager
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.user.ProfilState
import com.example.tugasakhir.viewmodel.user.ProfilViewModel
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color

/**
 * Screen Profil
 * 
 * Menampilkan dan mengedit profil user
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToKeranjang: () -> Unit,
    onNavigateToRiwayat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userId = sessionManager.getUserId()
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: ProfilViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // Observe user data
    val user by viewModel.getUserProfile(userId).observeAsState()
    
    // State untuk edit mode
    var isEditMode by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    
    // Observe profil state
    val profilState by viewModel.profilState.collectAsState()
    
    // Handle profil state
    LaunchedEffect(profilState) {
        when (val state = profilState) {
            is ProfilState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                isEditMode = false
                viewModel.resetState()
            }
            is ProfilState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }
    
    // Initialize edit fields when user data loaded
    LaunchedEffect(user) {
        user?.let {
            editName = it.name
            editEmail = it.email
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil Saya") },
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
                currentRoute = "profil",
                onNavigateToHome = onNavigateToHome,
                onNavigateToKeranjang = onNavigateToKeranjang,
                onNavigateToRiwayat = onNavigateToRiwayat,
                onNavigateToProfil = { /* Already on Profil */ }
            )
        }
    ) { paddingValues ->
        user?.let { userData ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile card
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
                        Text(
                            text = "Informasi Profil",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AlorentOrange
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Divider()
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (isEditMode) {
                            // Edit mode
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Nama Lengkap") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = editEmail,
                                onValueChange = { editEmail = it },
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true
                            )
                        } else {
                            // View mode
                            ProfileInfoRow(label = "Nama", value = userData.name)
                            Spacer(modifier = Modifier.height(12.dp))
                            ProfileInfoRow(label = "Email", value = userData.email)
                            Spacer(modifier = Modifier.height(12.dp))
                            ProfileInfoRow(label = "Role", value = userData.role)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action buttons
                if (isEditMode) {
                    // Save and Cancel buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isEditMode = false
                                editName = userData.name
                                editEmail = userData.email
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Batal")
                        }
                        
                        Button(
                            onClick = {
                                viewModel.updateProfile(userData, editName, editEmail)
                            },
                            modifier = Modifier.weight(1f),
                            enabled = profilState !is ProfilState.Loading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlorentOrange,
                                contentColor = Color.White
                            )
                        ) {
                            if (profilState is ProfilState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Simpan")
                            }
                        }
                    }
                } else {
                    // Edit button
                    Button(
                        onClick = { isEditMode = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlorentOrange,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Edit Profil")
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

/**
 * Komponen untuk menampilkan info profil
 */
@Composable
fun ProfileInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}
