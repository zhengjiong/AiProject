package com.zj.aiproject.presentation.itemlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zj.aiproject.domain.model.Categories
import com.zj.aiproject.domain.model.Item
import com.zj.aiproject.domain.model.Status
import com.zj.aiproject.domain.usecase.DeleteItemUseCase
import com.zj.aiproject.domain.usecase.GetItemsByCategoryUseCase
import com.zj.aiproject.domain.usecase.ObserveItemsUseCase
import com.zj.aiproject.domain.usecase.SaveItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * Item 列表 ViewModel（presentation 层）。
 *
 * 展示的 skill 模式：
 * - StateFlow 管理 UI 状态
 * - SharedFlow 处理一次性事件（Effect）
 * - combine 组合多个 Flow（条目流 + 搜索防抖流 + 分类过滤流）
 * - WhileSubscribed(5_000) 在配置变更时无需重启流
 */
@HiltViewModel
class ItemListViewModel @Inject constructor(
    observeItems: ObserveItemsUseCase,
    private val getItemsByCategory: GetItemsByCategoryUseCase,
    private val saveItem: SaveItemUseCase,
    private val deleteItem: DeleteItemUseCase,
) : ViewModel() {

    /** UI 状态——不可变数据类，只通过 update 修改 */
    data class UiState(
        val isLoading: Boolean = false,
        val category: String = Categories.ALL,
        val error: String? = null
    )

    /** 一次性事件——不应因配置变更（屏幕旋转）而重放 */
    sealed interface Effect {
        data class ShowSnackbar(val message: String) : Effect
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<Effect>()
    val effects: SharedFlow<Effect> = _effects.asSharedFlow()

    private val searchQuery = MutableStateFlow("")

    /**
     * 列表数据流：combine 组合三个流——
     * 1. 本地条目流（Room 变化自动发射）
     * 2. 搜索词流（debounce 300ms 防抖 + distinctUntilChanged 去重）
     * 3. 分类过滤流
     */
    val items: StateFlow<List<Item>> = combine(
        observeItems(),
        searchQuery.debounce(300).distinctUntilChanged(),
        _state.map { it.category }.distinctUntilChanged()
    ) { items, query, category ->
        items.filter { item ->
            (category == Categories.ALL || item.category == category) &&
                (query.isBlank() || item.title.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        // 首次进入同步一次远端数据
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onCategoryChange(category: String) {
        _state.update { it.copy(category = category) }
    }

    /** 从远端同步当前分类数据到本地（isLoading 在 finally 中复位，取消时也会执行） */
    fun refresh() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }
                getItemsByCategory(_state.value.category)
                    .onSuccess { _state.update { it.copy(error = null) } }
                    .onFailure { e ->
                        _state.update { it.copy(error = e.message) }
                        _effects.emit(Effect.ShowSnackbar(e.message ?: "同步失败"))
                    }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun addItem(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val category = _state.value.category.let {
                if (it == Categories.ALL) Categories.WORK else it
            }
            val item = Item(
                id = UUID.randomUUID().toString(),
                title = trimmed,
                description = "本地添加的条目",
                tags = listOf("local"),
                status = Status.ACTIVE,
                category = category
            )
            saveItem(item)
                .onSuccess { _effects.emit(Effect.ShowSnackbar("已添加：$trimmed")) }
                .onFailure { _effects.emit(Effect.ShowSnackbar("添加失败：${it.message}")) }
        }
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch {
            deleteItem(item.id)
                .onSuccess { _effects.emit(Effect.ShowSnackbar("已删除：${item.title}")) }
                .onFailure { _effects.emit(Effect.ShowSnackbar("删除失败：${it.message}")) }
        }
    }
}
