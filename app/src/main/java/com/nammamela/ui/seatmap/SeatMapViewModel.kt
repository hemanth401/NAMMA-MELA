package com.nammamela.ui.seatmap

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammamela.NammaMelaApp
import com.nammamela.data.local.entity.BookingEntity
import com.nammamela.data.local.entity.SeatEntity
import kotlinx.coroutines.launch

class SeatMapViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NammaMelaApp
    private val seatRepository = app.seatRepository
    private val bookingRepository = app.bookingRepository
    private val playRepository = app.playRepository

    val allSeats: LiveData<List<SeatEntity>> = seatRepository.allSeats
    val bookedCount: LiveData<Int> = seatRepository.bookedCount
    val totalCount: LiveData<Int> = seatRepository.totalCount

    private val _recommendedSeats = MutableLiveData<List<SeatEntity>>()
    val recommendedSeats: LiveData<List<SeatEntity>> = _recommendedSeats

    private val _bookingResult = MutableLiveData<BookingEntity?>()
    val bookingResult: LiveData<BookingEntity?> = _bookingResult

    /** Book multiple seats at once */
    fun bookMultipleSeats(seatIds: List<String>, name: String) {
        viewModelScope.launch {
            seatIds.forEach { seatId ->
                seatRepository.bookSeat(seatId, name)
            }
            // Create booking record
            val play = playRepository.getPlayDirect()
            val booking = bookingRepository.createBooking(
                bookerName = name,
                seatIds = seatIds,
                playName = play?.name ?: "Show",
                showTime = play?.showTime ?: "7:30 PM",
                venue = play?.venue ?: "Mela Ground"
            )
            _bookingResult.postValue(booking)
        }
    }

    /** AI recommends N adjacent seats (group booking) */
    fun recommendGroupSeats(count: Int) {
        viewModelScope.launch {
            val recommended = seatRepository.recommendGroupSeats(count)
            _recommendedSeats.postValue(recommended)
        }
    }

    /** Clear booking result to prevent re-navigation */
    fun clearBookingResult() {
        _bookingResult.value = null
    }
}
