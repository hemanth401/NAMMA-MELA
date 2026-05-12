package com.nammamela.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing the current play/drama being performed tonight.
 * Only one play is active at a time (single-drama event management).
 */
@Entity(tableName = "play")
data class PlayEntity(
    @PrimaryKey
    val id: Int = 1, // Single play - always ID 1
    val name: String = "Sangeetha Sowbhagya",
    val posterUrl: String = "https://picsum.photos/seed/drama/800/1200",
    val duration: String = "3 Hours",
    val synopsis: String = "A tale of love, betrayal, and redemption set against the backdrop of a royal court. Watch as destinies collide and ancient prophecies unfold in this spectacular theatrical experience.",
    val date: String = "Tonight",
    val venue: String = "Village Mela Ground",
    val showTime: String = "7:30 PM"
)
