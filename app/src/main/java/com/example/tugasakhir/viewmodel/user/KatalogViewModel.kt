package com.example.tugasakhir.viewmodel.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.entity.Camera

/**
 * ViewModel untuk Katalog Kamera
 * 
 * Menampilkan daftar kamera yang tersedia untuk disewa
 */
class KatalogViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    /**
     * LiveData untuk daftar kamera tersedia
     * Otomatis update saat ada perubahan di database
     */
    val availableCameras: LiveData<List<Camera>> = repositori.getAvailableCamera()
    
    /**
     * Fungsi untuk get detail kamera berdasarkan ID
     */
    fun getCameraById(cameraId: Int): LiveData<Camera> {
        return repositori.getCameraById(cameraId)
    }
}
