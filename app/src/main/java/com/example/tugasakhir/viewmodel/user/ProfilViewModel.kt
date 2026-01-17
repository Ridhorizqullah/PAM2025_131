package com.example.tugasakhir.viewmodel.user

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugasakhir.repositori.RepositoriRental
import com.example.tugasakhir.room.entity.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk Profil User
 * 
 * Menampilkan dan mengedit profil user
 */
class ProfilViewModel(
    private val repositori: RepositoriRental
) : ViewModel() {
    
    // State untuk operasi profil
    private val _profilState = MutableStateFlow<ProfilState>(ProfilState.Idle)
    val profilState: StateFlow<ProfilState> = _profilState
    
    /**
     * Fungsi untuk get data profil user
     */
    fun getUserProfile(userId: Int): LiveData<User> {
        return repositori.getUserById(userId)
    }
    
    /**
     * Fungsi untuk update profil user
     */
    fun updateProfile(user: User, newName: String, newEmail: String) {
        // Validasi input
        if (newName.isBlank()) {
            _profilState.value = ProfilState.Error("Nama tidak boleh kosong")
            return
        }
        
        if (newEmail.isBlank()) {
            _profilState.value = ProfilState.Error("Email tidak boleh kosong")
            return
        }
        
        if (!newEmail.contains("@")) {
            _profilState.value = ProfilState.Error("Format email tidak valid")
            return
        }
        
        _profilState.value = ProfilState.Loading
        
        viewModelScope.launch {
            try {
                // Jika email berubah, cek apakah email baru sudah dipakai
                if (newEmail != user.email) {
                    val existingUser = repositori.getUserByEmail(newEmail)
                    if (existingUser != null) {
                        _profilState.value = ProfilState.Error("Email sudah digunakan")
                        return@launch
                    }
                }
                
                // Update user
                val updatedUser = user.copy(
                    name = newName,
                    email = newEmail
                )
                repositori.updateUser(updatedUser)
                
                _profilState.value = ProfilState.Success("Profil berhasil diupdate")
            } catch (e: Exception) {
                _profilState.value = ProfilState.Error("Gagal update profil: ${e.message}")
            }
        }
    }
    
    /**
     * Reset state
     */
    fun resetState() {
        _profilState.value = ProfilState.Idle
    }
}

/**
 * Sealed class untuk state profil
 */
sealed class ProfilState {
    object Idle : ProfilState()
    object Loading : ProfilState()
    data class Success(val message: String) : ProfilState()
    data class Error(val message: String) : ProfilState()
}
