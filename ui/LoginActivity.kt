package com.asimofficial.gameutility.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.asimofficial.gameutility.data.LicenseRepository
import com.asimofficial.gameutility.data.LicenseResult
import com.asimofficial.gameutility.data.SessionManager
import com.asimofficial.gameutility.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding:
        ActivityLoginBinding

    private lateinit var sessionManager:
        SessionManager

    private lateinit var repository:
        LicenseRepository

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        sessionManager =
            SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            openHome()
            return
        }

        binding =
            ActivityLoginBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        repository =
            LicenseRepository()

        binding.submitButton.setOnClickListener {
            redeem()
        }
    }

    private fun redeem() {

        val code =
            binding.redeemCodeEditText
                .text
                .toString()
                .trim()

        if (code.isBlank()) {

            binding.redeemCodeEditText.error =
                "Enter your redeem code"

            return
        }

        binding.submitButton.isEnabled =
            false

        binding.progressBar.visibility =
            android.view.View.VISIBLE

        val deviceId =
            Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ANDROID_ID
            )

        if (deviceId.isNullOrBlank()) {

            showError(
                "Unable to identify this device"
            )

            return
        }

        lifecycleScope.launch {

            val result =
                repository.redeemCode(
                    code = code,
                    deviceId = deviceId
                )

            when (result) {

                LicenseResult.Success -> {

                    sessionManager
                        .saveSession(code)

                    openHome()
                }

                LicenseResult.InvalidCode -> {

                    showError(
                        "Invalid redeem code"
                    )
                }

                LicenseResult.AlreadyBound -> {

                    showError(
                        "Code already bound to another device"
                    )
                }

                LicenseResult.Expired -> {

                    showError(
                        "This code has expired"
                    )
                }

                LicenseResult.Disabled -> {

                    showError(
                        "This code is disabled"
                    )
                }

                is LicenseResult.Error -> {

                    showError(
                        result.message
                    )
                }
            }
        }
    }

    private fun showError(
        message: String
    ) {

        binding.submitButton.isEnabled =
            true

        binding.progressBar.visibility =
            android.view.View.GONE

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun openHome() {

        startActivity(
            Intent(
                this,
                HomeActivity::class.java
            )
        )

        finish()
    }
}