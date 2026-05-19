package com.namma.santhe.ledger.ui.transaction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.namma.santhe.ledger.databinding.FragmentAddPaymentBinding
import com.namma.santhe.ledger.viewmodel.CustomerViewModel
import com.namma.santhe.ledger.viewmodel.TransactionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddPaymentFragment : Fragment() {

    private var _binding: FragmentAddPaymentBinding? = null
    private val binding get() = _binding!!
    private val transactionViewModel: TransactionViewModel by viewModels()
    private val customerViewModel: CustomerViewModel by viewModels()
    private val args: AddPaymentFragmentArgs by navArgs()

    private val amountBuilder = StringBuilder("0")
    private var currentDue = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val customerId = args.customerId
        customerViewModel.loadCustomer(customerId)

        customerViewModel.selectedCustomer.observe(viewLifecycleOwner) { customer ->
            customer?.let {
                currentDue = it.totalDue
                binding.tvCustomerName.text = it.name
                binding.tvCurrentDue.text = "Pending: ₹${it.totalDue.toLong()}"

                binding.btnFullPayment.setOnClickListener { _ ->
                    amountBuilder.clear()
                    amountBuilder.append(it.totalDue.toLong().toString())
                    updateDisplay()
                }
            }
        }

        setupNumPad()

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSavePayment.setOnClickListener {
            val amount = amountBuilder.toString().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val note = binding.etNote.text.toString().trim()
            binding.btnSavePayment.isEnabled = false
            transactionViewModel.addPaymentTransaction(customerId, amount, note)
        }

        transactionViewModel.operationResult.observe(viewLifecycleOwner) { result ->
            if (result.isSuccess) {
                Toast.makeText(requireContext(), "Payment recorded! ✓", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            } else {
                binding.btnSavePayment.isEnabled = true
                Toast.makeText(requireContext(), "Error recording payment", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupNumPad() {
        updateDisplay()

        val numpad = binding.numpad
        val numMap = mapOf(
            numpad.btn0 to "0", numpad.btn1 to "1", numpad.btn2 to "2",
            numpad.btn3 to "3", numpad.btn4 to "4", numpad.btn5 to "5",
            numpad.btn6 to "6", numpad.btn7 to "7", numpad.btn8 to "8",
            numpad.btn9 to "9"
        )

        numMap.forEach { (button, digit) ->
            button.setOnClickListener { appendDigit(digit) }
        }

        numpad.btnDot.setOnClickListener {
            if (!amountBuilder.contains('.')) {
                if (amountBuilder.isEmpty()) amountBuilder.append("0")
                amountBuilder.append('.')
                updateDisplay()
            }
        }

        numpad.btnBackspace.setOnClickListener {
            if (amountBuilder.length > 1) {
                amountBuilder.deleteCharAt(amountBuilder.length - 1)
            } else {
                amountBuilder.clear()
                amountBuilder.append("0")
            }
            updateDisplay()
        }

        binding.btnClear.setOnClickListener {
            amountBuilder.clear()
            amountBuilder.append("0")
            updateDisplay()
        }
    }

    private fun appendDigit(digit: String) {
        if (amountBuilder.toString() == "0" && digit != ".") {
            amountBuilder.clear()
        }
        val dotIndex = amountBuilder.indexOf('.')
        if (dotIndex >= 0 && amountBuilder.length - dotIndex > 2) return
        if (amountBuilder.length >= 10) return

        amountBuilder.append(digit)
        updateDisplay()
    }

    private fun updateDisplay() {
        binding.tvAmount.text = "₹${amountBuilder}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
