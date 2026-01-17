package com.example.tugasakhir.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.entity.Transaction
import com.example.tugasakhir.room.entity.TransactionDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * ViewModel untuk Checkout
 * 
 * Menangani proses checkout dari keranjang menjadi transaksi
 */
class CheckoutViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    // State untuk checkout
    private val _checkoutState = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkoutState: StateFlow<CheckoutState> = _checkoutState
    
    /**
     * Fungsi untuk hitung jumlah hari sewa
     */
    fun calculateDays(startDate: String, endDate: String): Long {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val start = format.parse(startDate)
            val end = format.parse(endDate)
            
            if (start != null && end != null) {
                val diff = end.time - start.time
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                if (days > 0) days else 0
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Fungsi untuk checkout
     * 
     * @param userId ID user yang checkout
     * @param cartItems List item di keranjang
     * @param startDate Tanggal mulai sewa
     * @param endDate Tanggal selesai sewa
     * @param paymentProofPath Path bukti pembayaran
     */
    fun checkout(
        userId: Int,
        cartItems: List<Pair<Int, Double>>, // Pair<cameraId, dailyPrice>
        startDate: String,
        endDate: String,
        paymentProofPath: String
    ) {
        // Validasi input
        if (cartItems.isEmpty()) {
            _checkoutState.value = CheckoutState.Error("Keranjang kosong")
            return
        }
        
        if (startDate.isBlank() || endDate.isBlank()) {
            _checkoutState.value = CheckoutState.Error("Tanggal sewa harus diisi")
            return
        }
        
        if (paymentProofPath.isBlank()) {
            _checkoutState.value = CheckoutState.Error("Bukti pembayaran harus diupload")
            return
        }
        
        // Hitung jumlah hari
        val days = calculateDays(startDate, endDate)
        if (days <= 0) {
            _checkoutState.value = CheckoutState.Error("Tanggal tidak valid")
            return
        }
        
        // Hitung total harga
        val totalPrice = cartItems.sumOf { it.second * days }
        
        _checkoutState.value = CheckoutState.Loading
        
        viewModelScope.launch {
            try {
                // Buat transaksi
                val transaction = Transaction(
                    userId = userId,
                    startDate = startDate,
                    endDate = endDate,
                    totalPrice = totalPrice,
                    paymentProofPath = paymentProofPath,
                    status = "MENUNGGU" // status awal adalah MENUNGGU verifikasi admin
                )
                
                // Simpan transaksi dan dapatkan ID-nya
                val transactionId = repositori.createTransaction(transaction)
                
                // Simpan detail transaksi untuk setiap item
                cartItems.forEach { (cameraId, dailyPrice) ->
                    val detail = TransactionDetail(
                        transactionId = transactionId.toInt(),
                        cameraId = cameraId,
                        pricePerDay = dailyPrice
                    )
                    repositori.addTransactionDetail(detail)
                    
                    // Update status kamera menjadi DISEWA
                    val camera = repositori.getCameraByIdDirect(cameraId)
                    camera?.let {
                        repositori.updateCamera(it.copy(status = "DISEWA"))
                    }
                }
                
                // Kosongkan keranjang
                repositori.clearCart(userId)
                
                _checkoutState.value = CheckoutState.Success(
                    message = "Checkout berhasil! Menunggu verifikasi admin.",
                    totalPrice = totalPrice,
                    days = days
                )
            } catch (e: Exception) {
                _checkoutState.value = CheckoutState.Error("Gagal checkout: ${e.message}")
            }
        }
    }
    
    /**
     * Reset state
     */
    fun resetState() {
        _checkoutState.value = CheckoutState.Idle
    }
}

/**
 * Sealed class untuk state checkout
 */
sealed class CheckoutState {
    object Idle : CheckoutState()
    object Loading : CheckoutState()
    data class Success(
        val message: String,
        val totalPrice: Double,
        val days: Long
    ) : CheckoutState()
    data class Error(val message: String) : CheckoutState()
}
