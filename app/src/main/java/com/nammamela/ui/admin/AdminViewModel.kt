package com.nammamela.ui.admin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammamela.NammaMelaApp
import com.nammamela.data.local.entity.CastMemberEntity
import com.nammamela.data.local.entity.PlayEntity
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NammaMelaApp
    private val playRepository = app.playRepository
    private val castRepository = app.castRepository
    private val seatRepository = app.seatRepository
    private val fanWallRepository = app.fanWallRepository
    private val bookingRepository = app.bookingRepository

    val currentPlay: LiveData<PlayEntity?> = playRepository.currentPlay
    val allCastMembers: LiveData<List<CastMemberEntity>> = castRepository.allCastMembers

    private val _actionResult = MutableLiveData<String>()
    val actionResult: LiveData<String> = _actionResult

    private val _generatedSynopsis = MutableLiveData<String>()
    val generatedSynopsis: LiveData<String> = _generatedSynopsis

    fun updatePlay(name: String, posterUrl: String, duration: String, showTime: String, venue: String, synopsis: String) {
        viewModelScope.launch {
            val play = PlayEntity(
                id = 1, name = name.ifBlank { "Untitled Play" },
                posterUrl = posterUrl.ifBlank { "https://picsum.photos/seed/poster/800/1200" },
                duration = duration.ifBlank { "3 Hours" }, showTime = showTime.ifBlank { "7:30 PM" },
                venue = venue.ifBlank { "Village Mela Ground" }, synopsis = synopsis, date = "Tonight"
            )
            playRepository.updatePlay(play)
            _actionResult.postValue("play_saved")
        }
    }

    fun generateSynopsis(playName: String) {
        _generatedSynopsis.postValue(playRepository.generateSynopsis(playName.ifBlank { "Drama" }))
    }

    fun updateCast(castMembers: List<CastMemberEntity>) {
        viewModelScope.launch {
            castRepository.deleteAll()
            castRepository.insertAll(castMembers)
            _actionResult.postValue("cast_saved")
        }
    }

    fun resetSeats() {
        viewModelScope.launch { seatRepository.resetAllSeats(); _actionResult.postValue("seats_reset") }
    }

    fun clearFanWall() {
        viewModelScope.launch { fanWallRepository.deleteAll(); _actionResult.postValue("fan_wall_cleared") }
    }

    // CSV export helpers - get direct data
    suspend fun getBookingsForExport() = bookingRepository.getAllBookingsDirect()
    suspend fun getFanWallForExport() = fanWallRepository.getAllCommentsDirect()
    suspend fun getCastForExport() = castRepository.getAllCastDirect()
}
