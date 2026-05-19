package com.namma.santhe.ledger.ui.customers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.namma.santhe.ledger.databinding.FragmentAddCustomerBinding
import com.namma.santhe.ledger.viewmodel.CustomerViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AddCustomerFragment : Fragment() {

    private var _binding: FragmentAddCustomerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CustomerViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCustomerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val address = binding.etAddress.text.toString().trim()

            if (name.isEmpty()) {
                binding.tilName.error = "Customer name is required"
                return@setOnClickListener
            } else {
                binding.tilName.error = null
            }

            if (phone.isEmpty()) {
                binding.tilPhone.error = "Phone number is required"
                return@setOnClickListener
            } else {
                binding.tilPhone.error = null
            }

            binding.btnSave.isEnabled = false
            viewModel.addCustomer(name, phone, address)
        }

        viewModel.operationResult.observe(viewLifecycleOwner) { result ->
            if (result.isSuccess) {
                Toast.makeText(requireContext(), "Customer added successfully! ✓", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            } else {
                binding.btnSave.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    "Error: ${result.exceptionOrNull()?.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
