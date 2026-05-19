package com.namma.santhe.ledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.namma.santhe.ledger.data.local.entities.CustomerEntity
import com.namma.santhe.ledger.data.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val repository: CustomerRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val customers = searchQuery.flatMapLatest { query ->
        if (query.isBlank()) repository.getAllCustomers()
        else repository.searchCustomers(query)
    }.asLiveData()

    private val _selectedCustomer = MutableLiveData<CustomerEntity?>()
    val selectedCustomer: LiveData<CustomerEntity?> = _selectedCustomer

    private val _operationResult = MutableLiveData<Result<Unit>>()
    val operationResult: LiveData<Result<Unit>> = _operationResult

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun loadCustomer(id: Long) {
        viewModelScope.launch {
            _selectedCustomer.value = repository.getCustomerById(id)
        }
    }

    fun addCustomer(name: String, phone: String, address: String) {
        viewModelScope.launch {
            try {
                val customer = CustomerEntity(
                    name = name.trim(),
                    phone = phone.trim(),
                    address = address.trim()
                )
                repository.insertCustomer(customer)
                _operationResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun updateCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            try {
                repository.updateCustomer(customer)
                _operationResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            try {
                repository.deleteCustomer(customer)
                _operationResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _operationResult.value = Result.failure(e)
            }
        }
    }
}
