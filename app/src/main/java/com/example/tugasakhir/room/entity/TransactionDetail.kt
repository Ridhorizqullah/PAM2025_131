package com.example.tugasakhir.room.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan detail item dalam transaksi
 * 
 * Field:
 * - detailId: ID unik detail transaksi (auto-generate)
 * - transactionId: ID transaksi (foreign key ke Transaction)
 * - cameraId: ID kamera yang disewa (foreign key ke Camera)
 * - pricePerDay: Harga per hari saat transaksi dibuat (snapshot harga)
 */
@Entity(
    tableName = "transaction_detail",
    foreignKeys = [
        ForeignKey(
            entity = Transaction::class,
            parentColumns = ["transactionId"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Camera::class,
            parentColumns = ["cameraId"],
            childColumns = ["cameraId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["transactionId"]),
        Index(value = ["cameraId"])
    ]
)
data class TransactionDetail(
    @PrimaryKey(autoGenerate = true)
    val detailId: Int = 0,
    
    val transactionId: Int,
    val cameraId: Int,
    val pricePerDay: Double
)
