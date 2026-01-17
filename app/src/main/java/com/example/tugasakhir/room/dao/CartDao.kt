package com.example.tugasakhir.room.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.tugasakhir.room.entity.Cart

/**
 * DAO untuk operasi database Cart
 * Berisi fungsi-fungsi untuk kelola keranjang belanja
 */
@Dao
interface CartDao {
    
    /**
     * Tambah item ke keranjang
     */
    @Insert
    suspend fun insert(cart: Cart)
    
    /**
     * Hapus item dari keranjang
     */
    @Delete
    suspend fun delete(cart: Cart)
    
    /**
     * Ambil semua item keranjang user dengan data kamera (join)
     */
    @Query("""
        SELECT cart.*, camera.cameraName, camera.dailyPrice, camera.status 
        FROM cart 
        INNER JOIN camera ON cart.cameraId = camera.cameraId 
        WHERE cart.userId = :userId
    """)
    fun getCartByUserId(userId: Int): LiveData<List<CartWithCamera>>
    
    /**
     * Kosongkan keranjang user (setelah checkout)
     */
    @Query("DELETE FROM cart WHERE userId = :userId")
    suspend fun clearCartByUserId(userId: Int)
    
    /**
     * Cek apakah kamera sudah ada di keranjang user
     */
    @Query("SELECT * FROM cart WHERE userId = :userId AND cameraId = :cameraId LIMIT 1")
    suspend fun checkCameraInCart(userId: Int, cameraId: Int): Cart?
}

/**
 * Data class untuk hasil join Cart dengan Camera
 */
data class CartWithCamera(
    val cartId: Int,
    val userId: Int,
    val cameraId: Int,
    val cameraName: String,
    val dailyPrice: Double,
    val status: String
)
