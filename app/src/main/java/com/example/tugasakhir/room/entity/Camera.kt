
package com.example.tugasakhir.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan data kamera yang tersedia untuk disewa
 * 
 * Field:
 * - cameraId: ID unik kamera (auto-generate)
 * - cameraName: Nama kamera (contoh: "Canon EOS 90D")
 * - dailyPrice: Harga sewa per hari dalam rupiah
 * - status: Status kamera, bisa "TERSEDIA" atau "DISEWA"
 * - quantity: Jumlah unit kamera yang tersedia
 * - imageResId: Resource ID gambar dari drawable (0 jika tidak ada)
 * - imagePath: Path gambar yang diupload (null jika menggunakan drawable)
 */
@Entity(tableName = "camera")
data class Camera(
    @PrimaryKey(autoGenerate = true)
    val cameraId: Int = 0,
    
    val cameraName: String,
    val dailyPrice: Double,
    val status: String, // "TERSEDIA" atau "DISEWA"
    val quantity: Int = 3, // Jumlah unit tersedia (default 3)
    val imageResId: Int = 0, // Resource ID dari drawable (0 = tidak ada)
    val imagePath: String? = null // Path gambar upload (null = tidak ada)
)
