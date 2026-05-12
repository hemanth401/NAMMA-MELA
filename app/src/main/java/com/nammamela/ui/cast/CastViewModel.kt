package com.nammamela.ui.cast

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.nammamela.NammaMelaApp
import com.nammamela.data.local.entity.CastMemberEntity
import kotlinx.coroutines.launch

/**
 * ViewModel for the Cast Showcase screen.
 * Provides cast member list from Room DB.
 */
class CastViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NammaMelaApp
    private val castRepository = app.castRepository

    val allCastMembers: LiveData<List<CastMemberEntity>> = castRepository.allCastMembers

    fun updateRating(castId: Int, rating: Float) {
        viewModelScope.launch {
            castRepository.updateRating(castId, rating)
        }
    }
}
