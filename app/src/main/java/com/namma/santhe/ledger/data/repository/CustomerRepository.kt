package com.namma.santhe.ledger.data.repository

import com.namma.santhe.ledger.data.local.dao.CustomerDao
import com.namma.santhe.ledger.data.local.entities.CustomerEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepository @Inject constructor(
    private val customerDao: CustomerDao
) {
    fun getAllCustomers(): Flow<List<CustomerEntity>> = customerDao.getAllCustomers()

    fun searchCustomers(query: String): Flow<List<CustomerEntity>> =
        customerDao.searchCustomers(query)

    fun getTotalDues(): Flow<Double> = customerDao.getTotalDues()

    fun getCustomerCount(): Flow<Int> = customerDao.getCustomerCount()

    fun getCustomersWithDues(): Flow<List<CustomerEntity>> = customerDao.getCustomersWithDues()

    suspend fun getCustomerById(id: Long): CustomerEntity? = customerDao.getCustomerById(id)

    suspend fun insertCustomer(customer: CustomerEntity): Long =
        customerDao.insertCustomer(customer)

    suspend fun updateCustomer(customer: CustomerEntity) = customerDao.updateCustomer(customer)

    suspend fun deleteCustomer(customer: CustomerEntity) = customerDao.deleteCustomer(customer)

    suspend fun addToTotalDue(customerId: Long, amount: Double) =
        customerDao.addToTotalDue(customerId, amount)
}
