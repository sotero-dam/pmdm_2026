package com.example.simonadice.data

import androidx.room.*

@Entity(tableName = "record_table")
data class RecordEntity(
    @PrimaryKey val id: Int = 0,
    val highScore: Int,
    val timestamp: Long,
    val playerName: String
)

@Dao
interface RecordDao {
    @Query("SELECT * FROM record_table WHERE id = 0")
    suspend fun getRecord(): RecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: RecordEntity)
}

@Database(entities = [RecordEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recordDao(): RecordDao
}