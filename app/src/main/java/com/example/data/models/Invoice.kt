package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerId: Int,
    val customerName: String,
    val amount: Double,
    val type: String, // "CREATE" (Debit), "PAYMENT" (Credit)
    val status: String, // "ACTIVE" or "CANCELLED"
    val date: Long = System.currentTimeMillis(),
    val details: String = ""
)
