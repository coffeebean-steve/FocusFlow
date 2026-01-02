package com.appb.todoclock

@Entity(tableName = "focus_records")
data class FocusRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val startTime: Long,
    val durationMinutes: Int,
    val tag: String // e.g., "Study", "Work"
)

@Dao
interface FocusDao {
    @Insert
    suspend fun insert(record: FocusRecord)

    @Query("SELECT * FROM focus_records ORDER BY startTime DESC")
    fun getAllRecords(): Flow<List<FocusRecord>>
}