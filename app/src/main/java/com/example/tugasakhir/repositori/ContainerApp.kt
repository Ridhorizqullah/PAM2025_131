package com.example.tugasakhir.repositori

import android.content.Context
import com.example.tugasakhir.room.DatabaseToko

/**
 * Container untuk dependency injection sederhana
 * 
 * Container ini menyediakan instance Database dan Repository
 * Digunakan oleh ViewModel untuk mendapatkan Repository
 */
interface ContainerApp {
    val repositoriRental: RepositoriRental
}

/**
 * Implementasi Container
 */
class ContainerDataApp(private val context: Context) : ContainerApp {
    
    /**
     * Repository rental - lazy initialization
     * Dibuat sekali saja saat pertama kali diakses
     */
    override val repositoriRental: RepositoriRental by lazy {
        // Ambil instance database
        val database = DatabaseToko.getDatabase(context)
        
        // Buat repository dengan semua DAO
        RepositoriRental(
            userDao = database.userDao(),
            cameraDao = database.cameraDao(),
            transactionDao = database.transactionDao(),
            cartDao = database.cartDao(),
            transactionDetailDao = database.transactionDetailDao()
        )
    }
}
