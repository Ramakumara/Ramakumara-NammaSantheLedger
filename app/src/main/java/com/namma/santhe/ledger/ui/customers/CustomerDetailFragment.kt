package com.namma.santhe.ledger.ui.customers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.namma.santhe.ledger.adapters.TransactionAdapter
import com.namma.santhe.ledger.databinding.FragmentCustomerDetailBinding
import com.namma.santhe.ledger.utils.CurrencyUtils
import com.namma.santhe.ledger.utils.WhatsAppUtils
import com.namma.santhe.ledger.viewmodel.CustomerViewModel
import com.namma.santhe.ledger.viewmodel.TransactionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CustomerDetailFragment : Fragment() {

    private var _binding: FragmentCustomerDetailBinding? = null
    private val binding get() = _binding!!
    private val customerViewModel: CustomerViewModel by viewModels()
    private val transactionViewModel: TransactionViewModel by viewModels()
    private val args: CustomerDetailFragmentArgs by navArgs()
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomerDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val customerId = args.customerId

        customerViewModel.loadCustomer(customerId)
        transactionViewModel.loadCustomer(customerId)

        adapter = TransactionAdapter()
        binding.rvTransactions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTransactions.adapter = adapter
        binding.rvTransactions.isNestedScrollingEnabled = false

        observeCustomer(customerId)
        observeTransactions()

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                com.namma.santhe.ledger.R.id.action_delete -> {
                    showDeleteConfirmation()
                    true
                }
                else -> false
            }
        }
    }

    private fun observeCustomer(customerId: Long) {
        customerViewModel.selectedCustomer.observe(viewLifecycleOwner) { customer ->
            customer ?: return@observe

            binding.tvCustomerName.text = customer.name
            binding.tvCustomerPhone.text = customer.phone.ifEmpty { "No phone" }
            binding.tvCustomerAddress.text = customer.address.ifEmpty { "No address" }
            binding.tvInitial.text = customer.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            binding.tvTotalDue.text = CurrencyUtils.formatAmount(customer.totalDue)

            if (customer.totalDue > 0) {
                binding.tvDueStatus.text = "PENDING DUE"
                binding.tvDueStatus.setBackgroundResource(com.namma.santhe.ledger.R.drawable.bg_badge_pending)
                binding.tvTotalDue.setTextColor(
                    requireContext().getColor(com.namma.santhe.ledger.R.color.credit_red)
                )
            } else {
                binding.tvDueStatus.text = "ALL CLEAR ✓"
                binding.tvDueStatus.setBackgroundResource(com.namma.santhe.ledger.R.drawable.bg_badge_clear)
                binding.tvTotalDue.setTextColor(
                    requireContext().getColor(com.namma.santhe.ledger.R.color.payment_green)
                )
            }

            binding.btnWhatsApp.setOnClickListener {
                if (customer.phone.isEmpty()) {
                    Toast.makeText(requireContext(), "No phone number saved", Toast.LENGTH_SHORT).show()
                } else {
                    WhatsAppUtils.sendReminder(
                        requireContext(), customer.phone, customer.name, customer.totalDue
                    )
                }
            }

            binding.btnAddCredit.setOnClickListener {
                val action = CustomerDetailFragmentDirections.actionDetailToCredit(customerId)
                findNavController().navigate(action)
            }

            binding.btnAddPayment.setOnClickListener {
                val action = CustomerDetailFragmentDirections.actionDetailToPayment(customerId)
                findNavController().navigate(action)
            }
        }

        customerViewModel.operationResult.observe(viewLifecycleOwner) { result ->
            if (result.isSuccess) {
                findNavController().popBackStack()
            }
        }
    }

    private fun observeTransactions() {
        transactionViewModel.customerTransactions.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
            binding.tvNoTransactions.visibility =
                if (transactions.isNullOrEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun showDeleteConfirmation() {
        customerViewModel.selectedCustomer.value?.let { customer ->
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Customer")
                .setMessage("Delete ${customer.name}? All transactions will be deleted too.")
                .setPositiveButton("Delete") { _, _ ->
                    customerViewModel.deleteCustomer(customer)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
