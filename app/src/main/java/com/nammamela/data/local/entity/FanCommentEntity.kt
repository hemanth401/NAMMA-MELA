package com.nammamela.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a fan's comment/applause on the Fan Wall.
 * Comments are displayed in chronological order.
 */
@Entity(tableName = "fan_comments")
data class FanCommentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val authorName: String,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isApplause: Boolean = false // true if it's a clap/applause reaction
)
