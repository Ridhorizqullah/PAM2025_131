package com.example.tugasakhir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.viewmodel.admin.AdminKameraViewModel
import com.example.tugasakhir.viewmodel.admin.AdminTransaksiViewModel
import com.example.tugasakhir.viewmodel.user.*

/**
 * Factory untuk membuat ViewModel dengan parameter Repository
 * 
 * Karena ViewModel membutuhkan Repository sebagai parameter,
 * kita perlu ViewModelFactory untuk membuatnya
 */
class ViewModelFactory(
    private val repositori: RepositoriRental
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            // User ViewModels
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(repositori) as T
            }
            modelClass.isAssignableFrom(RegisterViewModel::class.java) -> {
                RegisterViewModel(repositori) as T
            }
            modelClass.isAssignableFrom(KatalogViewModel::class.java) -> {
                KatalogViewModel(repositori) as T
            }
            modelClass.isAssignableFrom(KeranjangViewModel::class.java) -> {
                KeranjangViewModel(repositori) as T
            }
            modelClass.isAssignableFrom(CheckoutViewModel::class.java) -> {
                CheckoutViewModel(repositori) as T
            }
            modelClass.isAssignableFrom(RiwayatViewModel::class.java) -> {
                RiwayatViewModel(repositori) as T
            }
            modelClass.isAssignableFrom(ProfilViewModel::class.java) -> {
                ProfilViewModel(repositori) as T
            }
            // Admin ViewModels
            modelClass.isAssignableFrom(AdminKameraViewModel::class.java) -> {
                AdminKameraViewModel(repositori) as T
            }
            modelClass.isAssignableFrom(AdminTransaksiViewModel::class.java) -> {
                AdminTransaksiViewModel(repositori) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
