package com.example.tugasakhir.room.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan data user (admin dan pelanggan)
 * 
 * Field:
 * - userId: ID unik user (auto-generate)
 * - name: Nama lengkap user
 * - email: Email user (harus unique)
 * - passwordHash: Password yang sudah di-hash dengan BCrypt
 * - role: Role user, bisa "ADMIN" atau "USER"
 */
@Entity(
    tableName = "user",
    indices = [Index(value = ["email"], unique = true)] // email harus unique
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,
    
    val name: String,
    val email: String,
    val passwordHash: String,
    val role: String // "ADMIN" atau "USER"
)
