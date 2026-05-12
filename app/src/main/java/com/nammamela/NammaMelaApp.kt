package com.nammamela

import android.app.Application
import android.util.Log
import com.nammamela.data.local.NammaMelaDatabase
import com.nammamela.data.repository.*

class NammaMelaApp : Application() {

    val database: NammaMelaDatabase by lazy { NammaMelaDatabase.getDatabase(this) }

    val playRepository: PlayRepository by lazy { PlayRepository(database.playDao()) }
    val castRepository: CastRepository by lazy { CastRepository(database.castDao()) }
    val seatRepository: SeatRepository by lazy { SeatRepository(database.seatDao()) }
    val fanWallRepository: FanWallRepository by lazy { FanWallRepository(database.fanCommentDao()) }
    val bookingRepository: BookingRepository by lazy { BookingRepository(database.bookingDao()) }

    override fun onCreate() {
        super.onCreate()

        // Global uncaught exception handler — logs crash details
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("NammaMelaApp", "UNCAUGHT EXCEPTION in thread ${thread.name}", throwable)
            // Let the system handle the crash after logging
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
