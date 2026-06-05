package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val passwordSecret: String, // Persist simply
    val businessName: String = "FutureLedger Tech inc.",
    val businessAddress: String = "Cyber Towers, Zone-8",
    val logoPresetIndex: Int = 0 // Customized selected logo option
)
