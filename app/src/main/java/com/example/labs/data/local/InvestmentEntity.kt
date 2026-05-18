package com.example.labs.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
enum class SyncStatus { SYNCED, PENDING, ERROR }
@Entity(
    tableName = "investments",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = arrayOf("id"),
            childColumns = arrayOf("userId"),
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class InvestmentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val investedAmount: Double,
    val principalAmount: Double,
    val currency: String,
    val isCompoundInterest: Boolean,
    val creationDate: String,
    val syncStatus: SyncStatus
)