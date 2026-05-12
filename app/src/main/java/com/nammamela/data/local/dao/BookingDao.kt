package com.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nammamela.data.local.entity.BookingEntity

@Dao
interface BookingDao {

    @Query("SELECT * FROM bookings ORDER BY timestamp DESC")
    fun getAllBookings(): LiveData<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getBookingById(id: Int): BookingEntity?

    @Query("SELECT * FROM bookings WHERE bookingId = :bookingId")
    suspend fun getBookingByBookingId(bookingId: String): BookingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Query("DELETE FROM bookings")
    suspend fun deleteAll()

    @Query("SELECT * FROM bookings ORDER BY timestamp DESC")
    suspend fun getAllBookingsDirect(): List<BookingEntity>
}
