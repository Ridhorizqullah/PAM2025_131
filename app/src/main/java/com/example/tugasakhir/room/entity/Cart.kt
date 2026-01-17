package com.example.tugasakhir.room.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan data keranjang belanja user
 * 
 * Field:
 * - cartId: ID unik item keranjang (auto-generate)
 * - userId: ID user pemilik keranjang (foreign key ke User)
 * - cameraId: ID kamera yang ditambahkan ke keranjang (foreign key ke Camera)
 */
@Entity(
    tableName = "cart",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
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
        Index(value = ["userId"]),
        Index(value = ["cameraId"])
    ]
)
data class Cart(
    @PrimaryKey(autoGenerate = true)
    val cartId: Int = 0,
    
    val userId: Int,
    val cameraId: Int
)
