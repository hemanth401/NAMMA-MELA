package com.nammamela.data.repository

import androidx.lifecycle.LiveData
import com.nammamela.data.local.dao.BookingDao
import com.nammamela.data.local.entity.BookingEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingRepository(private val bookingDao: BookingDao) {

    val allBookings: LiveData<List<BookingEntity>> = bookingDao.getAllBookings()

    suspend fun createBooking(
        bookerName: String,
        seatIds: List<String>,
        playName: String,
        showTime: String,
        venue: String
    ): BookingEntity {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val now = System.currentTimeMillis()
        val dateStr = dateFormat.format(Date(now))
        val count = (bookingDao.getAllBookingsDirect().size + 1).toString().padStart(3, '0')
        val bookingId = "NM-$dateStr-$count"

        val qrData = """{"id":"$bookingId","name":"$bookerName","seats":"${seatIds.joinToString(",")}","play":"$playName","time":"$showTime","venue":"$venue"}"""

        val booking = BookingEntity(
            bookingId = bookingId,
            bookerName = bookerName,
            seatIds = seatIds.joinToString(","),
            seatCount = seatIds.size,
            playName = playName,
            showTime = showTime,
            venue = venue,
            date = timeFormat.format(Date(now)),
            timestamp = now,
            qrData = qrData
        )
        val id = bookingDao.insertBooking(booking)
        return booking.copy(id = id.toInt())
    }

    suspend fun getBookingById(id: Int): BookingEntity? = bookingDao.getBookingById(id)
    suspend fun getBookingByBookingId(bookingId: String): BookingEntity? = bookingDao.getBookingByBookingId(bookingId)
    suspend fun getAllBookingsDirect(): List<BookingEntity> = bookingDao.getAllBookingsDirect()
    suspend fun deleteAll() = bookingDao.deleteAll()
}
