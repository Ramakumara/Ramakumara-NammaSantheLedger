package com.namma.santhe.ledger.data.repository

import com.namma.santhe.ledger.data.local.dao.TransactionDao
import com.namma.santhe.ledger.data.local.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun getAllTransactions(): Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()

    fun getTransactionsByCustomer(customerId: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByCustomer(customerId)

    fun getTransactionsByDateRange(start: Long, end: Long): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByDateRange(start, end)

    fun getRecentTransactions(limit: Int = 10): Flow<List<TransactionEntity>> =
        transactionDao.getRecentTransactions(limit)

    fun getTotalCreditForDay(start: Long, end: Long): Flow<Double> =
        transactionDao.getTotalCreditForDay(start, end)

    fun getTotalPaymentForDay(start: Long, end: Long): Flow<Double> =
        transactionDao.getTotalPaymentForDay(start, end)

    fun getTransactionCountForDay(start: Long, end: Long): Flow<Int> =
        transactionDao.getTransactionCountForDay(start, end)

    suspend fun insertTransaction(transaction: TransactionEntity): Long =
        transactionDao.insertTransaction(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        transactionDao.deleteTransaction(transaction)
}
