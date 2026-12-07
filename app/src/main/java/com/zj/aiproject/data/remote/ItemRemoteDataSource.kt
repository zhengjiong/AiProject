package com.zj.aiproject.data.remote

import kotlinx.coroutines.delay

/**
 * 远程数据源（data 层）——Fake 实现，模拟网络请求。
 * 实际项目中替换为 Retrofit/Ktor 客户端即可，上层无需改动。
 */
class ItemRemoteDataSource {

    /** 模拟服务端返回的 DTO */
    data class ItemDto(
        val id: String,
        val title: String,
        val description: String,
        val tags: List<String>,
        val status: String,
        val category: String
    )

    private val remoteItems = listOf(
        ItemDto("r-1", "编写项目周报", "整理本周进展，同步给团队", listOf("文档"), "ACTIVE", "work"),
        ItemDto("r-2", "评审架构方案", "确认数据层模块边界与依赖方向", listOf("架构"), "ACTIVE", "work"),
        ItemDto("r-3", "预约健身房", "周三晚上 8 点力量训练", listOf("健康"), "DRAFT", "life"),
        ItemDto("r-4", "购买生日礼物", "提前准备周末的家庭聚餐", listOf("家庭"), "ACTIVE", "life"),
        ItemDto("r-5", "学习协程取消机制", "阅读结构化并发官方文档", listOf("kotlin"), "ACTIVE", "study"),
        ItemDto("r-6", "练习 Flow 操作符", "手写 debounce/retryWhen 示例", listOf("kotlin"), "DRAFT", "study")
    )

    suspend fun fetchItems(category: String): List<ItemDto> {
        delay(800) // 模拟网络延迟
        return if (category == "all") remoteItems
        else remoteItems.filter { it.category == category }
    }
}
