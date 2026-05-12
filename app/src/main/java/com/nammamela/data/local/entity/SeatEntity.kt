package com.nammamela.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a single seat in the theater.
 * Seats are identified by row letter and seat number.
 * Available seats are gold, booked seats are red in the UI.
 */
@Entity(tableName = "seats")
data class SeatEntity(
    @PrimaryKey
    val seatId: String, // e.g., "A1", "B5", "J10"
    val row: String,    // e.g., "A", "B", ... "J"
    val number: Int,    // 1-10
    val isBooked: Boolean = false,
    val bookerName: String = ""
)
