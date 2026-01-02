package com.appb.todoclock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.appb.todoclock.data.FocusDatabase
import com.appb.todoclock.data.FocusRecord

/**
 * 核心服务：负责倒计时、播放白噪音、前台保活
 * 继承 LifecycleService 是为了能方便地使用 lifecycleScope 协程
 */
class FocusService : LifecycleService() {

    private var mediaPlayer: MediaPlayer? = null
    private var timerJob: Job? = null

    // 通知相关配置
    private val CHANNEL_ID = "FocusChannel"
    private val NOTIFICATION_ID = 1001

    companion object {
        // 全局状态，供 UI (FocusFragment) 观察
        // 剩余毫秒数
        val timeLeft = MutableLiveData<Long>()
        // 是否正在运行
        val isRunning = MutableLiveData<Boolean>()

        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // 必须调用 super，因为是 LifecycleService
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START -> {
                val duration = intent.getLongExtra("DURATION", 25 * 60 * 1000L)
                startFocus(duration)
            }
            ACTION_STOP -> {
                stopFocus()
            }
        }
        // START_NOT_STICKY: 如果服务被系统杀掉，不会自动重启（除非有新的 Intent）
        // 对于倒计时任务，被杀掉后重启也没有意义，重新开始即可
        return super.onStartCommand(intent, flags, startId)
    }

    private fun startFocus(duration: Long) {
        // 1. 立即发布为前台服务 (保活的关键)
        createNotificationChannel()
        val notification = createNotification("专注进行中", "保持专注，加油！")
        startForeground(NOTIFICATION_ID, notification)

        // 2. 更新状态
        isRunning.postValue(true)

        // 3. 播放白噪音 (处理资源不存在的情况)
        try {
            if (mediaPlayer == null) {
                // 注意：确保 res/raw/ 下有 rain.mp3，否则这里会报错
                // 如果暂时没有文件，可以注释掉下面这行
                mediaPlayer = MediaPlayer.create(this, R.raw.rain)
            }
            mediaPlayer?.apply {
                isLooping = true // 循环播放
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 4. 启动倒计时协程
        // 先取消之前的任务，防止重复
        timerJob?.cancel()
        timerJob = lifecycleScope.launch(Dispatchers.IO) {
            var remaining = duration

            // 只要剩余时间 > 0 且 协程处于活跃状态
            while (remaining > 0 && isActive) {
                // 更新 LiveData (postValue 是线程安全的)
                timeLeft.postValue(remaining)

                // 延时 1 秒
                delay(1000)
                remaining -= 1000

                // 可选：在这里更新通知栏的文字，显示剩余时间
                // updateNotification("剩余时间: ${remaining/1000/60}分钟")
            }
            // --- ⬇️ 新增代码开始 ⬇️ ---
            // 倒计时自然结束（非用户手动放弃），写入数据库
            if (remaining <= 0) {
                val minutes = (duration / 1000 / 60).toInt()
                val record = FocusRecord(
                    startTime = System.currentTimeMillis(),
                    durationMinutes = minutes,
                    tag = "默认" // 这里为了简化，暂时写死，你可以尝试从 Intent 获取 tag 传入
                )

                // 获取数据库并插入
                val db = FocusDatabase.getDatabase(applicationContext)
                db.focusDao().insert(record)
            }
            // --- ⬆️ 新增代码结束 ⬆️ ---

            // 倒计时结束
            withContext(Dispatchers.Main) {
                // 这里可以播放一个提示音，或者震动
                stopFocus()
                timeLeft.value = 0 // 确保 UI 显示 00:00
            }
        }
    }

    private fun stopFocus() {
        // 1. 更新状态
        isRunning.postValue(false)

        // 2. 停止倒计时
        timerJob?.cancel()

        // 3. 停止播放
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 4. 移除前台服务通知
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf() // 停止服务自身
    }

    // 创建通知对象
    private fun createNotification(title: String, content: String): Notification {
        // 点击通知栏跳转回 MainActivity
        val pendingIntent = Intent(this, MainActivity::class.java).let { notificationIntent ->
            PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            // 请确保 res/drawable 下有 ic_launcher_foreground 或你自己找个小图标
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentIntent(pendingIntent)
            .setOngoing(true) // 设置为正在进行中，用户无法手动划掉
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    // 注册通知渠道 (Android 8.0+)
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "专注服务通知",
                NotificationManager.IMPORTANCE_DEFAULT // 重要性
            ).apply {
                description = "显示专注状态"
                setSound(null, null) // 静音通知，以免打断专注
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // 双重保险：服务销毁时清理资源
        timerJob?.cancel()
        mediaPlayer?.release()
    }
}