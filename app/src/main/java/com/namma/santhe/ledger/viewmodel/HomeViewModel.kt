package com.namma.santhe.ledger.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.namma.santhe.ledger.data.repository.CustomerRepository
import com.namma.santhe.ledger.data.repository.TransactionRepository
import com.namma.santhe.ledger.utils.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val customerRepository: CustomerRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val todayStart = DateUtils.getTodayStart()
    private val todayEnd = DateUtils.getTodayEnd()

    val totalDues = customerRepository.getTotalDues().asLiveData()

    val customerCount = customerRepository.getCustomerCount().asLiveData()

    val recentTransactions = transactionRepository.getRecentTransactions(10).asLiveData()

    val todayCredit = transactionRepository.getTotalCreditForDay(todayStart, todayEnd).asLiveData()

    val todayPayment = transactionRepository.getTotalPaymentForDay(todayStart, todayEnd).asLiveData()

    val todayTransactionCount =
        transactionRepository.getTransactionCountForDay(todayStart, todayEnd).asLiveData()
}
