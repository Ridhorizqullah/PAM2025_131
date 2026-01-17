package com.example.tugasakhir.viewmodel.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.dao.TransactionDetailWithCamera
import com.example.tugasakhir.room.entity.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Admin - Verifikasi Transaksi
 * 
 * Mengelola verifikasi pembayaran transaksi
 */
class AdminTransaksiViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    // State untuk operasi transaksi
    private val _transaksiState = MutableStateFlow<TransaksiState>(TransaksiState.Idle)
    val transaksiState: StateFlow<TransaksiState> = _transaksiState
    
    /**
     * Fungsi untuk get semua transaksi
     */
    fun getAllTransactions(): LiveData<List<Transaction>> {
        return repositori.getAllTransaction()
    }
    
    /**
     * Fungsi untuk get transaksi pending (menunggu verifikasi)
     */
    fun getPendingTransactions(): LiveData<List<Transaction>> {
        return repositori.getPendingTransactions()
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
    
    /**
     * Fungsi untuk setujui pembayaran
     * Status transaksi menjadi LUNAS
     */
    fun approvePayment(transaction: Transaction) {
        _transaksiState.value = TransaksiState.Loading
        
        viewModelScope.launch {
            try {
                // Update status transaksi menjadi LUNAS
                val updatedTransaction = transaction.copy(status = "LUNAS")
                repositori.updateTransaction(updatedTransaction)
                
                _transaksiState.value = TransaksiState.Success("Pembayaran disetujui")
            } catch (e: Exception) {
                _transaksiState.value = TransaksiState.Error("Gagal menyetujui pembayaran: ${e.message}")
            }
        }
    }
    
    /**
     * Fungsi untuk tolak pembayaran
     * Status transaksi menjadi BATAL dan kamera kembali TERSEDIA
     */
    fun rejectPayment(transaction: Transaction, transactionId: Int) {
        _transaksiState.value = TransaksiState.Loading
        
        viewModelScope.launch {
            try {
                // Update status transaksi menjadi BATAL
                val updatedTransaction = transaction.copy(status = "BATAL")
                repositori.updateTransaction(updatedTransaction)
                
                // Ambil detail transaksi untuk update status kamera
                val details = repositori.getTransactionDetail(transactionId).value
                
                // Update status kamera kembali menjadi TERSEDIA
                details?.forEach { detail ->
                    val camera = repositori.getCameraByIdDirect(detail.cameraId)
                    camera?.let {
                        repositori.updateCamera(it.copy(status = "TERSEDIA"))
                    }
                }
                
                _transaksiState.value = TransaksiState.Success("Pembayaran ditolak, kamera kembali tersedia")
            } catch (e: Exception) {
                _transaksiState.value = TransaksiState.Error("Gagal menolak pembayaran: ${e.message}")
            }
        }
    }
    
    /**
     * Reset state
     */
    fun resetState() {
        _transaksiState.value = TransaksiState.Idle
    }
}

/**
 * Sealed class untuk state operasi transaksi
 */
sealed class TransaksiState {
    object Idle : TransaksiState()
    object Loading : TransaksiState()
    data class Success(val message: String) : TransaksiState()
    data class Error(val message: String) : TransaksiState()
}
