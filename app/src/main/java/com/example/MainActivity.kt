package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reminder.NotificationHelper
import com.example.ui.components.DynamicIslandToastHost
import com.example.ui.components.MinimalistTasbihSheet
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.DhikrTheme
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.viewmodel.DhikrViewModel

private data class NavDestination(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_ITEMS = listOf(
    NavDestination(0, "اليوم", Icons.Rounded.WbSunny, Icons.Outlined.WbSunny, "nav_today"),
    NavDestination(1, "الأذكار", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_adhkar"),
    NavDestination(2, "المنبّهات", Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive, "nav_reminders"),
    NavDestination(3, "الإعدادات", Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_settings")
)

class MainActivity : ComponentActivity() {

    private var initialTabState = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val tabFromIntent = intent?.getIntExtra(NotificationHelper.EXTRA_OPEN_TAB, 0) ?: 0
        initialTabState.intValue = tabFromIntent.coerceIn(0, 3)

        setContent {
            val viewModel: DhikrViewModel = viewModel()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DhikrTheme(preferences = preferences) {
                    DhikrAppRoot(
                        viewModel = viewModel,
                        requestedTab = initialTabState.intValue
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val tab = intent.getIntExtra(NotificationHelper.EXTRA_OPEN_TAB, -1)
        if (tab in 0..3) {
            initialTabState.intValue = tab
        }
    }
}

@Composable
private fun DhikrAppRoot(
    viewModel: DhikrViewModel,
    requestedTab: Int
) {
    val colors = LocalDhikrColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val allAdhkar by viewModel.allAdhkar.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val tasbihItems by viewModel.tasbihItems.collectAsStateWithLifecycle()
    val todayLog by viewModel.todayLog.collectAsStateWithLifecycle()
    val streakDays by viewModel.streakDays.collectAsStateWithLifecycle()
    val playingKey by viewModel.playingKey.collectAsStateWithLifecycle()
    val activeReaderCategory by viewModel.activeReaderCategory.collectAsStateWithLifecycle()
    val showTasbihSheet by viewModel.showTasbihSheet.collectAsStateWithLifecycle()
    val islandMessage by viewModel.islandMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableIntStateOf(requestedTab) }
    LaunchedEffect(requestedTab) {
        if (requestedTab in 0..3) currentTab = requestedTab
    }

    BackHandler(enabled = currentTab != 0) {
        currentTab = 0
    }

    var hasNotificationPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var canUseExactAlarms by remember {
        mutableStateOf(viewModel.canUseExactAlarms())
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = NotificationHelper.hasNotificationPermission(context)
                canUseExactAlarms = viewModel.canUseExactAlarms()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || NotificationHelper.hasNotificationPermission(context)
    }

    val requestNotifPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = colors.canvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    IosFrostedTabBar(
                        currentTab = currentTab,
                        onSelectTab = { idx ->
                            if (idx == 1 && currentTab == 1) {
                                viewModel.openReaderCategory(null)
                            }
                            currentTab = idx
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = colors.cardSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        NAV_ITEMS.forEach { dest ->
                            val selected = currentTab == dest.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = dest.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = colors.accent,
                                    selectedTextColor = colors.accent,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = colors.secondaryText,
                                    unselectedTextColor = colors.secondaryText
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        0 -> TodayScreen(
                            preferences = preferences,
                            allAdhkar = allAdhkar,
                            todayLog = todayLog,
                            streakDays = streakDays,
                            hasNotificationPermission = hasNotificationPermission,
                            onRequestNotificationPermission = requestNotifPermission,
                            onOpenCategory = { category ->
                                viewModel.openReaderCategory(category)
                                currentTab = 1
                            },
                            onOpenTasbihSheet = { viewModel.setShowTasbihSheet(true) },
                            onTapSalawat = viewModel::recordSalawatTap,
                            onCycleSalawatFormula = viewModel::cycleSalawatFormula
                        )

                        1 -> AdhkarScreen(
                            activeCategory = activeReaderCategory,
                            allAdhkar = allAdhkar,
                            preferences = preferences,
                            playingKey = playingKey,
                            onSelectCategory = viewModel::openReaderCategory,
                            onOpenTasbihSheet = { viewModel.setShowTasbihSheet(true) },
                            onTapDhikr = viewModel::incrementDhikr,
                            onResetCategory = viewModel::resetAdhkarCategory,
                            onSpeakDhikr = viewModel::toggleSpeakText,
                            onSetFontScale = viewModel::setFontScale,
                            onSetShowDiacritics = viewModel::setShowDiacritics,
                            onShareImage = viewModel::shareDhikrAsImage,
                            onShareText = viewModel::shareDhikrAsText
                        )

                        2 -> RemindersScreen(
                            preferences = preferences,
                            reminders = reminders,
                            playingKey = playingKey,
                            hasNotificationPermission = hasNotificationPermission,
                            canUseExactAlarms = canUseExactAlarms,
                            onRequestNotificationPermission = requestNotifPermission,
                            onImportAudioForReminder = viewModel::importAudioForReminder,
                            onPreviewLocalFile = viewModel::togglePlayCustomAudio,
                            onToggleReminder = viewModel::toggleReminder,
                            onSaveReminder = viewModel::saveReminder,
                            onDeleteReminder = viewModel::deleteReminder,
                            onSetQuietHoursEnabled = viewModel::setQuietHoursEnabled,
                            onSetQuietHoursStart = viewModel::setQuietHoursStart,
                            onSetQuietHoursEnd = viewModel::setQuietHoursEnd,
                            onTestReminderNow = viewModel::testReminderNow
                        )

                        else -> SettingsScreen(
                            preferences = preferences,
                            streakDays = streakDays,
                            todaySalawatCount = todayLog.salawatCount,
                            playingKey = playingKey,
                            onImportDefaultAudio = { uri ->
                                viewModel.importDefaultCustomAudio(uri, alsoAttachToSalawatReminder = true)
                            },
                            onClearDefaultAudio = viewModel::clearDefaultCustomAudio,
                            onPreviewDefaultAudio = {
                                viewModel.togglePlayCustomAudio(
                                    "settings_default_audio",
                                    preferences.defaultCustomAudioPath
                                )
                            },
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetCharcoalTone = viewModel::setCharcoalTone,
                            onSetAccentPalette = viewModel::setAccentPalette,
                            onSetFontScale = viewModel::setFontScale,
                            onSetUseAmiri = viewModel::setUseAmiriForAdhkar,
                            onSetShowDiacritics = viewModel::setShowDiacritics,
                            onSetDailySalawatGoal = viewModel::setDailySalawatGoal,
                            onResetDailyProgress = viewModel::resetAllDailyProgress,
                            onSetTtsRate = viewModel::setTtsSpeechRate,
                            onSetRespectSilent = viewModel::setRespectSilentMode,
                            onTestVoice = {
                                viewModel.toggleSpeakText(
                                    "settings_voice_test",
                                    "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ"
                                )
                            }
                        )
                    }
                }
            }
        }

        // Dynamic Island Toast Banner Overlay at Top of Screen
        DynamicIslandToastHost(
            message = islandMessage,
            onDismiss = viewModel::dismissToast
        )

        // Minimalist Eyes-Free Tasbih Bottom Sheet
        if (showTasbihSheet) {
            MinimalistTasbihSheet(
                items = tasbihItems,
                onDismiss = { viewModel.setShowTasbihSheet(false) },
                onTapItem = viewModel::tapTasbihItem,
                onResetItem = viewModel::resetTasbihItem,
                onAddCustomItem = viewModel::addCustomTasbih,
                onDeleteItem = viewModel::deleteTasbihItem
            )
        }
    }
}

@Composable
private fun IosFrostedTabBar(
    currentTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val colors = LocalDhikrColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.cardSurface.copy(alpha = 0.94f))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NAV_ITEMS.forEach { dest ->
                val selected = currentTab == dest.index
                val tint = if (selected) colors.accent else colors.secondaryText
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectTab(dest.index) }
                        .testTag(dest.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = tint,
                        modifier = Modifier.size(23.dp)
                    )
                    Text(
                        text = dest.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = tint
                    )
                }
            }
        }
    }
}
