package com.pixle9.phoneblocker.ui.log

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pixle9.phoneblocker.data.BlockAction
import com.pixle9.phoneblocker.data.BlockLog
import com.pixle9.phoneblocker.databinding.ItemLogBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LogAdapter : ListAdapter<BlockLog, LogAdapter.ViewHolder>(DIFF) {

    private val fmt = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)

    inner class ViewHolder(private val b: ItemLogBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(log: BlockLog) {
            b.textNumber.text = log.phoneNumber
            b.textName.text = log.callerName ?: "陌生号码"
            b.textTime.text = fmt.format(Date(log.blockedAt))
            b.textRule.text = "规则：${log.matchedRuleName}"
            b.chipAction.text = when (log.blockAction) {
                BlockAction.REJECT -> "已挂断"
                BlockAction.SILENCE -> "静音"
                BlockAction.SKIP_NOTIFICATION -> "静默"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val b = ItemLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(b)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<BlockLog>() {
            override fun areItemsTheSame(a: BlockLog, b: BlockLog) = a.id == b.id
            override fun areContentsTheSame(a: BlockLog, b: BlockLog) = a == b
        }
    }
}
