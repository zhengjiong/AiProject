package com.zj.aiproject.presentation.itemlist

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.zj.aiproject.R
import com.zj.aiproject.databinding.ActivityMainBinding
import com.zj.aiproject.domain.model.Categories
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Item 列表页（View 体系）。
 *
 * 展示的 skill 模式（View 版本）：
 * - repeatOnLifecycle(STARTED) 收集 Flow（对应 Compose 的 LaunchedEffect），
 *   生命周期安全，避免后台泄漏
 * - 所有异步逻辑都在 ViewModel 中，Activity 只做状态渲染
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: ItemListViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding
    private val adapter = ItemListAdapter { viewModel.deleteItem(it) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearch()
        setupChips()
        setupSync()
        setupFab()

        observeState()
        observeItems()
        observeEffects()
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) =
                viewModel.onSearchQueryChange(s?.toString().orEmpty())
        })
    }

    private fun setupChips() {
        listOf(Categories.ALL, Categories.WORK, Categories.LIFE, Categories.STUDY).forEach { category ->
            val chip = Chip(this).apply {
                text = Categories.displayName(category)
                isCheckable = true
                tag = category
            }
            binding.chipGroup.addView(chip)
        }
        (binding.chipGroup.getChildAt(0) as Chip).isChecked = true
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val category = binding.chipGroup.findViewById<Chip>(checkedId).tag as String
            viewModel.onCategoryChange(category)
        }
    }

    private fun setupSync() {
        binding.syncButton.setOnClickListener { viewModel.refresh() }
    }

    private fun setupFab() {
        binding.fab.setOnClickListener {
            val input = TextInputEditText(this).apply {
                hint = getString(R.string.input_item_title)
                setPadding(48, 32, 48, 32)
            }
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.add_item)
                .setView(input)
                .setPositiveButton(R.string.confirm) { _, _ ->
                    viewModel.addItem(input.text?.toString().orEmpty())
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.progressBar.isVisible = state.isLoading
                    state.error?.let { Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show() }
                }
            }
        }
    }

    private fun observeItems() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.items.collect { items ->
                    adapter.submitList(items)
                    binding.emptyView.isVisible = items.isEmpty() && !binding.progressBar.isVisible
                }
            }
        }
    }

    private fun observeEffects() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.effects.collect { effect ->
                    when (effect) {
                        is ItemListViewModel.Effect.ShowSnackbar ->
                            Snackbar.make(binding.root, effect.message, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
