package com.nammamela.data.repository

import androidx.lifecycle.LiveData
import com.nammamela.data.local.dao.SeatDao
import com.nammamela.data.local.entity.SeatEntity
import com.nammamela.util.Constants

class SeatRepository(private val seatDao: SeatDao) {

    val allSeats: LiveData<List<SeatEntity>> = seatDao.getAllSeats()
    val bookedCount: LiveData<Int> = seatDao.getBookedCount()
    val totalCount: LiveData<Int> = seatDao.getTotalCount()

    suspend fun getAllSeatsDirect(): List<SeatEntity> = seatDao.getAllSeatsDirect()

    suspend fun bookSeat(seatId: String, name: String = "Fan") {
        seatDao.bookSeat(seatId, name)
    }

    suspend fun unbookSeat(seatId: String) {
        seatDao.unbookSeat(seatId)
    }

    suspend fun resetAllSeats() {
        seatDao.resetAllSeats()
    }

    suspend fun getBookedCountDirect(): Int = seatDao.getBookedCountDirect()
    suspend fun getTotalCountDirect(): Int = seatDao.getTotalCountDirect()

    /** AI-powered single seat recommendation */
    suspend fun recommendSeat(): SeatEntity? {
        val allSeats = seatDao.getAllSeatsDirect()
        val available = allSeats.filter { !it.isBooked }
        if (available.isEmpty()) return null
        val centerCol = (Constants.SEATS_PER_ROW + 1) / 2.0
        return available.minByOrNull { seat ->
            val rowIndex = seat.row[0] - 'A'
            val colDistance = Math.abs(seat.number - centerCol)
            (rowIndex * 2.0) + colDistance
        }
    }

    /**
     * AI-powered GROUP seat recommendation.
     * Finds N adjacent seats in the best available row (front-center preferred).
     */
    suspend fun recommendGroupSeats(count: Int): List<SeatEntity> {
        if (count <= 0) return emptyList()
        val allSeats = seatDao.getAllSeatsDirect()
        val centerCol = (Constants.SEATS_PER_ROW + 1) / 2.0

        // Group by row
        val rowGroups = allSeats.groupBy { it.row }.toSortedMap()

        data class Candidate(val seats: List<SeatEntity>, val score: Double)
        val candidates = mutableListOf<Candidate>()

        for ((row, seats) in rowGroups) {
            val available = seats.filter { !it.isBooked }.sortedBy { it.number }
            // Find consecutive groups of `count` available seats
            val consecutiveGroups = mutableListOf<List<SeatEntity>>()
            var i = 0
            while (i <= available.size - count) {
                val group = mutableListOf(available[i])
                for (j in 1 until count) {
                    if (i + j < available.size && available[i + j].number == available[i].number + j) {
                        group.add(available[i + j])
                    } else break
                }
                if (group.size == count) {
                    consecutiveGroups.add(group)
                }
                i++
            }

            for (group in consecutiveGroups) {
                val rowIndex = row[0] - 'A'
                val avgCol = group.map { it.number }.average()
                val centerDist = Math.abs(avgCol - centerCol)
                val score = (rowIndex * 3.0) + centerDist
                candidates.add(Candidate(group, score))
            }
        }

        // If no consecutive group found, fall back to best individual seats
        if (candidates.isEmpty()) {
            val available = allSeats.filter { !it.isBooked }
            return available.sortedBy { seat ->
                val rowIndex = seat.row[0] - 'A'
                val colDist = Math.abs(seat.number - centerCol)
                (rowIndex * 2.0) + colDist
            }.take(count)
        }

        return candidates.minByOrNull { it.score }?.seats ?: emptyList()
    }

    suspend fun regenerateSeats(rows: Int = Constants.SEAT_ROWS, seatsPerRow: Int = Constants.SEATS_PER_ROW) {
        seatDao.deleteAll()
        val seats = mutableListOf<SeatEntity>()
        for (r in 0 until rows) {
            val rowLetter = ('A' + r).toString()
            for (s in 1..seatsPerRow) {
                seats.add(SeatEntity(seatId = "$rowLetter$s", row = rowLetter, number = s))
            }
        }
        seatDao.insertAll(seats)
    }
}
