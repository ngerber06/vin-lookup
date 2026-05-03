package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val scanLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val vin = result.data?.getStringExtra(ScannerActivity.EXTRA_VIN) ?: return@registerForActivityResult
            binding.vinInput.setText(vin)
            openResults(vin)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.scanButton.setOnClickListener {
            scanLauncher.launch(Intent(this, ScannerActivity::class.java))
        }

        binding.searchButton.setOnClickListener {
            val vin = binding.vinInput.text.toString().trim().uppercase()
            if (!isValidVin(vin)) {
                binding.vinInputLayout.error = "Enter a valid 17-character VIN"
                return@setOnClickListener
            }
            binding.vinInputLayout.error = null
            openResults(vin)
        }

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun openResults(vin: String) {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val urlTemplate = prefs.getString(KEY_DEALER_URL, "") ?: ""
        if (urlTemplate.isBlank()) {
            Toast.makeText(this, "Set your dealer URL in Settings first", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, SettingsActivity::class.java))
            return
        }
        val url = urlTemplate.replace("{vin}", vin)
        startActivity(Intent(this, ResultActivity::class.java).apply {
            putExtra(ResultActivity.EXTRA_URL, url)
            putExtra(ResultActivity.EXTRA_VIN, vin)
        })
    }

    companion object {
        const val PREFS_NAME = "vin_lookup_prefs"
        const val KEY_DEALER_URL = "dealer_url"

        fun isValidVin(vin: String): Boolean =
            vin.length == 17 && vin.matches(Regex("[A-HJ-NPR-Z0-9]{17}"))
    }
}
