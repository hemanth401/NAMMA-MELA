package com.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nammamela.data.local.entity.FanCommentEntity

/**
 * Data Access Object for FanComment entity.
 * Manages fan wall comments in chronological order.
 */
@Dao
interface FanCommentDao {

    @Query("SELECT * FROM fan_comments ORDER BY timestamp DESC")
    fun getAllComments(): LiveData<List<FanCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: FanCommentEntity)

    @Delete
    suspend fun deleteComment(comment: FanCommentEntity)

    @Query("DELETE FROM fan_comments")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM fan_comments")
    fun getCommentCount(): LiveData<Int>

    @Query("SELECT * FROM fan_comments ORDER BY timestamp DESC")
    suspend fun getAllCommentsDirect(): List<FanCommentEntity>
}
