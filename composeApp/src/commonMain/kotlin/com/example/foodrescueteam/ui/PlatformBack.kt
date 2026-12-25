package com.example.foodrescueteam.ui

import androidx.compose.runtime.Composable

/**
 * 系统返回键处理：Android 拦截返回键用于子页面返回 / Tab 回到冰箱；鸿蒙由宿主统一处理。
 */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
