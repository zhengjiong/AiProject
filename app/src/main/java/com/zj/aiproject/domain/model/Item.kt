package com.zj.aiproject.domain.model

/**
 * 领域模型（domain 层）——纯 Kotlin 数据类，不含任何框架注解。
 */
data class Item(
    val id: String,
    val title: String,
    val description: String,
    val tags: List<String>,
    val status: Status,
    val category: String
)

enum class Status { DRAFT, ACTIVE, ARCHIVED }

/** 条目分类常量 */
object Categories {
    const val ALL = "all"
    const val WORK = "work"
    const val LIFE = "life"
    const val STUDY = "study"

    /** 分类中文名，供 UI 展示 */
    fun displayName(category: String): String = when (category) {
        ALL -> "全部"
        WORK -> "工作"
        LIFE -> "生活"
        STUDY -> "学习"
        else -> category
    }
}
