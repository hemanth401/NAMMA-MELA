package com.nammamela.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.nammamela.data.local.entity.SeatEntity

/**
 * Data Access Object for Seat entity.
 * Manages seat grid, booking, and reset operations.
 */
@Dao
interface SeatDao {

    @Query("SELECT * FROM seats ORDER BY row ASC, number ASC")
    fun getAllSeats(): LiveData<List<SeatEntity>>

    @Query("SELECT * FROM seats ORDER BY row ASC, number ASC")
    suspend fun getAllSeatsDirect(): List<SeatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeat(seat: SeatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(seats: List<SeatEntity>)

    @Update
    suspend fun updateSeat(seat: SeatEntity)

    @Query("UPDATE seats SET isBooked = 1, bookerName = :name WHERE seatId = :seatId")
    suspend fun bookSeat(seatId: String, name: String)

    @Query("UPDATE seats SET isBooked = 0, bookerName = '' WHERE seatId = :seatId")
    suspend fun unbookSeat(seatId: String)

    @Query("UPDATE seats SET isBooked = 0, bookerName = ''")
    suspend fun resetAllSeats()

    @Query("SELECT COUNT(*) FROM seats WHERE isBooked = 1")
    fun getBookedCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM seats")
    fun getTotalCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM seats WHERE isBooked = 1")
    suspend fun getBookedCountDirect(): Int

    @Query("SELECT COUNT(*) FROM seats")
    suspend fun getTotalCountDirect(): Int

    @Query("DELETE FROM seats")
    suspend fun deleteAll()
}
