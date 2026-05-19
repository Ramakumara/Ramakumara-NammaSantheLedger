package com.namma.santhe.ledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.namma.santhe.ledger.data.local.entities.CustomerEntity
import com.namma.santhe.ledger.data.local.entities.TransactionEntity
import com.namma.santhe.ledger.data.repository.CustomerRepository
import com.namma.santhe.ledger.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository
) : ViewModel() {

    val allTransactions = transactionRepository.getAllTransactions().asLiveData()

    private val _customerTransactions = MutableLiveData<List<TransactionEntity>>()
    val customerTransactions: LiveData<List<TransactionEntity>> = _customerTransactions

    private val _selectedCustomer = MutableLiveData<CustomerEntity?>()
    val selectedCustomer: LiveData<CustomerEntity?> = _selectedCustomer

    private val _operationResult = MutableLiveData<Result<Unit>>()
    val operationResult: LiveData<Result<Unit>> = _operationResult

    fun loadCustomer(customerId: Long) {
        viewModelScope.launch {
            _selectedCustomer.value = customerRepository.getCustomerById(customerId)
            transactionRepository.getTransactionsByCustomer(customerId).collect { list ->
                _customerTransactions.value = list
            }
        }
    }

    fun addCreditTransaction(customerId: Long, amount: Double, note: String) {
        viewModelScope.launch {
            try {
                val transaction = TransactionEntity(
                    customerId = customerId,
                    type = "CREDIT",
                    amount = amount,
                    note = note
                )
                transactionRepository.insertTransaction(transaction)
                customerRepository.addToTotalDue(customerId, amount)
                _operationResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun addPaymentTransaction(customerId: Long, amount: Double, note: String) {
        viewModelScope.launch {
            try {
                val transaction = TransactionEntity(
                    customerId = customerId,
                    type = "PAYMENT",
                    amount = amount,
                    note = note
                )
                transactionRepository.insertTransaction(transaction)
                // Subtract payment from due (negative amount)
                customerRepository.addToTotalDue(customerId, -amount)
                _operationResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }
}
