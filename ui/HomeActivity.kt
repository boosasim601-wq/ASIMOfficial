package com.asimofficial.gameutility.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.asimofficial.gameutility.databinding.ActivityHomeBinding
import com.asimofficial.gameutility.model.GameApp
import com.asimofficial.gameutility.service.OverlayService
import com.asimofficial.gameutility.util.GameDetector

class HomeActivity : AppCompatActivity() {

    private lateinit var binding:
        ActivityHomeBinding

    private lateinit var adapter:
        GameAdapter

    private val selectedPackageLauncher =
        registerForActivityResult(
            ActivityResultContracts
                .StartActivityForResult()
        ) {
            loadGames()
        }

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityHomeBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        adapter =
            GameAdapter { game ->
                launchGame(game)
            }

        binding.gamesRecyclerView.adapter =
            adapter

        binding.addButton.setOnClickListener {
            openAppSettings()
        }

        binding.overlayPermissionButton
            .setOnClickListener {
                requestOverlayPermission()
            }

        loadGames()
    }

    override fun onResume() {
        super.onResume()

        updateOverlayPermissionUI()
        loadGames()
    }

    private fun loadGames() {

        val games =
            GameDetector
                .getInstalledGames(this)

        adapter.submitList(games)

        binding.emptyView.visibility =
            if (games.isEmpty()) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
    }

    private fun launchGame(
        game: GameApp
    ) {

        if (!Settings.canDrawOverlays(this)) {

            requestOverlayPermission()

            Toast.makeText(
                this,
                "Allow overlay permission first",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val launchIntent =
            packageManager
                .getLaunchIntentForPackage(
                    game.packageName
                )

        if (launchIntent == null) {

            Toast.makeText(
                this,
                "Unable to launch ${game.appName}",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val serviceIntent =
            Intent(
                this,
                OverlayService::class.java
            )

        ContextCompat
            .startForegroundService(
                this,
                serviceIntent
            )

        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK
        )

        startActivity(launchIntent)
    }

    private fun requestOverlayPermission() {

        if (Settings.canDrawOverlays(this)) {
            return
        }

        val intent =
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse(
                    "package:$packageName"
                )
            )

        selectedPackageLauncher.launch(intent)
    }

    private fun updateOverlayPermissionUI() {

        val allowed =
            Settings.canDrawOverlays(this)

        binding.overlayStatus.text =
            if (allowed) {
                "Overlay permission: ENABLED"
            } else {
                "Overlay permission: REQUIRED"
            }
    }

    private fun openAppSettings() {

        /*
         * Android does not expose a universal "pick any installed
         * application" contract on every supported device.
         *
         * The application settings screen provides a safe manual
         * route. Automatically detected games remain in the list.
         */
        val intent =
            Intent(
                Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS
            )

        startActivity(intent)
    }
}