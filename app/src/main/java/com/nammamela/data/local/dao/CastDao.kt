package com.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nammamela.data.local.entity.CastMemberEntity

/**
 * Data Access Object for CastMember entity.
 * Manages cast listing for the current play.
 */
@Dao
interface CastDao {

    @Query("SELECT * FROM cast_members ORDER BY id ASC")
    fun getAllCastMembers(): LiveData<List<CastMemberEntity>>

    @Query("SELECT * FROM cast_members ORDER BY id ASC")
    suspend fun getAllCastMembersDirect(): List<CastMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCastMember(castMember: CastMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(castMembers: List<CastMemberEntity>)

    @Update
    suspend fun updateCastMember(castMember: CastMemberEntity)

    @Delete
    suspend fun deleteCastMember(castMember: CastMemberEntity)

    @Query("DELETE FROM cast_members")
    suspend fun deleteAll()

    @Query("UPDATE cast_members SET rating = :newRating, ratingCount = ratingCount + 1 WHERE id = :castId")
    suspend fun updateRating(castId: Int, newRating: Float)
}
