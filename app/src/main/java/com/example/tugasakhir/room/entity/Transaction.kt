package com.example.tugasakhir.room.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan data transaksi rental kamera
 * 
 * Field:
 * - transactionId: ID unik transaksi (auto-generate)
 * - userId: ID user yang melakukan transaksi (foreign key ke User)
 * - startDate: Tanggal mulai sewa (format: "yyyy-MM-dd")
 * - endDate: Tanggal selesai sewa (format: "yyyy-MM-dd")
 * - totalPrice: Total harga transaksi
 * - paymentProofPath: Path file bukti pembayaran
 * - status: Status transaksi, bisa "MENUNGGU", "LUNAS", atau "BATAL"
 */
@Entity(
    tableName = "transaction",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val transactionId: Int = 0,
    
    val userId: Int,
    val startDate: String,
    val endDate: String,
    val totalPrice: Double,
    val paymentProofPath: String,
    val status: String // "MENUNGGU", "LUNAS", atau "BATAL"
)
