package com.nammamela.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import com.nammamela.NammaMelaApp
import com.nammamela.data.local.entity.PlayEntity

/**
 * ViewModel for the Home screen.
 * Provides tonight's play info and seat availability count.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NammaMelaApp
    private val playRepository = app.playRepository
    private val seatRepository = app.seatRepository

    val currentPlay: LiveData<PlayEntity?> = playRepository.currentPlay
    val bookedCount: LiveData<Int> = seatRepository.bookedCount
    val totalCount: LiveData<Int> = seatRepository.totalCount

    /**
     * Combined seat availability text.
     * Format: "available/total"
     */
    val seatAvailabilityText: LiveData<String> = MediatorLiveData<String>().apply {
        var booked = 0
        var total = 0

        addSource(bookedCount) { count ->
            booked = count ?: 0
            value = "${total - booked}/$total"
        }
        addSource(totalCount) { count ->
            total = count ?: 0
            value = "${total - booked}/$total"
        }
    }
}
