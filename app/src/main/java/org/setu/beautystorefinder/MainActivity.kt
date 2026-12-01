package org.setu.beautystorefinder

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
// import android.widget.Button unused, went for CardView option here instead for aesthetics
import android.content.Intent
import androidx.cardview.widget.CardView
import timber.log.Timber
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {


        // Load the user's saved theme preference
        val preferences = getSharedPreferences("theme_preferences", MODE_PRIVATE)
        val isNightMode = preferences.getBoolean("night_mode", false)

        val selectedMode =
            if (isNightMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO

        // Only change the theme if necessary
        if (AppCompatDelegate.getDefaultNightMode() != selectedMode) {
            AppCompatDelegate.setDefaultNightMode(selectedMode)
        }

        // Initialise the splash screen
        installSplashScreen()

        super.onCreate(savedInstanceState)
        AppData.initialize(this)

        Timber.plant(Timber.DebugTree())

        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)

        // Night mode switch
        val themeSwitch = findViewById<SwitchCompat>(R.id.themeSwitch)

        // Display the user's current theme preference
        themeSwitch.isChecked = isNightMode

        themeSwitch.setOnCheckedChangeListener { _, isChecked ->

            // Save the selected theme
            preferences.edit()
                .putBoolean("night_mode", isChecked)
                .apply()

            // Apply light or night mode
            val newMode =
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO

            if (AppCompatDelegate.getDefaultNightMode() != newMode) {
                AppCompatDelegate.setDefaultNightMode(newMode)
            }

        }


        // Adjusts screen padding to prevent content overlapping the system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Home menu cards navigate to the store list and store screens ( view stores and add stores)
        val viewStoresCard =
            findViewById<CardView>(R.id.viewStoresCard)

        val addStoreCard =
            findViewById<CardView>(R.id.addStoreCard)

        val viewMapCard =
            findViewById<CardView>(R.id.viewMapCard)

        viewStoresCard.setOnClickListener {
            startActivity(
                Intent(this, StoreListActivity::class.java)
            )
        }

        addStoreCard.setOnClickListener {
            startActivity(
                Intent(this, AddEditActivity::class.java)
            )
        }

        viewMapCard.setOnClickListener {
            startActivity(
                Intent(this, MapListActivity::class.java)
            )
        }

    }
}
