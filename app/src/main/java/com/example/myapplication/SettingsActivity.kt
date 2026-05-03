package com.example.myapplication

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.apply {
            title = "Dealer Settings"
            setDisplayHomeAsUpEnabled(true)
        }

        val prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE)
        val saved = prefs.getString(MainActivity.KEY_DEALER_URL, "") ?: ""
        if (saved.isNotBlank()) binding.urlInput.setText(saved)

        if (intent.getBooleanExtra(EXTRA_MISSING_URL, false)) {
            binding.urlInputLayout.helperText = "Required — enter your dealer search URL"
        }

        binding.saveButton.setOnClickListener {
            val url = binding.urlInput.text.toString().trim()
            when {
                url.isBlank() -> binding.urlInputLayout.error = "URL cannot be empty"
                !url.startsWith("http") -> binding.urlInputLayout.error = "URL must start with http:// or https://"
                !url.contains("{vin}") -> binding.urlInputLayout.error = "URL must include {vin} placeholder"
                else -> {
                    binding.urlInputLayout.error = null
                    prefs.edit().putString(MainActivity.KEY_DEALER_URL, url).apply()
                    Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    companion object {
        const val EXTRA_MISSING_URL = "extra_missing_url"
    }
}
