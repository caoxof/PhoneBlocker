package com.pixle9.phoneblocker.ui.rules

import android.content.Context
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.pixle9.phoneblocker.R
import com.pixle9.phoneblocker.data.BlockAction
import com.pixle9.phoneblocker.data.BlockRule
import com.pixle9.phoneblocker.data.RuleType
import com.pixle9.phoneblocker.databinding.DialogAddRuleBinding

class AddRuleDialog(
    private val context: Context,
    private val onSave: (BlockRule) -> Unit
) {
    private val binding = DialogAddRuleBinding.inflate(LayoutInflater.from(context))
    private var timeStart = "22:00"
    private var timeEnd = "08:00"

    fun show() {
        setupSpinners()
        setupTimePickers()
        setupRuleTypeVisibility()

        MaterialAlertDialogBuilder(context)
            .setTitle("添加拦截规则")
            .setView(binding.root)
            .setPositiveButton("保存") { _, _ -> saveRule() }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun setupSpinners() {
        // 规则类型
        val ruleTypes = listOf("仅陌生号码", "特定号段", "特定时段", "号段+时段")
        binding.spinnerRuleType.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, ruleTypes)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        binding.spinnerRuleType.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: android.widget.AdapterView<*>?, v: android.view.View?, pos: Int, id: Long) {
                updateVisibility(pos)
            }
            override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
        }

        // 拦截方式
        val actions = listOf("直接挂断", "静音振铃", "静默拒接")
        binding.spinnerAction.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, actions)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
    }

    private fun setupTimePickers() {
        binding.btnTimeStart.text = timeStart
        binding.btnTimeEnd.text = timeEnd

        binding.btnTimeStart.setOnClickListener {
            showTimePicker(22, 0) { h, m ->
                timeStart = "%02d:%02d".format(h, m)
                binding.btnTimeStart.text = timeStart
            }
        }
        binding.btnTimeEnd.setOnClickListener {
            showTimePicker(8, 0) { h, m ->
                timeEnd = "%02d:%02d".format(h, m)
                binding.btnTimeEnd.text = timeEnd
            }
        }
    }

    private fun showTimePicker(initHour: Int, initMin: Int, onPick: (Int, Int) -> Unit) {
        // MaterialTimePicker requires FragmentManager; use simple TimePickerDialog fallback
        val dlg = android.app.TimePickerDialog(context, { _, h, m -> onPick(h, m) }, initHour, initMin, true)
        dlg.show()
    }

    private fun setupRuleTypeVisibility() = updateVisibility(0)

    private fun updateVisibility(pos: Int) {
        binding.layoutPrefix.visibility = if (pos == 1 || pos == 3) android.view.View.VISIBLE else android.view.View.GONE
        binding.layoutTime.visibility = if (pos == 2 || pos == 3) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun saveRule() {
        val name = binding.editRuleName.text?.toString()?.trim()
        if (name.isNullOrEmpty()) {
            Toast.makeText(context, "请填写规则名称", Toast.LENGTH_SHORT).show()
            return
        }

        val ruleType = when (binding.spinnerRuleType.selectedItemPosition) {
            0 -> RuleType.UNKNOWN_CALLER
            1 -> RuleType.PREFIX
            2 -> RuleType.TIME_RANGE
            else -> RuleType.PREFIX_AND_TIME
        }

        val prefix = binding.editPrefix.text?.toString()?.trim()
        if ((ruleType == RuleType.PREFIX || ruleType == RuleType.PREFIX_AND_TIME) && prefix.isNullOrEmpty()) {
            Toast.makeText(context, "请填写号段前缀", Toast.LENGTH_SHORT).show()
            return
        }

        val action = when (binding.spinnerAction.selectedItemPosition) {
            0 -> BlockAction.REJECT
            1 -> BlockAction.SILENCE
            else -> BlockAction.SKIP_NOTIFICATION
        }

        onSave(
            BlockRule(
                name = name,
                ruleType = ruleType,
                blockAction = action,
                numberPrefix = if (ruleType == RuleType.PREFIX || ruleType == RuleType.PREFIX_AND_TIME) prefix else null,
                timeStart = if (ruleType == RuleType.TIME_RANGE || ruleType == RuleType.PREFIX_AND_TIME) timeStart else null,
                timeEnd = if (ruleType == RuleType.TIME_RANGE || ruleType == RuleType.PREFIX_AND_TIME) timeEnd else null
            )
        )
    }
}
