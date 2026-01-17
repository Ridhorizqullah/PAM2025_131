package com.example.tugasakhir.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.utils.PasswordHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Login
 * 
 * Menangani proses login user (admin & pelanggan)
 */
class LoginViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    // State untuk UI
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState
    
    /**
     * Fungsi untuk login
     * 
     * @param email Email user
     * @param password Password user
     */
    fun login(email: String, password: String) {
        // Validasi input
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Email dan password tidak boleh kosong")
            return
        }
        
        // Set state loading
        _loginState.value = LoginState.Loading
        
        // Proses login di background thread
        viewModelScope.launch {
            try {
                // Cari user berdasarkan email
                val user = repositori.getUserByEmail(email)
                
                if (user == null) {
                    // User tidak ditemukan
                    _loginState.value = LoginState.Error("Email tidak terdaftar")
                } else {
                    // Verifikasi password
                    val isPasswordCorrect = PasswordHelper.verifyPassword(password, user.passwordHash)
                    
                    if (isPasswordCorrect) {
                        // Login berhasil
                        _loginState.value = LoginState.Success(
                            userId = user.userId,
                            name = user.name,
                            role = user.role
                        )
                    } else {
                        // Password salah
                        _loginState.value = LoginState.Error("Password salah")
                    }
                }
            } catch (e: Exception) {
                // Error saat proses login
                _loginState.value = LoginState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }
    
    /**
     * Reset state ke Idle
     */
    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}

/**
 * Sealed class untuk state login
 */
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(
        val userId: Int,
        val name: String,
        val role: String
    ) : LoginState()
    data class Error(val message: String) : LoginState()
}
