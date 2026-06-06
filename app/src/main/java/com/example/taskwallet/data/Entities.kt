package com.example.taskwallet.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "tasks")
@Serializable
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val dueDate: Long? = null,
    val priority: Int = 0 // 0: Low, 1: Medium, 2: High
)

@Entity(tableName = "expenses")
@Serializable
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val date: Long,
    val note: String = "",
    val quantity: Int = 1
)

@Entity(tableName = "shopping_items")
@Serializable
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantity: Int = 1,
    val isChecked: Boolean = false,
    val price: Double? = null,
    val isExpiredFromPantry: Boolean = false
)

@Entity(tableName = "pantry_items")
@Serializable
data class PantryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantity: Int = 0,
    val expiryDate: Long? = null,
    val location: String = "Cupboard", // Fridge, Freezer, Cupboard
    val alertDaysBefore: Int = 3
)

@Entity(tableName = "income")
@Serializable
data class Income(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val source: String,
    val amount: Double,
    val date: Long
)

@Entity(tableName = "recurring_payments")
@Serializable
data class RecurringPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val frequency: String, // "Weekly", "Monthly", "Yearly"
    val nextPaymentDate: Long,
    val isAutoPay: Boolean = true
)