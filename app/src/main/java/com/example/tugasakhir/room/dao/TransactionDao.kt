package com.example.tugasakhir.room.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.tugasakhir.room.entity.Transaction

/**
 * DAO untuk operasi database Transaction
 * Berisi fungsi-fungsi untuk checkout, riwayat transaksi, dan verifikasi pembayaran
 */
@Dao
interface TransactionDao {
    
    /**
     * Buat transaksi baru (saat checkout)
     */
    @Insert
    suspend fun insert(transaction: Transaction): Long // return ID transaksi yang baru dibuat
    
    /**
     * Update transaksi (untuk verifikasi pembayaran)
     */
    @Update
    suspend fun update(transaction: Transaction)
    
    /**
     * Ambil semua transaksi (untuk admin)
     */
    @Query("SELECT * FROM `transaction` ORDER BY transactionId DESC")
    fun getAllTransaction(): LiveData<List<Transaction>>
    
    /**
     * Ambil transaksi berdasarkan user ID (untuk riwayat user)
     */
    @Query("SELECT * FROM `transaction` WHERE userId = :userId ORDER BY transactionId DESC")
    fun getTransactionByUserId(userId: Int): LiveData<List<Transaction>>
    
    /**
     * Ambil transaksi berdasarkan ID
     */
    @Query("SELECT * FROM `transaction` WHERE transactionId = :transactionId")
    fun getTransactionById(transactionId: Int): LiveData<Transaction>
    
    /**
     * Ambil transaksi berdasarkan ID (suspend untuk operasi langsung)
     */
    @Query("SELECT * FROM `transaction` WHERE transactionId = :transactionId")
    suspend fun getTransactionByIdDirect(transactionId: Int): Transaction?
    
    /**
     * Ambil transaksi dengan status MENUNGGU (untuk admin verifikasi)
     */
    @Query("SELECT * FROM `transaction` WHERE status = 'MENUNGGU' ORDER BY transactionId DESC")
    fun getPendingTransactions(): LiveData<List<Transaction>>
}
