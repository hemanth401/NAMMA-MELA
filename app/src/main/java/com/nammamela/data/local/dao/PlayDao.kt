package com.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nammamela.data.local.entity.PlayEntity

/**
 * Data Access Object for Play entity.
 * Manages CRUD operations for tonight's play information.
 */
@Dao
interface PlayDao {

    @Query("SELECT * FROM play WHERE id = 1")
    fun getPlay(): LiveData<PlayEntity?>

    @Query("SELECT * FROM play WHERE id = 1")
    suspend fun getPlayDirect(): PlayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePlay(play: PlayEntity)

    @Query("DELETE FROM play")
    suspend fun deleteAll()
}
