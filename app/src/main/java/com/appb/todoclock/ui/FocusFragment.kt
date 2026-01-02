package com.appb.todoclock.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.appb.todoclock.FocusService // 确保引用到 Service
import com.appb.todoclock.databinding.FragmentFocusBinding

class FocusFragment : Fragment() {

    private var _binding: FragmentFocusBinding? = null
    private val binding get() = _binding!!

    // 接收参数
    private var totalDurationMillis: Long = 0L
    private var currentTag: String = "专注"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFocusBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 获取传递过来的参数
        arguments?.let {
            totalDurationMillis = it.getLong("duration", 25 * 60 * 1000L)
            currentTag = it.getString("tag", "专注")
        }

        setupUI()
        startFocusService()
        setupObservers()
        setupBackPressHandler() // 拦截物理返回键
    }

    private fun setupUI() {
        binding.tvFocusTag.text = "正在专注：$currentTag"
        binding.viewTimerRing.updateData(totalDurationMillis, totalDurationMillis)

        binding.btnStop.setOnClickListener {
            stopFocusAndExit()
        }
    }

    private fun startFocusService() {
        // 启动前台服务
        val intent = Intent(requireContext(), FocusService::class.java).apply {
            action = FocusService.ACTION_START
            putExtra("DURATION", totalDurationMillis)
            // 这里以后可以扩展传入白噪音类型
        }
        requireContext().startService(intent)
    }

    private fun setupObservers() {
        // 监听 Service 发出的倒计时数据
        FocusService.timeLeft.observe(viewLifecycleOwner) { millisUntilFinished ->
            if (millisUntilFinished == 0L) {
                onFocusFinished()
            } else {
                updateTimerUI(millisUntilFinished)
            }
        }

        // 监听 Service 的运行状态（防止 Service意外被杀后 UI 还在）
        FocusService.isRunning.observe(viewLifecycleOwner) { isRunning ->
            if (!isRunning) {
                // 如果 Service 停了，Fragment 也该退出了
                // findNavController().popBackStack()
                // 注：这里先注释掉，避免刚进来时因为初始状态问题直接退出，逻辑需在 Service 完善后细调
            }
        }
    }

    private fun updateTimerUI(millis: Long) {
        // 1. 更新圆环进度
        binding.viewTimerRing.updateData(totalDurationMillis, millis)

        // 2. 更新数字显示 (格式 24:59)
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        binding.tvCountdown.text = String.format("%02d:%02d", minutes, seconds)
    }

    private fun onFocusFinished() {
        Toast.makeText(context, "专注完成！", Toast.LENGTH_LONG).show()
        // 这里以后可以跳转到 "完成页面" 或 "统计页面"
        stopFocusAndExit()
    }

    private fun stopFocusAndExit() {
        // 停止服务
        val intent = Intent(requireContext(), FocusService::class.java).apply {
            action = FocusService.ACTION_STOP
        }
        requireContext().startService(intent) // 发送停止指令

        // 返回首页
        findNavController().popBackStack()
    }

    // 处理物理返回键
    private fun setupBackPressHandler() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // 弹窗确认，或者直接提示点击“放弃”按钮
                Toast.makeText(context, "请点击下方放弃按钮结束专注", Toast.LENGTH_SHORT).show()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}