package com.example.foodrescueteam.ui

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // 鸿蒙端由 ArkUI 宿主页面统一处理系统返回手势/返回键；页面内保留顶部返回按钮。
}
