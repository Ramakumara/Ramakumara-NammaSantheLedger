package com.namma.santhe.ledger.ui

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.namma.santhe.ledger.R
import com.namma.santhe.ledger.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private val topLevelIds = setOf(
        R.id.homeFragment,
        R.id.customerListFragment,
        R.id.transactionHistoryFragment,
        R.id.reportsFragment,
        R.id.settingsFragment
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        setupBottomNavigation()
        setupBackNavigation()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            navigateToTopLevel(item.itemId)
            true
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val selectedItemId = when (destination.id) {
                R.id.addCustomerFragment,
                R.id.customerDetailFragment,
                R.id.addCreditFragment,
                R.id.addPaymentFragment -> R.id.customerListFragment
                else -> destination.id
            }

            if (selectedItemId in topLevelIds) {
                binding.bottomNavigation.menu.findItem(selectedItemId)?.isChecked = true
            }
        }
    }

    private fun navigateToTopLevel(destinationId: Int) {
        if (navController.currentDestination?.id == destinationId) return

        val popped = navController.popBackStack(destinationId, false)
        if (!popped) {
            navController.navigate(destinationId)
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentDestinationId = navController.currentDestination?.id

                when {
                    currentDestinationId == R.id.homeFragment -> finish()
                    currentDestinationId in topLevelIds -> {
                        if (!navController.popBackStack(R.id.homeFragment, false)) {
                            navController.navigate(R.id.homeFragment)
                        }
                    }
                    !navController.popBackStack() -> finish()
                }
            }
        })
    }
}
