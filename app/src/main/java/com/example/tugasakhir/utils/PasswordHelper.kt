package com.example.tugasakhir.utils

import org.mindrot.jbcrypt.BCrypt

/**
 * Helper class untuk hash dan verify password menggunakan BCrypt
 * 
 * BCrypt adalah algoritma hashing yang aman untuk password
 * Password tidak disimpan dalam bentuk plain text
 */
object PasswordHelper {
    
    /**
     * Hash password menggunakan BCrypt
     * 
     * @param password Password asli yang akan di-hash
     * @return Password yang sudah di-hash
     */
    fun hashPassword(password: String): String {
        return BCrypt.hashpw(password, BCrypt.gensalt())
    }
    
    /**
     * Verifikasi password dengan hash
     * 
     * @param password Password yang diinput user
     * @param hashedPassword Password hash dari database
     * @return true jika password cocok, false jika tidak
     */
    fun verifyPassword(password: String, hashedPassword: String): Boolean {
        return try {
            BCrypt.checkpw(password, hashedPassword)
        } catch (e: Exception) {
            false
        }
    }
}
