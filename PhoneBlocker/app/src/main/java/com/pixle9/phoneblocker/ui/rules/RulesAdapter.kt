package com.pixle9.phoneblocker.ui.rules

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.pixle9.phoneblocker.R
import com.pixle9.phoneblocker.data.BlockAction
import com.pixle9.phoneblocker.data.BlockRule
import com.pixle9.phoneblocker.data.RuleType
import com.pixle9.phoneblocker.databinding.ItemRuleBinding

class RulesAdapter(
    private val onToggle: (BlockRule) -> Unit,
    private val onDelete: (BlockRule) -> Unit
) : ListAdapter<BlockRule, RulesAdapter.ViewHolder>(DIFF) {

    inner class ViewHolder(private val b: ItemRuleBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(rule: BlockRule) {
            val ctx = b.root.context
            b.textRuleName.text = rule.name
            b.textRuleDesc.text = buildDescription(rule)

            // Chip 配色按拦截方式区分
            val (chipBg, chipText) = when (rule.blockAction) {
                BlockAction.REJECT -> R.color.chip_reject_bg to R.color.chip_reject_text
                BlockAction.SILENCE -> R.color.chip_silence_bg to R.color.chip_silence_text
                BlockAction.SKIP_NOTIFICATION -> R.color.chip_skip_bg to R.color.chip_skip_text
            }
            b.chipAction.text = actionLabel(rule.blockAction)
            b.chipAction.chipBackgroundColor = ColorStateList.valueOf(ContextCompat.getColor(ctx, chipBg))
            b.chipAction.setTextColor(ContextCompat.getColor(ctx, chipText))
            b.accentStrip.setBackgroundColor(ContextCompat.getColor(ctx, chipText))

            // 停用时整卡降透明度，状态一目了然
            b.root.alpha = if (rule.enabled) 1f else 0.5f

            b.switchEnabled.setOnCheckedChangeListener(null)
            b.switchEnabled.isChecked = rule.enabled
            b.switchEnabled.setOnCheckedChangeListener { _, _ -> onToggle(rule) }
            b.btnDelete.setOnClickListener { onDelete(rule) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val b = ItemRuleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(b)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    private fun buildDescription(rule: BlockRule): String = when (rule.ruleType) {
        RuleType.UNKNOWN_CALLER -> "拦截所有非通讯录号码"
        RuleType.PREFIX -> "号段前缀：${rule.numberPrefix}"
        RuleType.TIME_RANGE -> "时段：${rule.timeStart} ~ ${rule.timeEnd}（非通讯录）"
        RuleType.PREFIX_AND_TIME -> "号段 ${rule.numberPrefix} 且时段 ${rule.timeStart}~${rule.timeEnd}"
    }

    private fun actionLabel(action: BlockAction): String = when (action) {
        BlockAction.REJECT -> "直接挂断"
        BlockAction.SILENCE -> "静音振铃"
        BlockAction.SKIP_NOTIFICATION -> "静默拒接"
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<BlockRule>() {
            override fun areItemsTheSame(a: BlockRule, b: BlockRule) = a.id == b.id
            override fun areContentsTheSame(a: BlockRule, b: BlockRule) = a == b
        }
    }
}
