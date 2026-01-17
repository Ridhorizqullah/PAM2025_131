package com.example.tugasakhir.view.user

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
// Import Alorent Brand Colors
import com.example.tugasakhir.ui.theme.*
import androidx.compose.ui.graphics.Color

/**
 * Bottom Navigation Bar untuk User Screens
 * 
 * @param currentRoute Route saat ini untuk menentukan tab yang aktif
 * @param onNavigateToHome Callback untuk navigasi ke Home
 * @param onNavigateToKeranjang Callback untuk navigasi ke Keranjang
 * @param onNavigateToRiwayat Callback untuk navigasi ke Riwayat
 * @param onNavigateToProfil Callback untuk navigasi ke Profil
 */
@Composable
fun UserBottomNavBar(
    currentRoute: String,
    onNavigateToHome: () -> Unit,
    onNavigateToKeranjang: () -> Unit,
    onNavigateToRiwayat: () -> Unit,
    onNavigateToProfil: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = AlorentOrange
    ) {
        NavigationBarItem(
            selected = currentRoute == "user_home",
            onClick = onNavigateToHome,
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AlorentOrange,
                selectedTextColor = AlorentOrange,
                unselectedIconColor = Grey500,
                unselectedTextColor = Grey500,
                indicatorColor = AlorentOrangeLight
            )
        )
        NavigationBarItem(
            selected = currentRoute == "keranjang",
            onClick = onNavigateToKeranjang,
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Keranjang") },
            label = { Text("Keranjang") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AlorentOrange,
                selectedTextColor = AlorentOrange,
                unselectedIconColor = Grey500,
                unselectedTextColor = Grey500,
                indicatorColor = AlorentOrangeLight
            )
        )
        NavigationBarItem(
            selected = currentRoute == "riwayat",
            onClick = onNavigateToRiwayat,
            icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Transaksi") },
            label = { Text("Transaksi") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AlorentOrange,
                selectedTextColor = AlorentOrange,
                unselectedIconColor = Grey500,
                unselectedTextColor = Grey500,
                indicatorColor = AlorentOrangeLight
            )
        )
        NavigationBarItem(
            selected = currentRoute == "profil",
            onClick = onNavigateToProfil,
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AlorentOrange,
                selectedTextColor = AlorentOrange,
                unselectedIconColor = Grey500,
                unselectedTextColor = Grey500,
                indicatorColor = AlorentOrangeLight
            )
        )
    }
}

