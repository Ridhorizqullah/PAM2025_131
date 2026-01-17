package com.example.tugasakhir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tugasakhir.ui.theme.TugasAkhirTheme
import com.example.tugasakhir.utils.SessionManager
import com.example.tugasakhir.view.admin.*
import com.example.tugasakhir.view.route.*
import com.example.tugasakhir.view.user.*

/**
 * MainActivity - Entry point aplikasi
 * 
 * Mengatur navigation graph untuk semua screen
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TugasAkhirTheme {
                AlorentApp()
            }
        }
    }
}

/**
 * Composable utama aplikasi
 */
@Composable
fun AlorentApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    
    // Tentukan start destination berdasarkan session
    val startDestination = try {
        if (sessionManager.isLoggedIn()) {
            // Jika sudah login, cek role
            if (sessionManager.getUserRole() == "ADMIN") {
                DestinasiAdminDashboard.route
            } else {
                DestinasiUserHome.route
            }
        } else {
            // Jika belum login, ke login screen
            DestinasiLogin.route
        }
    } catch (e: Exception) {
        DestinasiLogin.route
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ==================== AUTH SCREENS ====================
        
        // Login
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    // Navigate berdasarkan role
                    if (role == "ADMIN") {
                        navController.navigate(DestinasiAdminDashboard.route) {
                            popUpTo(DestinasiLogin.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(DestinasiUserHome.route) {
                            popUpTo(DestinasiLogin.route) { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }
        
        // Register
        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        
        // ==================== USER SCREENS ====================
        
        // User Home
        composable(DestinasiUserHome.route) {
            UserHomeScreen(
                onNavigateToKatalog = { navController.navigate(DestinasiKatalog.route) },
                onNavigateToKeranjang = { navController.navigate(DestinasiKeranjang.route) },
                onNavigateToRiwayat = { navController.navigate(DestinasiRiwayat.route) },
                onNavigateToProfil = { navController.navigate(DestinasiProfil.route) },
                onNavigateToDetail = { cameraId ->
                    navController.navigate("${DestinasiDetailKamera.route}/$cameraId")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Katalog
        composable(DestinasiKatalog.route) {
            KatalogKameraScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { cameraId ->
                    navController.navigate("${DestinasiDetailKamera.route}/$cameraId")
                }
            )
        }
        
        // Keranjang
        composable(DestinasiKeranjang.route) {
            KeranjangScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCheckout = {
                    navController.navigate(DestinasiCheckout.route)
                },
                onNavigateToHome = { navController.navigate(DestinasiUserHome.route) },
                onNavigateToRiwayat = { navController.navigate(DestinasiRiwayat.route) },
                onNavigateToProfil = { navController.navigate(DestinasiProfil.route) }
            )
        }
        
        // Riwayat
        composable(DestinasiRiwayat.route) {
            RiwayatTransaksiScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(DestinasiUserHome.route) },
                onNavigateToKeranjang = { navController.navigate(DestinasiKeranjang.route) },
                onNavigateToProfil = { navController.navigate(DestinasiProfil.route) }
            )
        }
        
        // Profil
        composable(DestinasiProfil.route) {
            ProfilScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { navController.navigate(DestinasiUserHome.route) },
                onNavigateToKeranjang = { navController.navigate(DestinasiKeranjang.route) },
                onNavigateToRiwayat = { navController.navigate(DestinasiRiwayat.route) }
            )
        }
        
        // Detail Kamera (Full Screen)
        composable(
            route = DestinasiDetailKamera.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailKamera.CAMERA_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val cameraId = backStackEntry.arguments?.getInt(DestinasiDetailKamera.CAMERA_ID) ?: 0
            DetailKameraScreen(
                cameraId = cameraId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Checkout (Full Screen)
        composable(DestinasiCheckout.route) {
            CheckoutScreen(
                onNavigateBack = { navController.popBackStack() },
                onCheckoutSuccess = {
                    // Kembali ke home setelah checkout berhasil
                    navController.navigate(DestinasiUserHome.route) {
                        popUpTo(DestinasiUserHome.route) { inclusive = true }
                    }
                }
            )
        }
        
        // ==================== ADMIN SCREENS ====================
        
        // Admin Dashboard
        composable(DestinasiAdminDashboard.route) {
            AdminDashboardScreen(
                onNavigateToKameraList = {
                    navController.navigate(DestinasiAdminKameraList.route)
                },
                onNavigateToTransaksi = {
                    navController.navigate(DestinasiAdminTransaksi.route)
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        // Admin Kamera List
        composable(DestinasiAdminKameraList.route) {
            AdminKameraListScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToForm = { cameraId ->
                    if (cameraId == null) {
                        // Tambah baru
                        navController.navigate(DestinasiAdminKameraForm.route)
                    } else {
                        // Edit
                        navController.navigate("${DestinasiAdminKameraForm.route}?${DestinasiAdminKameraForm.CAMERA_ID}=$cameraId")
                    }
                }
            )
        }
        
        // Admin Kamera Form
        composable(
            route = DestinasiAdminKameraForm.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiAdminKameraForm.CAMERA_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val cameraId = backStackEntry.arguments?.getInt(DestinasiAdminKameraForm.CAMERA_ID)
            AdminKameraFormScreen(
                cameraId = if (cameraId == -1) null else cameraId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // Admin Transaksi
        composable(DestinasiAdminTransaksi.route) {
            AdminTransaksiScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
