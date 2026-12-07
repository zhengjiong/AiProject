package com.zj.aiproject

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * 应用入口——@HiltAndroidApp 触发 Hilt 依赖注入代码生成。
 */
@HiltAndroidApp
class AiProjectApplication : Application()
