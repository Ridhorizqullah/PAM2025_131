package com.example.tugasakhir

import android.app.Application
import com.example.tugasakhir.repositori.ContainerApp
import com.example.tugasakhir.repositori.ContainerDataApp
import com.example.tugasakhir.utils.DatabaseSeeder

/**
 * Application class untuk Alorent Camera
 * 
 * Class ini dijalankan pertama kali saat aplikasi dibuka
 * Digunakan untuk inisialisasi container dependency injection
 */
class AlorentApplication : Application() {
    
    /**
     * Container untuk dependency injection
     * Bisa diakses dari seluruh aplikasi
     */
    lateinit var container: ContainerApp
    
    override fun onCreate() {
        super.onCreate()
        // Inisialisasi container
        container = ContainerDataApp(this)
        
        // Seed data awal (admin & kamera)
        val seeder = DatabaseSeeder(container.repositoriRental)
        seeder.seedData()
    }
}
