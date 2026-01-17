package com.example.tugasakhir.room.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.tugasakhir.room.entity.Camera

/**
 * DAO untuk operasi database Camera
 * Berisi fungsi-fungsi untuk CRUD kamera (admin) dan lihat katalog (user)
 */
@Dao
interface CameraDao {
    
    /**
     * Tambah kamera baru (admin)
     */
    @Insert
    suspend fun insert(camera: Camera)
    
    /**
     * Update data kamera (admin)
     */
    @Update
    suspend fun update(camera: Camera)
    
    /**
     * Hapus kamera (admin)
     */
    @Delete
    suspend fun delete(camera: Camera)
    
    /**
     * Ambil semua kamera (untuk admin)
     */
    @Query("SELECT * FROM camera ORDER BY cameraName ASC")
    fun getAllCamera(): LiveData<List<Camera>>
    
    /**
     * Ambil kamera yang tersedia saja (untuk katalog user)
     */
    @Query("SELECT * FROM camera WHERE status = 'TERSEDIA' ORDER BY cameraName ASC")
    fun getAvailableCamera(): LiveData<List<Camera>>
    
    /**
     * Ambil kamera berdasarkan ID
     */
    @Query("SELECT * FROM camera WHERE cameraId = :cameraId")
    fun getCameraById(cameraId: Int): LiveData<Camera>
    
    /**
     * Ambil kamera berdasarkan ID (suspend untuk operasi langsung)
     */
    @Query("SELECT * FROM camera WHERE cameraId = :cameraId")
    suspend fun getCameraByIdDirect(cameraId: Int): Camera?
}
