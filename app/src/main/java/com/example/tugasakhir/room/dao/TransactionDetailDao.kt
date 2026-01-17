package com.example.tugasakhir.room.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.tugasakhir.room.entity.TransactionDetail

/**
 * DAO untuk operasi database TransactionDetail
 * Berisi fungsi-fungsi untuk menyimpan dan melihat detail transaksi
 */
@Dao
interface TransactionDetailDao {
    
    /**
     * Tambah detail transaksi (saat checkout)
     */
    @Insert
    suspend fun insert(detail: TransactionDetail)
    
    /**
     * Ambil detail transaksi dengan data kamera (join)
     */
    @Query("""
        SELECT transaction_detail.*, camera.cameraName 
        FROM transaction_detail 
        INNER JOIN camera ON transaction_detail.cameraId = camera.cameraId 
        WHERE transaction_detail.transactionId = :transactionId
    """)
    fun getDetailByTransactionId(transactionId: Int): LiveData<List<TransactionDetailWithCamera>>
}

/**
 * Data class untuk hasil join TransactionDetail dengan Camera
 */
data class TransactionDetailWithCamera(
    val detailId: Int,
    val transactionId: Int,
    val cameraId: Int,
    val pricePerDay: Double,
    val cameraName: String
)
