package com.example.labs.data.repository

import com.example.labs.data.local.InvestmentDao
import com.example.labs.data.local.InvestmentEntity
import com.example.labs.data.local.TransactionDao
import com.example.labs.data.local.TransactionEntity
import com.example.labs.data.local.SyncStatus
import com.example.labs.data.remote.InvestmentApiService
import com.example.labs.data.remote.InvestmentRequest
import com.example.labs.model.Investment
import com.example.labs.ui.navigation.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.IOException

class InvestmentRepository(
    private val localDb: InvestmentDao,
    private val transactionDao: TransactionDao,
    private val apiService: InvestmentApiService
) {
    fun getInvestmentsForUser(userId: String): Flow<List<InvestmentEntity>> {
        return localDb.getInvestmentsForUser(userId)
    }

    suspend fun refreshInvestmentsFromServer(userId: String) {
        withContext(Dispatchers.IO) {
            try {
                val remoteInvestments = apiService.getInvestmentsByUser(userId)
                remoteInvestments.forEach { remoteInv ->
                    val entity = remoteInv.toEntity().copy(syncStatus = SyncStatus.SYNCED)
                    localDb.insertInvestment(entity)
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Додавання нової інвестиції (Offline-First)
     */
    suspend fun addInvestment(investment: Investment) {
        withContext(Dispatchers.IO) {
            val localEntity = investment.toEntity().copy(syncStatus = SyncStatus.PENDING)
            localDb.insertInvestment(localEntity)

            try {
                val networkRequest = InvestmentRequest(
                    id = investment.id,
                    userId = investment.userId,
                    title = investment.title,
                    investedAmount = investment.investedAmount,
                    principalAmount = investment.principalAmount,
                    currency = investment.currency,
                    isCompoundInterest = investment.isCompoundInterest,
                    creationDate = investment.creationDate.toString()
                )

                apiService.createInvestment(networkRequest)
                localDb.insertInvestment(localEntity.copy(syncStatus = SyncStatus.SYNCED))
                android.util.Log.d("BACKEND_TEST", "Інвестиція успішно синхронізована з сервером!")
            } catch (e: IOException) {
                android.util.Log.e("BACKEND_TEST", "Оффлайн режим: інвестиція збережена локально в Room")
            } catch (e: Exception) {
                android.util.Log.e("BACKEND_TEST", "Помилка сервера при збереженні інвестиції", e)
            }
        }
    }

    suspend fun updateInvestment(investment: Investment) {
        withContext(Dispatchers.IO) {
            val localEntity = investment.toEntity().copy(syncStatus = SyncStatus.PENDING)
            localDb.updateInvestment(localEntity)

            try {
                val networkRequest = InvestmentRequest(
                    id = investment.id,
                    userId = investment.userId,
                    title = investment.title,
                    investedAmount = investment.investedAmount,
                    principalAmount = investment.principalAmount,
                    currency = investment.currency,
                    isCompoundInterest = investment.isCompoundInterest,
                    creationDate = investment.creationDate.toString()
                )
                apiService.createInvestment(networkRequest)
                localDb.updateInvestment(localEntity.copy(syncStatus = SyncStatus.SYNCED))
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun getTransactions(investmentId: String): Flow<List<TransactionEntity>> {
        return transactionDao.getTransactionsForInvestment(investmentId)
    }

    suspend fun addTransaction(transaction: TransactionEntity) {
        withContext(Dispatchers.IO) {
            transactionDao.insertTransaction(transaction)
        }
    }
}