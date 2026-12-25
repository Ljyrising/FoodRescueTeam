# 临期救援队（FoodRescueTeam）

基于 Kotlin Multiplatform + Compose Multiplatform 的跨端应用，支持 Android 与 HarmonyOS（鸿蒙）双端。用于管理临期食材、推荐可做的菜谱并记录救援/浪费统计。

## 功能概览

- 食材入库、临期提醒与状态管理
- 菜谱推荐、菜谱详情与步骤说明
- 菜谱英文做法一键译成中文（MyMemory 免费翻译接口，带本地缓存）
- 统计数据与设置项
- Android（SharedPreferences）与鸿蒙（Preferences NAPI）双端持久化

## 目录结构

- `composeApp/`：共享 KMP 模块（`commonMain` / `androidMain` / `ohosMain`）与单元测试（`commonTest`）
- `harmonyApp/`：鸿蒙宿主工程（ArkTS + NAPI 桥接）
- `runscript/`：鸿蒙应用运行辅助脚本
- `gradle/libs.versions.toml`：依赖版本目录

## 本地环境要求

- JDK 17
- Android SDK（`ANDROID_HOME` 或 `local.properties` 中的 `sdk.dir`）
- 鸿蒙打包需 DevEco Studio 与 HarmonyOS SDK（`local.properties` 中的 `local.deveco.path`）
- `local.properties`、签名配置与证书不纳入版本库，需按本机路径自行创建

## 构建与测试

```bash
# 运行共享单元测试
./gradlew :composeApp:testDebugUnitTest

# 构建 Android 调试 APK
./gradlew :composeApp:assembleDebug

# 为鸿蒙工程生成 KMP 原生库（双 ABI）与头文件
./gradlew :composeApp:publishDebugBinariesToHarmonyApp

# 之后在 DevEco Studio 打开 harmonyApp 并配置本机签名，或执行 hvigorw assembleHap 打包 HAP
```

说明：`harmonyApp/entry/libs/<abi>/libkn.so` 为 Gradle 发布任务生成的编译产物，不提交；首次打包鸿蒙端前请先执行 `publishDebugBinariesToHarmonyApp`。

## 第三方服务说明

- 菜谱数据：TheMealDB
- 商品数据：Open Food Facts
- 翻译：MyMemory（无需密钥，匿名额度有限，机器翻译仅供参考）

以上均为公开只读接口，代码中不包含任何私有密钥。
