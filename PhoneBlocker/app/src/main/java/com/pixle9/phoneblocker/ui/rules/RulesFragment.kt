package com.pixle9.phoneblocker.ui.rules

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.pixle9.phoneblocker.R
import com.pixle9.phoneblocker.data.BlockRule
import com.pixle9.phoneblocker.databinding.FragmentRulesBinding

class RulesFragment : Fragment() {

    private var _binding: FragmentRulesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RulesViewModel by viewModels()
    private lateinit var adapter: RulesAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentRulesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = RulesAdapter(
            onToggle = { viewModel.toggleRule(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.recyclerRules.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerRules.adapter = adapter

        viewModel.rules.observe(viewLifecycleOwner) { rules ->
            adapter.submitList(rules)
            binding.emptyState.visibility = if (rules.isEmpty()) View.VISIBLE else View.GONE
        }

        binding.fabAddRule.setOnClickListener {
            AddRuleDialog().also { sheet ->
                sheet.onSave = { rule ->
                    viewModel.addRule(rule)
                    Snackbar.make(binding.root, "规则已添加", Snackbar.LENGTH_SHORT).show()
                }
                sheet.show(parentFragmentManager, AddRuleDialog.TAG)
            }
        }
    }

    private fun confirmDelete(rule: BlockRule) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("删除规则")
            .setMessage("确认删除「${rule.name}」？")
            .setPositiveButton("删除") { _, _ ->
                viewModel.deleteRule(rule)
                Snackbar.make(binding.root, "已删除", Snackbar.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
