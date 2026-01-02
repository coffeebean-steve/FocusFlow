package com.appb.todoclock.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {
    // 插入一条记录
    @Insert
    suspend fun insert(record: FocusRecord)

    // 查询所有记录，按时间倒序排列
    @Query("SELECT * FROM focus_records ORDER BY startTime DESC")
    fun getAllRecords(): Flow<List<FocusRecord>>

    // 统计总专注时长（可选，用于统计页头部显示）
    @Query("SELECT SUM(durationMinutes) FROM focus_records")
    fun getTotalMinutes(): Flow<Int?>
}