package com.example.labs.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [InvestmentEntity::class, TransactionEntity::class, UserEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun investmentDao(): InvestmentDao
    abstract fun transactionDao(): TransactionDao
    abstract fun userDao(): UserDao
}