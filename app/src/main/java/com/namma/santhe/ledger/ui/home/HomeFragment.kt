package com.namma.santhe.ledger.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.namma.santhe.ledger.R
import com.namma.santhe.ledger.adapters.TransactionAdapter
import com.namma.santhe.ledger.databinding.FragmentHomeBinding
import com.namma.santhe.ledger.utils.CurrencyUtils
import com.namma.santhe.ledger.utils.DateUtils
import com.namma.santhe.ledger.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeData()
        setupClickListeners()

        binding.tvDate.text = DateUtils.formatDate(System.currentTimeMillis())
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter()
        binding.rvRecentTransactions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentTransactions.adapter = adapter
        binding.rvRecentTransactions.isNestedScrollingEnabled = false
    }

    private fun observeData() {
        viewModel.totalDues.observe(viewLifecycleOwner) { dues ->
            binding.tvTotalDues.text = CurrencyUtils.formatAmount(dues ?: 0.0)
        }

        viewModel.customerCount.observe(viewLifecycleOwner) { count ->
            binding.tvCustomerCount.text = (count ?: 0).toString()
        }

        viewModel.todayCredit.observe(viewLifecycleOwner) { credit ->
            binding.tvTodaySales.text = CurrencyUtils.formatAmount(credit ?: 0.0)
        }

        viewModel.todayPayment.observe(viewLifecycleOwner) { payment ->
            binding.tvTodayCollection.text = CurrencyUtils.formatAmount(payment ?: 0.0)
        }

        viewModel.recentTransactions.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
            binding.tvNoTransactions.visibility =
                if (transactions.isNullOrEmpty()) View.VISIBLE else View.GONE
            binding.rvRecentTransactions.visibility =
                if (transactions.isNullOrEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.todayTransactionCount.observe(viewLifecycleOwner) { count ->
            binding.tvTxCount.text = "${count ?: 0} transactions today"
        }
    }

    private fun setupClickListeners() {
        binding.fabAddCredit.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_customers)
        }

        binding.cardCustomers.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_customers)
        }

        binding.tvViewAll.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_history)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
