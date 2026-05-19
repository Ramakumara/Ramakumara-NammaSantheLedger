package com.namma.santhe.ledger.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.namma.santhe.ledger.data.local.dao.CustomerDao
import com.namma.santhe.ledger.data.local.dao.TransactionDao
import com.namma.santhe.ledger.data.local.entities.CustomerEntity
import com.namma.santhe.ledger.data.local.entities.TransactionEntity

@Database(
    entities = [CustomerEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao
}
