package com.example.foodrescueteam

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodrescueteam.platform.createPlatformDependencies
import com.example.foodrescueteam.presentation.AppStore
import com.example.foodrescueteam.presentation.BottomTab
import com.example.foodrescueteam.presentation.CoreUiState
import com.example.foodrescueteam.presentation.SubRoute
import com.example.foodrescueteam.ui.PlatformBackHandler
import com.example.foodrescueteam.ui.components.DividerLine
import com.example.foodrescueteam.ui.components.EmojiAvatar
import com.example.foodrescueteam.ui.components.PrimaryButton
import com.example.foodrescueteam.ui.screens.FoodEditorScreen
import com.example.foodrescueteam.ui.screens.FridgeScreen
import com.example.foodrescueteam.ui.screens.RecipeDetailScreen
import com.example.foodrescueteam.ui.screens.RescueScreen
import com.example.foodrescueteam.ui.screens.SettingsScreen
import com.example.foodrescueteam.ui.screens.StatsScreen
import com.example.foodrescueteam.ui.theme.AppPalette
import com.example.foodrescueteam.ui.theme.AppTheme
import com.example.foodrescueteam.util.Formatters

@Composable
internal fun App() {
    val deps = remember { createPlatformDependencies() }
    val store = remember { AppStore(deps) }

    LaunchedEffect(store) {
        store.initialize()
    }

    AppTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(store) {
            store.messages.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }

        val coreState by store.coreState.collectAsState()
        val tab by store.tab.collectAsState()
        val subRoute by store.subRoute.collectAsState()
        val fridge by store.fridge.collectAsState()
        val editor by store.editor.collectAsState()
        val rescue by store.rescue.collectAsState()
        val detail by store.detail.collectAsState()
        val stats by store.stats.collectAsState()
        val settings by store.settings.collectAsState()

        val todayEpochDay = remember { deps.dateProvider.todayEpochDay() }
        val formatTime: (Long) -> String = remember {
            { millis -> Formatters.dateTime(millis) { deps.dateProvider.localParts(it) } }
        }

        PlatformBackHandler(enabled = subRoute != null || tab != BottomTab.FRIDGE) {
            if (subRoute != null) store.navigateBack() else store.onTabSelected(BottomTab.FRIDGE)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppPalette.Background)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            when (val core = coreState) {
                CoreUiState.Loading -> StartupScreen()
                is CoreUiState.RecoverableError -> CoreErrorScreen(
                    message = core.message,
                    onRetry = { store.retryLoadCore() },
                )
                CoreUiState.Ready -> {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = AppPalette.Background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = AppPalette.Ink,
                                    contentColor = Color.White,
                                    shape = RoundedCornerShape(14.dp),
                                )
                            }
                        },
                        bottomBar = {
                            if (subRoute == null) {
                                AppBottomBar(
                                    current = tab,
                                    onSelect = { store.onTabSelected(it) },
                                )
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            when (subRoute) {
                                null -> when (tab) {
                                    BottomTab.FRIDGE -> FridgeScreen(
                                        state = fridge,
                                        onOpenSettings = { store.openSettings() },
                                        onSelectFilter = { store.selectFridgeFilter(it) },
                                        onAddFood = { store.openAddFood() },
                                        onEditFood = { store.openEditFood(it) },
                                        onRequestEat = { store.requestEat(it) },
                                        onRequestDiscard = { store.requestDiscard(it) },
                                        onDismissConfirm = { store.dismissFoodConfirm() },
                                        onConfirmAction = { store.confirmFoodAction() },
                                        onImportDemo = { store.importDemoFoods() },
                                    )
                                    BottomTab.RESCUE -> RescueScreen(
                                        state = rescue,
                                        imageLoader = store.imageLoader,
                                        formatTime = formatTime,
                                        onOpenSettings = { store.openSettings() },
                                        onToggleSelect = { store.toggleRescueSelection(it) },
                                        onGenerate = { store.generateRescuePlan() },
                                        onRetry = { store.retryRescuePlan() },
                                        onOpenRecipe = { store.openRecipeDetail(it) },
                                        onGoFridge = { store.onTabSelected(BottomTab.FRIDGE) },
                                    )
                                    BottomTab.STATS -> StatsScreen(
                                        state = stats,
                                        onOpenSettings = { store.openSettings() },
                                        onGoFridge = { store.onTabSelected(BottomTab.FRIDGE) },
                                    )
                                }

                                is SubRoute.FoodEditor -> FoodEditorScreen(
                                    state = editor,
                                    todayEpochDay = todayEpochDay,
                                    imageLoader = store.imageLoader,
                                    onBack = { store.navigateBack() },
                                    onInputModeChange = { store.setEditorInputMode(it) },
                                    onNameChange = { store.updateEditorName(it) },
                                    onQuickFood = { store.applyQuickFoodName(it) },
                                    onQuantityChange = { store.updateEditorQuantity(it) },
                                    onUnitChange = { store.updateEditorUnit(it) },
                                    onLocationChange = { store.updateEditorLocation(it) },
                                    onBarcodeChange = { store.updateEditorBarcode(it) },
                                    onClearBarcode = { store.clearEditorBarcode() },
                                    onQueryBarcode = { store.queryBarcode() },
                                    onQuickDays = { store.applyQuickExpiryDays(it) },
                                    onPickDate = { store.applyPickedExpiryDate(it) },
                                    onAdoptSuggestion = { store.adoptSuggestion() },
                                    onShelfLifeChange = { store.updateEditorShelfLife(it) },
                                    onSave = { store.saveEditor() },
                                )

                                is SubRoute.RecipeDetailRoute -> RecipeDetailScreen(
                                    state = detail,
                                    imageLoader = store.imageLoader,
                                    onBack = { store.navigateBack() },
                                    onRetry = { store.retryRecipeDetail() },
                                    onOpenCompleteDialog = { store.openCompleteDialog() },
                                    onDismissCompleteDialog = { store.dismissCompleteDialog() },
                                    onToggleConsumable = { store.toggleConsumable(it) },
                                    onConfirmComplete = { store.confirmCompleteRescue() },
                                    onToggleTranslation = { store.toggleTranslation() },
                                )

                                SubRoute.Settings -> SettingsScreen(
                                    state = settings,
                                    onBack = { store.navigateBack() },
                                    onSelectThreshold = { store.selectThreshold(it) },
                                    onRequestClearCache = { store.requestClearCache() },
                                    onRequestRestoreDemo = { store.requestRestoreDemo() },
                                    onDismissConfirm = { store.dismissSettingsConfirm() },
                                    onConfirmClearCache = { store.confirmClearCache() },
                                    onConfirmRestoreDemo = { store.confirmRestoreDemo() },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppBottomBar(current: BottomTab, onSelect: (BottomTab) -> Unit) {
    Column {
        DividerLine()
        NavigationBar(
            containerColor = AppPalette.Card,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0),
        ) {
            BottomTab.entries.forEach { item ->
                val selected = item == current
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(item) },
                    icon = {
                        Text(
                            item.emoji,
                            fontSize = 20.sp,
                            color = if (selected) AppPalette.Primary else AppPalette.InkFaint,
                        )
                    },
                    label = {
                        Text(
                            item.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) AppPalette.PrimaryDeep else AppPalette.InkFaint,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppPalette.Primary,
                        selectedTextColor = AppPalette.PrimaryDeep,
                        indicatorColor = AppPalette.PrimarySoft,
                        unselectedIconColor = AppPalette.InkFaint,
                        unselectedTextColor = AppPalette.InkFaint,
                    ),
                )
            }
        }
    }
}

@Composable
private fun StartupScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppPalette.Background),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            EmojiAvatar(emoji = "🧊", size = 88.dp)
            Spacer(Modifier.height(16.dp))
            Text("临期救援队", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink)
            Spacer(Modifier.height(6.dp))
            Text("正在读取本地数据…", fontSize = 13.sp, color = AppPalette.InkSoft)
            Spacer(Modifier.height(18.dp))
            CircularProgressIndicator(color = AppPalette.Primary, strokeWidth = 3.dp)
        }
    }
}

@Composable
private fun CoreErrorScreen(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppPalette.Background)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            EmojiAvatar(emoji = "🛟", size = 84.dp, background = AppPalette.RedSoft)
            Spacer(Modifier.height(16.dp))
            Text("本地数据读取失败", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppPalette.Ink)
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                fontSize = 13.sp,
                color = AppPalette.RedDark,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "系统没有清空原始数据，你的库存与记录仍保留在本地存储中。请尝试重试读取；若持续失败，请勿卸载或清除应用数据。",
                fontSize = 12.sp,
                color = AppPalette.InkSoft,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = "重试读取",
                onClick = onRetry,
                modifier = Modifier.width(200.dp),
                emoji = "🔄",
            )
        }
    }
}
