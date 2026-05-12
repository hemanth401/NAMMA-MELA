package com.nammamela.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.nammamela.R
import com.nammamela.util.LocaleHelper

class MainActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLocale(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_main)

            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            val navController = navHostFragment.navController

            val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.setupWithNavController(navController)

            // Hide bottom nav on detail/confirmation screens
            navController.addOnDestinationChangedListener { _, destination, _ ->
                try {
                    when (destination.id) {
                        R.id.navigation_cast_detail,
                        R.id.navigation_booking_confirmation,
                        R.id.navigation_admin -> bottomNav.visibility = View.GONE
                        else -> bottomNav.visibility = View.VISIBLE
                    }
                } catch (_: Exception) {
                    bottomNav.visibility = View.VISIBLE
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "CRITICAL: onCreate failed", e)
        }
    }
}
