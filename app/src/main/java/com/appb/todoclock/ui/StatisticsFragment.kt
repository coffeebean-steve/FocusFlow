package com.appb.todoclock.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.appb.todoclock.data.FocusDatabase
import com.appb.todoclock.databinding.FragmentStatisticsBinding
import kotlinx.coroutines.launch

class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: FocusHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 初始化 RecyclerView
        adapter = FocusHistoryAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        // 观察数据库数据 (Flow)
        val dao = FocusDatabase.getDatabase(requireContext()).focusDao()

        lifecycleScope.launch {
            dao.getAllRecords().collect { records ->
                adapter.submitList(records)
                // 简单的空状态处理
                if (records.isEmpty()) {
                    binding.tvTotalTime.text = "暂无专注记录，快去开始吧！"
                } else {
                    val totalMinutes = records.sumOf { it.durationMinutes }
                    binding.tvTotalTime.text = "累计专注：$totalMinutes 分钟"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}