package com.example.tugasakhir.viewmodel.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.entity.User
import com.example.tugasakhir.utils.PasswordHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Register
 * 
 * Menangani proses registrasi user baru
 */
class RegisterViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    // State untuk UI
    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState
    
    /**
     * Fungsi untuk register user baru
     * 
     * @param name Nama lengkap
     * @param email Email
     * @param password Password
     * @param confirmPassword Konfirmasi password
     */
    fun register(name: String, email: String, password: String, confirmPassword: String) {
        // Validasi input
        if (name.isBlank()) {
            _registerState.value = RegisterState.Error("Nama tidak boleh kosong")
            return
        }
        
        if (email.isBlank()) {
            _registerState.value = RegisterState.Error("Email tidak boleh kosong")
            return
        }
        
        // Validasi format email sederhana
        if (!email.contains("@")) {
            _registerState.value = RegisterState.Error("Format email tidak valid")
            return
        }
        
        if (password.isBlank()) {
            _registerState.value = RegisterState.Error("Password tidak boleh kosong")
            return
        }
        
        // Validasi panjang password
        if (password.length < 6) {
            _registerState.value = RegisterState.Error("Password minimal 6 karakter")
            return
        }
        
        // Validasi konfirmasi password
        if (password != confirmPassword) {
            _registerState.value = RegisterState.Error("Konfirmasi password tidak cocok")
            return
        }
        
        // Set state loading
        _registerState.value = RegisterState.Loading
        
        // Proses register di background thread
        viewModelScope.launch {
            try {
                // Cek apakah email sudah terdaftar
                val existingUser = repositori.getUserByEmail(email)
                
                if (existingUser != null) {
                    _registerState.value = RegisterState.Error("Email sudah terdaftar")
                } else {
                    // Hash password
                    val hashedPassword = PasswordHelper.hashPassword(password)
                    
                    // Buat user baru dengan role USER
                    val newUser = User(
                        name = name,
                        email = email,
                        passwordHash = hashedPassword,
                        role = "USER" // default role adalah USER
                    )
                    
                    // Simpan ke database
                    repositori.registerUser(newUser)
                    
                    // Register berhasil
                    _registerState.value = RegisterState.Success
                }
            } catch (e: Exception) {
                // Error saat proses register
                _registerState.value = RegisterState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }
    
    /**
     * Reset state ke Idle
     */
    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}

/**
 * Sealed class untuk state register
 */
sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}
