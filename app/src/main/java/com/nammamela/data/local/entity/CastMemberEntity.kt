package com.nammamela.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a cast member of the current play.
 * Stores actor name, role, photo, bio, and rating.
 */
@Entity(tableName = "cast_members")
data class CastMemberEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val role: String,
    val photoUrl: String = "",
    val localPhotoPath: String = "",
    val bio: String = "",
    val experience: String = "",
    val awards: String = "",
    val rating: Float = 0f,
    val ratingCount: Int = 0
)
