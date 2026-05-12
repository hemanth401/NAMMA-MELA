package com.nammamela.util

/**
 * Application-wide constants for Namma Mela.
 * Centralizes configuration values for easy modification.
 */
object Constants {
    // Seat Configuration
    const val SEAT_ROWS = 10          // Number of rows (A-J)
    const val SEATS_PER_ROW = 10      // Number of seats per row
    const val MIN_ROWS = 5
    const val MAX_ROWS = 20

    // Manager PIN
    const val DEFAULT_MANAGER_PIN = "1234"
    const val PREF_MANAGER_PIN = "manager_pin"
    const val PREF_NAME = "namma_mela_prefs"

    // Image placeholder
    const val PLACEHOLDER_POSTER = "https://picsum.photos/seed/poster/800/1200"
    const val PLACEHOLDER_ACTOR = "https://picsum.photos/seed/person/400/400"
}
