package com.appb.todoclock.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_records")
data class FocusRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val startTime: Long,      // 开始时间戳
    val durationMinutes: Int, // 专注时长（分钟）
    val tag: String           // 标签（如：工作、学习）
)