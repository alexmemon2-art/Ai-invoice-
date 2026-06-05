package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val itemsSummary: String,
    val amount: Double,
    val status: String = "PENDING", // PENDING, PROCESSING, SHIPPED, DELIVERED
    val date: Long = System.currentTimeMillis()
)
