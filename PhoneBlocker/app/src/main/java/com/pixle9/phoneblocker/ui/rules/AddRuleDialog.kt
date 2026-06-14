package com.pixle9.phoneblocker.ui.rules

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.R as MatR
import com.pixle9.phoneblocker.R
import com.pixle9.phoneblocker.data.BlockAction
import com.pixle9.phoneblocker.data.BlockRule
import com.pixle9.phoneblocker.data.RuleType
import com.pixle9.phoneblocker.databinding.DialogAddRuleBinding

class AddRuleDialog : BottomSheetDialogFragment() {

    // 强制 BottomSheet 容器本身也使用浅色主题
    override fun getTheme(): Int = MatR.style.Theme_Material3_Light_BottomSheetDialog

    private var _binding: DialogAddRuleBinding? = null
    private val binding get() = _binding!!

    private var timeStart = "22:00"
    private var timeEnd = "08:00"

    var onSave: ((BlockRule) -> Unit)? = null

    private val ruleTypeLabels = listOf("仅陌生号码", "特定号段", "特定时段", "号段 + 时段")
    private val actionLabels = listOf("直接挂断", "静音振铃", "静默拒接")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddRuleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupDropdowns()
        setupTimePickers()

        binding.btnSave.setOnClickListener { saveRule() }
    }

    private fun setupDropdowns() {
        // 规则类型
        val typeAdapter = ArrayAdapter(
            requireContext(), R.layout.item_dropdown, ruleTypeLabels
        )
        binding.dropdownRuleType.setAdapter(typeAdapter)
        binding.dropdownRuleType.setText(ruleTypeLabels[0], false)
        binding.dropdownRuleType.setOnItemClickListener { _, _, pos, _ -> updateVisibility(pos) }

        // 拦截方式
        val actionAdapter = ArrayAdapter(
            requireContext(), R.layout.item_dropdown, actionLabels
        )
        binding.dropdownAction.setAdapter(actionAdapter)
        binding.dropdownAction.setText(actionLabels[0], false)
    }

    private fun setupTimePickers() {
        updateTimeButtons()
        binding.btnTimeStart.setOnClickListener {
            val (h, m) = timeStart.split(":").map { it.toInt() }
            TimePickerDialog(requireContext(), { _, hour, min ->
                timeStart = "%02d:%02d".format(hour, min)
                updateTimeButtons()
            }, h, m, true).show()
        }
        binding.btnTimeEnd.setOnClickListener {
            val (h, m) = timeEnd.split(":").map { it.toInt() }
            TimePickerDialog(requireContext(), { _, hour, min ->
                timeEnd = "%02d:%02d".format(hour, min)
                updateTimeButtons()
            }, h, m, true).show()
        }
    }

    private fun updateTimeButtons() {
        binding.btnTimeStart.text = timeStart
        binding.btnTimeEnd.text = timeEnd
    }

    private fun updateVisibility(pos: Int) {
        val showPrefix = pos == 1 || pos == 3
        val showTime = pos == 2 || pos == 3
        binding.layoutPrefix.visibility = if (showPrefix) View.VISIBLE else View.GONE
        binding.layoutTime.visibility = if (showTime) View.VISIBLE else View.GONE
    }

    private fun saveRule() {
        val name = binding.editRuleName.text?.toString()?.trim()
        if (name.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "请填写规则名称", Toast.LENGTH_SHORT).show()
            return
        }

        val typePos = ruleTypeLabels.indexOf(binding.dropdownRuleType.text.toString())
        val ruleType = when (typePos) {
            1 -> RuleType.PREFIX
            2 -> RuleType.TIME_RANGE
            3 -> RuleType.PREFIX_AND_TIME
            else -> RuleType.UNKNOWN_CALLER
        }

        val prefix = binding.editPrefix.text?.toString()?.trim()
        if ((ruleType == RuleType.PREFIX || ruleType == RuleType.PREFIX_AND_TIME) && prefix.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "请填写号段前缀", Toast.LENGTH_SHORT).show()
            return
        }

        val actionPos = actionLabels.indexOf(binding.dropdownAction.text.toString())
        val action = when (actionPos) {
            1 -> BlockAction.SILENCE
            2 -> BlockAction.SKIP_NOTIFICATION
            else -> BlockAction.REJECT
        }

        onSave?.invoke(
            BlockRule(
                name = name,
                ruleType = ruleType,
                blockAction = action,
                numberPrefix = if (ruleType == RuleType.PREFIX || ruleType == RuleType.PREFIX_AND_TIME) prefix else null,
                timeStart = if (ruleType == RuleType.TIME_RANGE || ruleType == RuleType.PREFIX_AND_TIME) timeStart else null,
                timeEnd = if (ruleType == RuleType.TIME_RANGE || ruleType == RuleType.PREFIX_AND_TIME) timeEnd else null
            )
        )
        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "AddRuleDialog"
    }
}
