package com.appb.todoclock

class FocusService : LifecycleService() { // 继承 LifecycleService 以便使用协程

    private var mediaPlayer: MediaPlayer? = null
    private var timerJob: Job? = null

    // LiveData/Flow 用于通知 UI 更新
    companion object {
        val timeLeft = MutableLiveData<Long>()
        val isRunning = MutableLiveData<Boolean>()
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START -> {
                val duration = intent.getLongExtra("DURATION", 25 * 60 * 1000L)
                val soundResId = intent.getIntExtra("SOUND_ID", R.raw.rain) // 假设你有 raw 资源
                startFocusMode(duration, soundResId)
            }
            ACTION_STOP -> stopFocusMode()
        }
        return START_NOT_STICKY
    }

    private fun startFocusMode(duration: Long, soundResId: Int) {
        // 1. 启动前台服务 (必须有 Notification)
        val notification = createNotification("专注中...", "保持专注，不要放弃！")
        startForeground(1, notification)

        // 2. 初始化播放器
        mediaPlayer = MediaPlayer.create(this, soundResId).apply {
            isLooping = true // 白噪音循环
            start()
        }

        // 3. 启动倒计时协程
        isRunning.postValue(true)
        timerJob = lifecycleScope.launch(Dispatchers.IO) {
            var remaining = duration
            while (remaining > 0 && isActive) {
                timeLeft.postValue(remaining)
                delay(1000)
                remaining -= 1000
                updateNotification(remaining) // 可选：更新通知栏时间
            }
            // 倒计时结束
            withContext(Dispatchers.Main) {
                stopFocusMode()
                // TODO: 写入数据库记录此次专注
            }
        }
    }

    private fun stopFocusMode() {
        isRunning.postValue(false)
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) { e.printStackTrace() }

        timerJob?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(title: String, content: String): Notification {
        // Android 8.0+ 需要 Channel (省略 Channel 创建代码，需在 onCreate 中写)
        return NotificationCompat.Builder(this, "FOCUS_CHANNEL_ID")
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_timer)
            .setOngoing(true) // 防止被轻易划掉
            .build()
    }
}