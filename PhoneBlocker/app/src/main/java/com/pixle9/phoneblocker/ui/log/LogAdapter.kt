package com.pixle9.phoneblocker.ui.log

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pixle9.phoneblocker.R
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
            val ctx = b.root.context
            b.textNumber.text = log.phoneNumber
            b.textName.text = log.callerName ?: "陌生号码"
            b.textTime.text = fmt.format(Date(log.blockedAt))
            b.textRule.text = "规则：${log.matchedRuleName}"

            val (chipBg, chipText, label) = when (log.blockAction) {
                BlockAction.REJECT -> Triple(R.color.chip_reject_bg, R.color.chip_reject_text, "已挂断")
                BlockAction.SILENCE -> Triple(R.color.chip_silence_bg, R.color.chip_silence_text, "静音")
                BlockAction.SKIP_NOTIFICATION -> Triple(R.color.chip_skip_bg, R.color.chip_skip_text, "静默")
            }
            b.chipAction.text = label
            b.chipAction.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(ctx, chipBg))
            b.chipAction.setTextColor(ContextCompat.getColor(ctx, chipText))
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
