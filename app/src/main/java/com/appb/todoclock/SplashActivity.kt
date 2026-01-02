package com.appb.todoclock

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.appb.todoclock.databinding.ActivitySplashBinding
import com.appb.todoclock.network.RetrofitClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen") // 标注这是自定义启动页
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 使用协程处理异步逻辑
        lifecycleScope.launch {
            // 1. 发起网络请求 (并行执行，不阻塞)
            // 如果网络慢，我们至少等待 2 秒；如果网络快，也等待 2 秒。
            var quoteText = "保持专注，成就更好的自己。" // 默认文案

            val job = launch {
                try {
                    val response = RetrofitClient.api.getDailyQuote()
                    quoteText = "“${response.hitokoto}”\n—— ${response.from ?: "佚名"}"
                } catch (e: Exception) {
                    e.printStackTrace()
                    // 网络失败保持默认文案
                }
            }

            // 2. 至少展示 2 秒的 Logo (模拟加载过程)
            delay(1500)

            // 如果网络请求还没回来，这里会等它一下；如果已经回来了，瞬间完成
            job.join()

            // 3. 更新 UI (淡入效果可选)
            binding.tvQuote.text = quoteText
            binding.tvQuote.alpha = 0f
            binding.tvQuote.animate().alpha(1f).setDuration(500).start()

            // 4. 再停留一小会儿让用户看完文字，然后跳转
            delay(1500)
            navigateToMain()
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish() // 销毁启动页，防止用户按返回键回到这里
    }
}