package com.namma.santhe.ledger.ui.reports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.namma.santhe.ledger.databinding.FragmentReportsBinding
import com.namma.santhe.ledger.utils.CurrencyUtils
import com.namma.santhe.ledger.utils.DateUtils
import com.namma.santhe.ledger.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReportsFragment : Fragment() {

    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvReportDate.text = "Report for: ${DateUtils.formatDate(System.currentTimeMillis())}"

        viewModel.todayCredit.observe(viewLifecycleOwner) { credit ->
            val v = credit ?: 0.0
            binding.tvTodaySales.text = CurrencyUtils.formatAmount(v)
        }

        viewModel.todayPayment.observe(viewLifecycleOwner) { payment ->
            val v = payment ?: 0.0
            binding.tvTodayCollection.text = CurrencyUtils.formatAmount(v)
        }

        viewModel.totalDues.observe(viewLifecycleOwner) { dues ->
            val v = dues ?: 0.0
            binding.tvTotalPending.text = CurrencyUtils.formatAmount(v)
            binding.tvDailySummary.text = buildSummary(v)
        }

        viewModel.customerCount.observe(viewLifecycleOwner) { count ->
            binding.tvTotalCustomers.text = (count ?: 0).toString()
        }

        viewModel.todayTransactionCount.observe(viewLifecycleOwner) { count ->
            binding.tvTodayTxCount.text = (count ?: 0).toString()
        }
    }

    private fun buildSummary(totalDues: Double): String {
        return if (totalDues > 0) {
            "Total pending dues are ${CurrencyUtils.formatAmount(totalDues)}. " +
                    "Send WhatsApp reminders from the customer list."
        } else {
            "Great! No pending dues today. All customers are settled. 🎉"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
