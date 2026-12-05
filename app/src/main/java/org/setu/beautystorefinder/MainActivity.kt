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

/**
 * Main entry point and home menu for BeautyStoreFinder
 *
 * Initialises the shared store data through AppData, sets up the
 * application's saved light/night theme and installs the splash screen
 *
 * Uses CardViews to navigate to StoreListActivity (View Stores),
 * AddEditActivity (Add Store) and MapListActivity (View Map)
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {


        // Read the user's saved night mode preference from SharedPreferences
        // Defaults to light mode if the user has not selected a theme before
        val preferences = getSharedPreferences("theme_preferences", MODE_PRIVATE)
        val isNightMode = preferences.getBoolean("night_mode", false)

        // Convert the saved boolean into an AppCompat light/night mode setting
        val selectedMode =
            if (isNightMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO

        // Only update the application's theme when the mode is different
        if (AppCompatDelegate.getDefaultNightMode() != selectedMode) {
            AppCompatDelegate.setDefaultNightMode(selectedMode)
        }


        // Install AndroidX SplashScreen before calling super.onCreate()
        // The splash theme is configured in themes.xml and AndroidManifest.xml
        installSplashScreen()

        super.onCreate(savedInstanceState)

        // Initialise BeautyStoreMemStore through AppData
        // This loads previously saved stores from beauty_store_list.json
        AppData.initialize(this)

        // Enable Timber debug logging for development
        Timber.plant(Timber.DebugTree())

        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)

        // Night mode switch from activity_menu.xml
        val themeSwitch = findViewById<SwitchCompat>(R.id.themeSwitch)

        // Display the user's current theme preference
        themeSwitch.isChecked = isNightMode

        // Respond when the user turns night mode on or off
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->

            // Save the selected theme so remembered after restarting
            preferences.edit()
                .putBoolean("night_mode", isChecked)
                .apply()

            // Choose the appropriate AppCompat mode
            // AppCompatDelegate applies the loght/night resource variants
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
        // in activity_menu.xml
        val viewStoresCard =
            findViewById<CardView>(R.id.viewStoresCard)

        val addStoreCard =
            findViewById<CardView>(R.id.addStoreCard)

        val viewMapCard =
            findViewById<CardView>(R.id.viewMapCard)

        // Open StoreListActivity to display and search saved beauty stores

        viewStoresCard.setOnClickListener {
            startActivity(
                Intent(this, StoreListActivity::class.java)
            )
        }

        // Open AddEditActivity without a store ID to create a new store
        addStoreCard.setOnClickListener {
            startActivity(
                Intent(this, AddEditActivity::class.java)
            )
        }

        // Open MapListActivity to display saved beauty stores on the map
        viewMapCard.setOnClickListener {
            startActivity(
                Intent(this, MapListActivity::class.java)
            )
        }

    }
}
