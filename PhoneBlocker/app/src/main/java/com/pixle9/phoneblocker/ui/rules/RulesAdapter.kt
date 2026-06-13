package com.pixle9.phoneblocker.ui.rules

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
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
            b.textRuleName.text = rule.name
            b.textRuleDesc.text = buildDescription(rule)
            b.chipAction.text = actionLabel(rule.blockAction)
            b.switchEnabled.isChecked = rule.enabled
            b.switchEnabled.setOnCheckedChangeListener(null)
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
