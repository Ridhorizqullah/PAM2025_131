package com.example.tugasakhir.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.tugasakhir.room.dao.*
import com.example.tugasakhir.room.entity.*

/**
 * Database utama aplikasi Alorent Camera
 * 
 * Menggunakan Room Database dengan 5 entity:
 * - User: Data user (admin & pelanggan)
 * - Camera: Data kamera rental
 * - Transaction: Data transaksi
 * - Cart: Data keranjang belanja
 * - TransactionDetail: Detail item transaksi
 */
@Database(
    entities = [
        User::class,
        Camera::class,
        Transaction::class,
        Cart::class,
        TransactionDetail::class
    ],
    version = 7, // Updated to version 7 for complete product image mapping
    exportSchema = false
)
abstract class DatabaseToko : RoomDatabase() {
    
    // Deklarasi semua DAO
    abstract fun userDao(): UserDao
    abstract fun cameraDao(): CameraDao
    abstract fun transactionDao(): TransactionDao
    abstract fun cartDao(): CartDao
    abstract fun transactionDetailDao(): TransactionDetailDao
    
    companion object {
        // Singleton pattern sederhana
        @Volatile
        private var INSTANCE: DatabaseToko? = null
        
        /**
         * Fungsi untuk mendapatkan instance database
         * Menggunakan singleton agar hanya ada 1 instance database
         */
        fun getDatabase(context: Context): DatabaseToko {
            // Jika instance sudah ada, langsung return
            return INSTANCE ?: synchronized(this) {
                // Buat instance baru jika belum ada
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabaseToko::class.java,
                    "alorent_database" // nama database
                )
                .fallbackToDestructiveMigration() // hapus data lama jika ada perubahan schema
                .build()
                
                INSTANCE = instance
                instance
            }
        }
    }
}
