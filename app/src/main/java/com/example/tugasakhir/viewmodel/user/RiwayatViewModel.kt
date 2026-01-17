package com.example.tugasakhir.viewmodel.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.dao.TransactionDetailWithCamera
import com.example.tugasakhir.room.entity.Transaction

/**
 * ViewModel untuk Riwayat Transaksi
 * 
 * Menampilkan riwayat transaksi user
 */
class RiwayatViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    /**
     * Fungsi untuk get riwayat transaksi user
     */
    fun getTransactionHistory(userId: Int): LiveData<List<Transaction>> {
        return repositori.getTransactionByUserId(userId)
    }
    
    /**
     * Fungsi untuk get detail transaksi
     */
    fun getTransactionDetail(transactionId: Int): LiveData<List<TransactionDetailWithCamera>> {
        return repositori.getTransactionDetail(transactionId)
    }
    
    /**
     * Fungsi untuk get data transaksi berdasarkan ID
     */
    fun getTransactionById(transactionId: Int): LiveData<Transaction> {
        return repositori.getTransactionById(transactionId)
    }
}
