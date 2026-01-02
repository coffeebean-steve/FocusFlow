package com.appb.todoclock.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.appb.todoclock.data.FocusRecord
import com.appb.todoclock.databinding.ItemFocusRecordBinding

class FocusHistoryAdapter : ListAdapter<FocusRecord, FocusHistoryAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(val binding: ItemFocusRecordBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFocusRecordBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvTag.text = item.tag
        holder.binding.tvDuration.text = "${item.durationMinutes} 分钟"
    }

    companion object DiffCallback : DiffUtil.ItemCallback<FocusRecord>() {
        override fun areItemsTheSame(oldItem: FocusRecord, newItem: FocusRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: FocusRecord, newItem: FocusRecord) = oldItem == newItem
    }
}