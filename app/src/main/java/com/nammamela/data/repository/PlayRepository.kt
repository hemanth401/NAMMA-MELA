package com.nammamela.data.repository

import androidx.lifecycle.LiveData
import com.nammamela.data.local.dao.PlayDao
import com.nammamela.data.local.entity.PlayEntity

class PlayRepository(private val playDao: PlayDao) {

    val currentPlay: LiveData<PlayEntity?> = playDao.getPlay()

    suspend fun updatePlay(play: PlayEntity) {
        playDao.insertOrUpdatePlay(play)
    }

    suspend fun getPlayDirect(): PlayEntity? = playDao.getPlayDirect()

    fun generateSynopsis(playName: String): String {
        val templates = listOf(
            "In the enchanting world of \"$playName\", destiny weaves a tapestry of love and sacrifice. When honor clashes with desire, only the bravest hearts survive the storm of fate.",
            "\"$playName\" unfolds on a night where tradition meets rebellion. A young hero challenges ancient customs, igniting a tale of courage, betrayal, and ultimate redemption.",
            "Under moonlit skies, \"$playName\" brings alive the eternal battle between good and evil. With unforgettable music and breathtaking drama, witness a story that will linger in your heart forever.",
            "\"$playName\" is an epic saga of family bonds tested by time. As secrets unravel and loyalties shift, the stage transforms into a battleground of emotions and destiny.",
            "Step into the magical realm of \"$playName\", where a forbidden love story transcends boundaries of caste and creed. A theatrical masterpiece celebrating the triumph of the human spirit."
        )
        return templates.random()
    }
}
