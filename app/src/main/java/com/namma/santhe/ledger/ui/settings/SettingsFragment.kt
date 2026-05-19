package com.namma.santhe.ledger.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.namma.santhe.ledger.databinding.FragmentSettingsBinding
import com.namma.santhe.ledger.utils.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load saved values
        binding.etShopName.setText(preferenceManager.shopName)
        binding.etOwnerName.setText(preferenceManager.ownerName)
        binding.switchDarkMode.isChecked = preferenceManager.isDarkMode

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            preferenceManager.isDarkMode = isChecked
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        binding.btnSaveSettings.setOnClickListener {
            val shopName = binding.etShopName.text.toString().trim()
            val ownerName = binding.etOwnerName.text.toString().trim()

            if (shopName.isEmpty()) {
                binding.tilShopName.error = "Shop name cannot be empty"
                return@setOnClickListener
            }
            binding.tilShopName.error = null

            preferenceManager.shopName = shopName
            preferenceManager.ownerName = ownerName

            Toast.makeText(requireContext(), "Settings saved! ✓", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
