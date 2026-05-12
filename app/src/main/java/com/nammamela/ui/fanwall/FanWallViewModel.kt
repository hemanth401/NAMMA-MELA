package com.nammamela.ui.fanwall

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammamela.NammaMelaApp
import com.nammamela.data.local.entity.FanCommentEntity
import kotlinx.coroutines.launch

/**
 * ViewModel for the Fan Wall screen.
 * Manages comments list and new comment posting.
 */
class FanWallViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NammaMelaApp
    private val fanWallRepository = app.fanWallRepository

    val allComments: LiveData<List<FanCommentEntity>> = fanWallRepository.allComments
    val commentCount: LiveData<Int> = fanWallRepository.commentCount

    private val _postResult = MutableLiveData<String>()
    val postResult: LiveData<String> = _postResult

    /**
     * Post a new comment to the Fan Wall.
     */
    fun postComment(authorName: String, comment: String) {
        if (comment.isBlank()) {
            _postResult.postValue("empty_comment")
            return
        }
        if (authorName.isBlank()) {
            _postResult.postValue("empty_name")
            return
        }

        viewModelScope.launch {
            fanWallRepository.postComment(
                authorName = authorName.trim(),
                comment = comment.trim()
            )
            _postResult.postValue("success")
        }
    }
}
