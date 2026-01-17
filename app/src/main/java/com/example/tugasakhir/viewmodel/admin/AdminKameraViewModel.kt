package com.example.tugasakhir.viewmodel.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.entity.Camera
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Admin - CRUD Kamera
 * 
 * Mengelola data kamera (Create, Read, Update, Delete)
 */
class AdminKameraViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    // State untuk operasi kamera
    private val _kameraState = MutableStateFlow<KameraState>(KameraState.Idle)
    val kameraState: StateFlow<KameraState> = _kameraState
    
    /**
     * Fungsi untuk get semua kamera (admin)
     */
    fun getAllCameras(): LiveData<List<Camera>> {
        return repositori.getAllCamera()
    }
    
    /**
     * Fungsi untuk get kamera berdasarkan ID
     */
    fun getCameraById(cameraId: Int): LiveData<Camera> {
        return repositori.getCameraById(cameraId)
    }
    
    /**
     * Fungsi untuk tambah kamera baru
     */
    fun addCamera(cameraName: String, dailyPrice: String, quantityStr: String, imagePath: String) {
        // Validasi input
        if (cameraName.isBlank()) {
            _kameraState.value = KameraState.Error("Nama kamera tidak boleh kosong")
            return
        }
        
        val price = dailyPrice.toDoubleOrNull()
        if (price == null || price <= 0) {
            _kameraState.value = KameraState.Error("Harga harus berupa angka positif")
            return
        }
        
        val quantity = quantityStr.toIntOrNull() ?: 3
        if (quantity <= 0) {
            _kameraState.value = KameraState.Error("Jumlah unit harus berupa angka positif")
            return
        }
        
        _kameraState.value = KameraState.Loading
        
        viewModelScope.launch {
            try {
                val camera = Camera(
                    cameraName = cameraName,
                    dailyPrice = price,
                    status = "TERSEDIA", // default status adalah TERSEDIA
                    quantity = quantity,
                    imageResId = 0, // Admin upload tidak menggunakan drawable
                    imagePath = if (imagePath.isNotEmpty()) imagePath else null
                )
                repositori.insertCamera(camera)
                _kameraState.value = KameraState.Success("Kamera berhasil ditambahkan")
            } catch (e: Exception) {
                _kameraState.value = KameraState.Error("Gagal menambahkan kamera: ${e.message}")
            }
        }
    }
    
    /**
     * Fungsi untuk update kamera
     */
    fun updateCamera(camera: Camera, newName: String, newPrice: String, newQuantityStr: String, newStatus: String, newImagePath: String) {
        // Validasi input
        if (newName.isBlank()) {
            _kameraState.value = KameraState.Error("Nama kamera tidak boleh kosong")
            return
        }
        
        val price = newPrice.toDoubleOrNull()
        if (price == null || price <= 0) {
            _kameraState.value = KameraState.Error("Harga harus berupa angka positif")
            return
        }
        
        val quantity = newQuantityStr.toIntOrNull() ?: camera.quantity
        if (quantity <= 0) {
            _kameraState.value = KameraState.Error("Jumlah unit harus berupa angka positif")
            return
        }
        
        _kameraState.value = KameraState.Loading
        
        viewModelScope.launch {
            try {
                val updatedCamera = camera.copy(
                    cameraName = newName,
                    dailyPrice = price,
                    quantity = quantity,
                    status = newStatus,
                    imagePath = if (newImagePath.isNotEmpty()) newImagePath else camera.imagePath
                )
                repositori.updateCamera(updatedCamera)
                _kameraState.value = KameraState.Success("Kamera berhasil diupdate")
            } catch (e: Exception) {
                _kameraState.value = KameraState.Error("Gagal update kamera: ${e.message}")
            }
        }
    }
    
    /**
     * Fungsi untuk hapus kamera
     */
    fun deleteCamera(camera: Camera) {
        _kameraState.value = KameraState.Loading
        
        viewModelScope.launch {
            try {
                repositori.deleteCamera(camera)
                _kameraState.value = KameraState.Success("Kamera berhasil dihapus")
            } catch (e: Exception) {
                _kameraState.value = KameraState.Error("Gagal menghapus kamera: ${e.message}")
            }
        }
    }
    
    /**
     * Reset state
     */
    fun resetState() {
        _kameraState.value = KameraState.Idle
    }
}

/**
 * Sealed class untuk state operasi kamera
 */
sealed class KameraState {
    object Idle : KameraState()
    object Loading : KameraState()
    data class Success(val message: String) : KameraState()
    data class Error(val message: String) : KameraState()
}
