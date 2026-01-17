package com.example.tugasakhir.viewmodel.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.dao.CartWithCamera
import com.example.tugasakhir.room.entity.Cart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Keranjang Belanja
 * 
 * Mengelola item dalam keranjang user
 */
class KeranjangViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    // State untuk operasi keranjang
    private val _cartOperationState = MutableStateFlow<CartOperationState>(CartOperationState.Idle)
    val cartOperationState: StateFlow<CartOperationState> = _cartOperationState
    
    /**
     * Fungsi untuk get keranjang user
     */
    fun getCartItems(userId: Int): LiveData<List<CartWithCamera>> {
        return repositori.getCartByUserId(userId)
    }
    
    /**
     * Fungsi untuk tambah kamera ke keranjang
     */
    fun addToCart(userId: Int, cameraId: Int) {
        _cartOperationState.value = CartOperationState.Loading
        
        viewModelScope.launch {
            try {
                // Cek apakah kamera sudah ada di keranjang
                val existingCart = repositori.checkCameraInCart(userId, cameraId)
                
                if (existingCart != null) {
                    _cartOperationState.value = CartOperationState.Error("Kamera sudah ada di keranjang")
                } else {
                    // Tambah ke keranjang
                    val cart = Cart(
                        userId = userId,
                        cameraId = cameraId
                    )
                    repositori.addToCart(cart)
                    _cartOperationState.value = CartOperationState.Success("Berhasil ditambahkan ke keranjang")
                }
            } catch (e: Exception) {
                _cartOperationState.value = CartOperationState.Error("Gagal menambahkan ke keranjang: ${e.message}")
            }
        }
    }
    
    /**
     * Fungsi untuk hapus item dari keranjang
     */
    fun removeFromCart(cartId: Int, userId: Int, cameraId: Int) {
        _cartOperationState.value = CartOperationState.Loading
        
        viewModelScope.launch {
            try {
                val cart = Cart(
                    cartId = cartId,
                    userId = userId,
                    cameraId = cameraId
                )
                repositori.removeFromCart(cart)
                _cartOperationState.value = CartOperationState.Success("Item dihapus dari keranjang")
            } catch (e: Exception) {
                _cartOperationState.value = CartOperationState.Error("Gagal menghapus item: ${e.message}")
            }
        }
    }
    
    /**
     * Reset state
     */
    fun resetState() {
        _cartOperationState.value = CartOperationState.Idle
    }
}

/**
 * Sealed class untuk state operasi keranjang
 */
sealed class CartOperationState {
    object Idle : CartOperationState()
    object Loading : CartOperationState()
    data class Success(val message: String) : CartOperationState()
    data class Error(val message: String) : CartOperationState()
}
