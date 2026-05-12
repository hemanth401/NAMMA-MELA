package com.nammamela.ui.booking

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.nammamela.NammaMelaApp
import com.nammamela.data.local.entity.BookingEntity

class BookingViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NammaMelaApp
    val allBookings: LiveData<List<BookingEntity>> = app.bookingRepository.allBookings
}
