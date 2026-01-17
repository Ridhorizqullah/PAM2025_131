package com.example.tugasakhir.room.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.tugasakhir.room.entity.User

/**
 * DAO untuk operasi database User
 * Berisi fungsi-fungsi untuk login, register, dan update profil
 */
@Dao
interface UserDao {
    
    /**
     * Tambah user baru (untuk register)
     */
    @Insert
    suspend fun insert(user: User)
    
    /**
     * Cari user berdasarkan email (untuk login)
     * Return null jika tidak ditemukan
     */
    @Query("SELECT * FROM user WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?
    
    /**
     * Ambil data user berdasarkan ID
     */
    @Query("SELECT * FROM user WHERE userId = :userId")
    fun getUserById(userId: Int): LiveData<User>
    
    /**
     * Update data user (untuk edit profil)
     */
    @Update
    suspend fun updateUser(user: User)
}
