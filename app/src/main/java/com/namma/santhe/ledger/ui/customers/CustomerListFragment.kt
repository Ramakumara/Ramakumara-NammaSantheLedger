package com.namma.santhe.ledger.ui.customers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.namma.santhe.ledger.R
import com.namma.santhe.ledger.adapters.CustomerAdapter
import com.namma.santhe.ledger.databinding.FragmentCustomerListBinding
import com.namma.santhe.ledger.utils.WhatsAppUtils
import com.namma.santhe.ledger.viewmodel.CustomerViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CustomerListFragment : Fragment() {

    private var _binding: FragmentCustomerListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CustomerViewModel by viewModels()
    private lateinit var adapter: CustomerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomerListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        observeCustomers()

        binding.fabAddCustomer.setOnClickListener {
            findNavController().navigate(R.id.action_customers_to_addCustomer)
        }
    }

    private fun setupRecyclerView() {
        adapter = CustomerAdapter(
            onCustomerClick = { customer ->
                val action = CustomerListFragmentDirections
                    .actionCustomersToDetail(customer.id)
                findNavController().navigate(action)
            },
            onWhatsAppClick = { customer ->
                WhatsAppUtils.sendReminder(
                    requireContext(),
                    customer.phone,
                    customer.name,
                    customer.totalDue
                )
            }
        )
        binding.rvCustomers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCustomers.adapter = adapter
        binding.rvCustomers.setHasFixedSize(false)
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText?.trim() ?: "")
                return true
            }
        })
        binding.searchView.setOnCloseListener {
            viewModel.setSearchQuery("")
            false
        }
    }

    private fun observeCustomers() {
        viewModel.customers.observe(viewLifecycleOwner) { customers ->
            adapter.submitList(customers)
            binding.tvNoCustomers.visibility =
                if (customers.isNullOrEmpty()) View.VISIBLE else View.GONE
            binding.rvCustomers.visibility =
                if (customers.isNullOrEmpty()) View.GONE else View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
