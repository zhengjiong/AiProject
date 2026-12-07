package com.zj.aiproject.core.error

/**
 * 全局错误类型（core 层）。
 * 各层错误统一映射为 AppError，再由表现层转换为用户可读文案。
 */
sealed interface AppError {
    data class Network(val message: String) : AppError
    data class Database(val message: String) : AppError
    data object Unauthorized : AppError

    fun toMessage(): String = when (this) {
        is Network -> "网络错误：$message"
        is Database -> "数据库错误：$message"
        Unauthorized -> "未授权，请先登录"
    }
}
