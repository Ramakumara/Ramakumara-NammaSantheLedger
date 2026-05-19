package com.namma.santhe.ledger.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.namma.santhe.ledger.databinding.ActivityOnboardingBinding
import com.namma.santhe.ledger.ui.MainActivity
import com.namma.santhe.ledger.utils.PreferenceManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    @Inject
    lateinit var preferenceManager: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGetStarted.setOnClickListener {
            preferenceManager.isOnboardingComplete = true
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
