package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "estimates")
data class Estimate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val itemsSummary: String, // String representation of products/services
    val amount: Double,
    val status: String = "PENDING", // "PENDING", "APPROVED", "CONVERTED"
    val date: Long = System.currentTimeMillis(),
    val validUntil: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L) // Valid for 7 days
)
