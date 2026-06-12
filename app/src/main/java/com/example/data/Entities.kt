package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val passwordHash: String,
    val isPro: Boolean = false,
    val isAdmin: Boolean = false
)

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val title: String,
    val amount: Double,
    val category: String,
    val dueDate: String,
    val status: String, // "Paid", "Unpaid", "Overdue", "Cancelled"
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "system_config")
data class ConfigEntity(
    @PrimaryKey val id: Int = 1, // Only 1 settings row
    val premiumPrice: Double = 9.99
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val gateway: String, // "Stripe", "PayPal", "Razorpay", "Google Pay"
    val amount: Double,
    val status: String, // "Completed", "Pending", "Failed"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "email_notifications")
data class EmailNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val recipientEmail: String,
    val subject: String,
    val body: String,
    val status: String, // "Sent", "Queued", "Failed"
    val timestamp: Long = System.currentTimeMillis()
)
