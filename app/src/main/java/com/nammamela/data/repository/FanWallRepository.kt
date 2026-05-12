package com.nammamela.data.repository

import androidx.lifecycle.LiveData
import com.nammamela.data.local.dao.FanCommentDao
import com.nammamela.data.local.entity.FanCommentEntity

/**
 * Repository for Fan Wall data. Abstracts data access from the ViewModel.
 * Manages fan comments and applause reactions.
 */
class FanWallRepository(private val fanCommentDao: FanCommentDao) {

    val allComments: LiveData<List<FanCommentEntity>> = fanCommentDao.getAllComments()
    val commentCount: LiveData<Int> = fanCommentDao.getCommentCount()

    suspend fun postComment(authorName: String, comment: String, isApplause: Boolean = false) {
        fanCommentDao.insertComment(
            FanCommentEntity(
                authorName = authorName,
                comment = comment,
                timestamp = System.currentTimeMillis(),
                isApplause = isApplause
            )
        )
    }

    suspend fun deleteComment(comment: FanCommentEntity) {
        fanCommentDao.deleteComment(comment)
    }

    suspend fun deleteAll() {
        fanCommentDao.deleteAll()
    }

    suspend fun getAllCommentsDirect(): List<FanCommentEntity> = fanCommentDao.getAllCommentsDirect()
}
