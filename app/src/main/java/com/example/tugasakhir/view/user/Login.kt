package com.example.tugasakhir.view.user

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugasakhir.AlorentApplication
import com.example.tugasakhir.R
import com.example.tugasakhir.utils.SessionManager
import com.example.tugasakhir.viewmodel.ViewModelFactory
import com.example.tugasakhir.viewmodel.user.LoginState
import com.example.tugasakhir.viewmodel.user.LoginViewModel
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color

/**
 * Screen Login
 * 
 * Untuk login user (admin & pelanggan)
 */
@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit, // callback dengan role (ADMIN/USER)
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    
    // Get ViewModel
    val application = context.applicationContext as AlorentApplication
    val viewModel: LoginViewModel = viewModel(
        factory = ViewModelFactory(application.container.repositoriRental)
    )
    
    // State untuk input
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    // Observe login state
    val loginState by viewModel.loginState.collectAsState()
    
    // Handle login state
    LaunchedEffect(loginState) {
        when (val state = loginState) {
            is LoginState.Success -> {
                // Simpan session
                sessionManager.saveUserSession(state.userId, state.name, state.role)
                
                // Show toast
                Toast.makeText(context, "Selamat datang, ${state.name}!", Toast.LENGTH_SHORT).show()
                
                // Navigate berdasarkan role
                onLoginSuccess(state.role)
                
                // Reset state
                viewModel.resetState()
            }
            is LoginState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }
    
    // UI
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Title
        Text(
            text = "Alorent Camera",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = AlorentOrange
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Rental Kamera Terpercaya",
            fontSize = 16.sp,
            color = TextSecondary
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Email field
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Password field
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Login button
        Button(
            onClick = {
                viewModel.login(email, password)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = loginState !is LoginState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = AlorentOrange,
                contentColor = Color.White
            )
        ) {
            if (loginState is LoginState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Login")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Register link
        TextButton(onClick = onNavigateToRegister) {
            Text("Belum punya akun? Daftar di sini")
        }
    }
}
