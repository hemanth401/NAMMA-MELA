package com.nammamela.data.repository

import androidx.lifecycle.LiveData
import com.nammamela.data.local.dao.CastDao
import com.nammamela.data.local.entity.CastMemberEntity

/**
 * Repository for Cast data. Abstracts data access from the ViewModel.
 * Manages the cast list for the current play.
 */
class CastRepository(private val castDao: CastDao) {

    val allCastMembers: LiveData<List<CastMemberEntity>> = castDao.getAllCastMembers()

    suspend fun getAllCastDirect(): List<CastMemberEntity> = castDao.getAllCastMembersDirect()

    suspend fun insertCastMember(castMember: CastMemberEntity) {
        castDao.insertCastMember(castMember)
    }

    suspend fun insertAll(castMembers: List<CastMemberEntity>) {
        castDao.insertAll(castMembers)
    }

    suspend fun updateCastMember(castMember: CastMemberEntity) {
        castDao.updateCastMember(castMember)
    }

    suspend fun deleteCastMember(castMember: CastMemberEntity) {
        castDao.deleteCastMember(castMember)
    }

    suspend fun deleteAll() {
        castDao.deleteAll()
    }

    suspend fun updateRating(castId: Int, newRating: Float) {
        castDao.updateRating(castId, newRating)
    }
}
