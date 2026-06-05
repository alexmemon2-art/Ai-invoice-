package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val reminderTime: String, // e.g., "10:30 AM" or "04:00 PM"
    val isCompleted: Boolean = false,
    val date: Long = System.currentTimeMillis()
)
