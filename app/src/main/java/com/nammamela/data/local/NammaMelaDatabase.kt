package com.nammamela.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nammamela.data.local.dao.*
import com.nammamela.data.local.entity.*
import com.nammamela.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PlayEntity::class,
        CastMemberEntity::class,
        SeatEntity::class,
        FanCommentEntity::class,
        BookingEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class NammaMelaDatabase : RoomDatabase() {

    abstract fun playDao(): PlayDao
    abstract fun castDao(): CastDao
    abstract fun seatDao(): SeatDao
    abstract fun fanCommentDao(): FanCommentDao
    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile
        private var INSTANCE: NammaMelaDatabase? = null

        fun getDatabase(context: Context): NammaMelaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NammaMelaDatabase::class.java,
                    "namma_mela_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database)
                }
            }
        }

        private suspend fun populateDatabase(database: NammaMelaDatabase) {
            val defaultPlay = PlayEntity(
                id = 1,
                name = "Sangeetha Sowbhagya",
                posterUrl = "local:poster_sangeetha_sowbhagya",
                duration = "3 Hours",
                synopsis = "A mesmerizing tale of love and destiny, where a royal musician must choose between his art and his kingdom. Witness breathtaking performances as ancient melodies weave through palace intrigue and forbidden romance.",
                date = "Tonight",
                venue = "Village Mela Ground",
                showTime = "7:30 PM"
            )
            database.playDao().insertOrUpdatePlay(defaultPlay)

            // Use randomuser.me for real people faces
            val defaultCast = listOf(
                CastMemberEntity(
                    name = "Rajesh Kumar",
                    role = "Lead Actor",
                    photoUrl = "android.resource://com.nammamela/drawable/cast_rajesh_kumar",
                    bio = "Rajesh Kumar is a celebrated theater artist with over 15 years of experience in traditional drama. Known for his powerful dialogue delivery and emotional depth, he has performed in over 500 shows across Karnataka and Tamil Nadu.",
                    experience = "15+ years in theater",
                    awards = "Best Actor - Karnataka Nataka Academy 2022"
                ),
                CastMemberEntity(
                    name = "Priya Sharma",
                    role = "Heroine",
                    photoUrl = "https://randomuser.me/api/portraits/women/44.jpg",
                    bio = "Priya Sharma brings grace and intensity to every role she plays. A trained classical dancer and actress, she has captivated audiences with her nuanced performances in romantic and dramatic roles.",
                    experience = "10+ years in theater",
                    awards = "Rising Star Award 2023"
                ),
                CastMemberEntity(
                    name = "Venkatesh Prasad",
                    role = "Comedian",
                    photoUrl = "android.resource://com.nammamela/drawable/cast_venkatesh_prasad",
                    bio = "The undisputed king of comedy in rural theater! Venkatesh Prasad's timing and improvisational skills have earned him a dedicated fanbase. His comedy tracks are the highlight of every show.",
                    experience = "20+ years in comedy",
                    awards = "Hasya Ratna Award 2021"
                ),
                CastMemberEntity(
                    name = "Lakshmi Devi",
                    role = "Singer",
                    photoUrl = "android.resource://com.nammamela/drawable/cast_lakshmi_devi",
                    bio = "With a voice that can move mountains, Lakshmi Devi is the musical soul of every production. Her renditions of classical and folk songs have become signature moments in Company Nataka history.",
                    experience = "12+ years as playback singer",
                    awards = "Best Playback Singer - Mela Awards 2023"
                ),
                CastMemberEntity(
                    name = "Suresh Gowda",
                    role = "Villain",
                    photoUrl = "android.resource://com.nammamela/drawable/cast_suresh_gowda",
                    bio = "Every hero needs a formidable villain, and Suresh Gowda delivers with chilling intensity. His menacing screen presence and powerful voice make him the most feared antagonist in theater.",
                    experience = "18+ years in theater",
                    awards = "Best Supporting Actor 2020"
                ),
                CastMemberEntity(
                    name = "Meena Kumari",
                    role = "Supporting Actress",
                    photoUrl = "android.resource://com.nammamela/drawable/cast_meena_kumari",
                    bio = "A versatile performer who excels in both dramatic and comic roles. Meena Kumari's natural acting style and relatable characters have made her a favorite among audiences of all ages.",
                    experience = "8+ years in theater",
                    awards = "Best Newcomer 2019"
                )
            )
            database.castDao().insertAll(defaultCast)

            // Generate seat map
            val seats = mutableListOf<SeatEntity>()
            for (r in 0 until Constants.SEAT_ROWS) {
                val rowLetter = ('A' + r).toString()
                for (s in 1..Constants.SEATS_PER_ROW) {
                    seats.add(SeatEntity(seatId = "$rowLetter$s", row = rowLetter, number = s))
                }
            }
            database.seatDao().insertAll(seats)

            val sampleComments = listOf(
                FanCommentEntity(authorName = "Ravi", comment = "What an amazing performance by Rajesh Kumar! Standing ovation! 👏🎭", timestamp = System.currentTimeMillis() - 3600000),
                FanCommentEntity(authorName = "Anitha", comment = "The songs were beautiful! Lakshmi Devi's voice is truly magical ✨🎵", timestamp = System.currentTimeMillis() - 1800000),
                FanCommentEntity(authorName = "Kumaran", comment = "Best drama I've seen this year. The comedy scenes were absolutely hilarious! 😂", timestamp = System.currentTimeMillis() - 900000)
            )
            for (comment in sampleComments) {
                database.fanCommentDao().insertComment(comment)
            }
        }
    }
}
