package com.example.simonadice.data

import com.example.simonadice.model.Record
import java.util.Date

class RoomRecordRepository(private val recordDao: RecordDao) : RecordRepository {

    private val CURRENT_PLAYER_NAME = "Brais"

    override suspend fun getRecord(): Record {
        val entity = recordDao.getRecord()
        return if (entity != null) {
            Record(entity.highScore, Date(entity.timestamp), entity.playerName)
        } else {
            Record(0, Date(), "Sen récord")
        }
    }

    override suspend fun saveRecord(record: Record) {
        val entity = RecordEntity(
            id = 0,
            highScore = record.highScore,
            timestamp = record.timestamp.time,
            playerName = CURRENT_PLAYER_NAME
        )
        recordDao.insertRecord(entity)
    }
}