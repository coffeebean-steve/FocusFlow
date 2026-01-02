package com.appb.todoclock.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.appb.todoclock.R
import com.appb.todoclock.databinding.FragmentHomeBinding
import com.google.android.material.chip.Chip

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    // 这个属性只在 onCreateView 和 onDestroyView 之间有效
    private val binding get() = _binding!!

    // 默认专注时长 (分钟)
    private var selectedDurationMinutes: Int = 25

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSlider()
        setupStartButton()
    }

    private fun setupSlider() {
        // 监听滑块变化
        binding.sliderDuration.addOnChangeListener { _, value, _ ->
            selectedDurationMinutes = value.toInt()
            updateTimeDisplay(selectedDurationMinutes)
        }
    }

    private fun updateTimeDisplay(minutes: Int) {
        // 格式化显示，例如 5 -> "05:00", 25 -> "25:00"
        binding.tvTimeDisplay.text = String.format("%02d:00", minutes)
    }

    private fun setupStartButton() {
        binding.btnStartFocus.setOnClickListener {
            // 1. 获取选中的标签
            val checkedChipId = binding.chipGroupTags.checkedChipId
            val selectedTag = if (checkedChipId != View.NO_ID) {
                binding.root.findViewById<Chip>(checkedChipId).text.toString()
            } else {
                "默认"
            }

            // 2. 准备数据 (时长转换成毫秒)
            val durationMillis = selectedDurationMinutes * 60 * 1000L

            // 3. 打包数据
            val bundle = Bundle().apply {
                putLong("duration", durationMillis)
                putString("tag", selectedTag)
            }

            // 4. 执行跳转 (对应 nav_graph.xml 中的 id)
            // 确保你已经在 nav_graph 中定义了 fragment_focus 并设置 id 为 nav_focus
            try {
                findNavController().navigate(R.id.nav_focus, bundle)
            } catch (e: Exception) {
                Toast.makeText(context, "请先创建 FocusFragment", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}