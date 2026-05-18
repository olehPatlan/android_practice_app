package com.example.labs.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = InvestmentEntity::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("investmentId"),
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["investmentId"])]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val investmentId: String,
    val amount: Double,
    val type: String,
    val date: String
)