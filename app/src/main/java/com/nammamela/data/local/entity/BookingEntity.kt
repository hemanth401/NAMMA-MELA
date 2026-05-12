package com.nammamela.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a booking/ticket.
 * Stores seat IDs, booker info, play details, and QR data.
 */
@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val bookingId: String,       // Unique booking reference e.g. "NM-20260506-001"
    val bookerName: String,
    val seatIds: String,          // Comma-separated: "A3,A4,A5"
    val seatCount: Int,
    val playName: String,
    val showTime: String,
    val venue: String,
    val date: String,
    val timestamp: Long = System.currentTimeMillis(),
    val qrData: String = "",     // JSON string for QR encoding
    val isActive: Boolean = true
)
