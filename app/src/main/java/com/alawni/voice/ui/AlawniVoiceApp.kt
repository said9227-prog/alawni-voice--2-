package com.alawni.voice.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.alawni.voice.services.FloatingVoiceCommandService
import com.alawni.voice.speech.MicStatus
import com.alawni.voice.ui.screens.HistoryScreen
import com.alawni.voice.ui.screens.HomeDictationScreen
import com.alawni.voice.ui.screens.ModelsManagerScreen
import com.alawni.voice.ui.screens.OnboardingScreen
import com.alawni.voice.ui.screens.SettingsScreen
import com.alawni.voice.ui.screens.VoiceShortcutsScreen
import com.alawni.voice.ui.theme.AlawniTheme
import com.example.R

enum class AlawniDestination(
  val route: String,
  val labelAr: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  HOME("home", "الإملاء", Icons.Rounded.Mic, Icons.Outlined.Mic),
  SHORTCUTS("shortcuts", "الأوامر", Icons.Rounded.Bolt, Icons.Outlined.Bolt),
  MODELS("models", "الحزم", Icons.Rounded.CloudDownload, Icons.Outlined.CloudDownload),
  HISTORY("history", "السجل", Icons.Rounded.History, Icons.Outlined.History),
  SETTINGS("settings", "الإعدادات", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

private const val ROUTE_ONBOARDING = "onboarding"

@Composable
fun AlawniVoiceApp(
  viewModel: AlawniMainViewModel = viewModel(),
) {
  val context = LocalContext.current
  val activity = context as? ComponentActivity
  val lifecycleOwner = LocalLifecycleOwner.current
  val navController = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }

  val catalogModels by viewModel.catalogModels.collectAsStateWithLifecycle()
  val downloadStates by viewModel.downloadStates.collectAsStateWithLifecycle()
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val micStatus by viewModel.micStatus.collectAsStateWithLifecycle()
  val engineLoadState by viewModel.engineLoadState.collectAsStateWithLifecycle()
  val activeModel by viewModel.activeModel.collectAsStateWithLifecycle()
  val activeLanguage by viewModel.activeLanguage.collectAsStateWithLifecycle()
  val transcript by viewModel.transcript.collectAsStateWithLifecycle()
  val audioLevel by viewModel.audioLevel.collectAsStateWithLifecycle()
  val engineError by viewModel.engineError.collectAsStateWithLifecycle()
  val isOnline by viewModel.isNetworkOnline.collectAsStateWithLifecycle()
  val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
  val hasInstalledModel by viewModel.hasAnyInstalledModel.collectAsStateWithLifecycle()
  val hasEnglishModel by viewModel.hasEnglishModelInstalled.collectAsStateWithLifecycle()
  val shortcuts by viewModel.shortcuts.collectAsStateWithLifecycle()
  val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
  val quickSuggestions by viewModel.quickSuggestions.collectAsStateWithLifecycle()
  val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
  val isFloatingRunning by viewModel.isFloatingOrbRunning.collectAsStateWithLifecycle()

  var hasMicPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  var hasOverlayPermission by remember {
    mutableStateOf(FloatingVoiceCommandService.hasOverlayPermission(context))
  }
  var hasNotificationPermission by remember {
    mutableStateOf(
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    )
  }

  var showMicPermissionDialog by remember { mutableStateOf(false) }
  var showOverlayPermissionDialog by remember { mutableStateOf(false) }
  var pendingStartFloatingOrb by remember { mutableStateOf(false) }

  fun refreshPermissions() {
    hasMicPermission = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO,
    ) == PackageManager.PERMISSION_GRANTED
    hasOverlayPermission = FloatingVoiceCommandService.hasOverlayPermission(context)
    hasNotificationPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
      PackageManager.PERMISSION_GRANTED
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        refreshPermissions()
        if (pendingStartFloatingOrb && hasMicPermission && hasOverlayPermission) {
          pendingStartFloatingOrb = false
          viewModel.startFloatingOrbService()
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val notificationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasNotificationPermission = granted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
  }

  val overlaySettingsLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) {
    refreshPermissions()
    if (pendingStartFloatingOrb && hasMicPermission && hasOverlayPermission) {
      pendingStartFloatingOrb = false
      viewModel.startFloatingOrbService()
    }
  }

  fun openOverlaySettings() {
    val intent = Intent(
      Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
      Uri.parse("package:${context.packageName}"),
    )
    overlaySettingsLauncher.launch(intent)
  }

  val floatingNotificationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasNotificationPermission = granted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    refreshPermissions()
    if (!hasOverlayPermission) {
      showOverlayPermissionDialog = true
    } else if (hasMicPermission && pendingStartFloatingOrb) {
      pendingStartFloatingOrb = false
      viewModel.startFloatingOrbService()
    }
  }

  val floatingMicLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasMicPermission = granted
    if (!granted) {
      pendingStartFloatingOrb = false
      showMicPermissionDialog = true
      return@rememberLauncherForActivityResult
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
      floatingNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else if (!hasOverlayPermission) {
      showOverlayPermissionDialog = true
    } else if (pendingStartFloatingOrb) {
      pendingStartFloatingOrb = false
      viewModel.startFloatingOrbService()
    }
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasMicPermission = granted
    if (granted) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        settings.useForegroundService &&
        !hasNotificationPermission
      ) {
        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
      viewModel.toggleMicListening()
    } else {
      showMicPermissionDialog = true
    }
  }

  LaunchedEffect(uiMessage) {
    val msg = uiMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearMessage()
    }
  }

  DisposableEffect(settings.keepScreenOn, micStatus, activity) {
    if (activity != null && settings.keepScreenOn && micStatus == MicStatus.LISTENING) {
      activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
    onDispose {
      activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
  }

  val requestMicAndToggle = {
    refreshPermissions()
    if (hasMicPermission) {
      viewModel.toggleMicListening()
    } else {
      micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  val requestAllPermissionsAndStartFloating = {
    refreshPermissions()
    pendingStartFloatingOrb = true
    when {
      !hasMicPermission -> floatingMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission ->
        floatingNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      !hasOverlayPermission -> showOverlayPermissionDialog = true
      else -> {
        pendingStartFloatingOrb = false
        viewModel.startFloatingOrbService()
      }
    }
  }

  if (showMicPermissionDialog) {
    AlertDialog(
      onDismissRequest = { showMicPermissionDialog = false },
      title = { Text("إذن الميكروفون مطلوب") },
      text = { Text(stringResource(R.string.mic_permission_rationale)) },
      confirmButton = {
        TextButton(
          onClick = {
            showMicPermissionDialog = false
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
          },
        ) { Text("منح الإذن") }
      },
      dismissButton = {
        TextButton(onClick = { showMicPermissionDialog = false }) { Text("لاحقاً") }
      },
    )
  }

  if (showOverlayPermissionDialog) {
    AlertDialog(
      onDismissRequest = {
        showOverlayPermissionDialog = false
        pendingStartFloatingOrb = false
      },
      title = { Text("إذن الظهور فوق التطبيقات") },
      text = { Text(stringResource(R.string.overlay_permission_rationale)) },
      confirmButton = {
        TextButton(
          onClick = {
            showOverlayPermissionDialog = false
            openOverlaySettings()
          },
        ) { Text("فتح الإعدادات") }
      },
      dismissButton = {
        TextButton(
          onClick = {
            showOverlayPermissionDialog = false
            pendingStartFloatingOrb = false
          },
        ) { Text("لاحقاً") }
      },
    )
  }

  val startDestination = remember(settings.onboardingCompleted, hasInstalledModel) {
    if (!settings.onboardingCompleted && !hasInstalledModel) {
      ROUTE_ONBOARDING
    } else {
      AlawniDestination.HOME.route
    }
  }

  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: startDestination
  val showNavChrome = currentRoute != ROUTE_ONBOARDING

  AlawniTheme {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
          contentWindowInsets = WindowInsets(0, 0, 0, 0),
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          bottomBar = {
            if (showNavChrome && !useNavigationRail) {
              NavigationBar {
                AlawniDestination.entries.forEach { dest ->
                  val selected = currentRoute == dest.route
                  NavigationBarItem(
                    selected = selected,
                    onClick = {
                      navController.navigate(dest.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                          saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                      }
                    },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.labelAr,
                      )
                    },
                    label = { Text(dest.labelAr) },
                    modifier = Modifier.testTag("nav_${dest.route}"),
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
          ) {
            if (showNavChrome && useNavigationRail) {
              NavigationRail {
                AlawniDestination.entries.forEach { dest ->
                  val selected = currentRoute == dest.route
                  NavigationRailItem(
                    selected = selected,
                    onClick = {
                      navController.navigate(dest.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                          saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                      }
                    },
                    icon = {
                      Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.labelAr,
                      )
                    },
                    label = { Text(dest.labelAr) },
                    modifier = Modifier.testTag("rail_${dest.route}"),
                  )
                }
              }
            }

            NavHost(
              navController = navController,
              startDestination = startDestination,
              modifier = Modifier
                .weight(1f)
                .widthIn(max = 720.dp)
                .align(Alignment.CenterVertically),
            ) {
              composable(ROUTE_ONBOARDING) {
                OnboardingScreen(
                  models = catalogModels,
                  downloadStates = downloadStates,
                  hasInstalledModel = hasInstalledModel,
                  onDownload = viewModel::startOrResumeDownload,
                  onPause = viewModel::pauseDownload,
                  onDelete = viewModel::deleteModel,
                  onRedownload = viewModel::redownloadModel,
                  onActivateAndProceed = { modelId ->
                    viewModel.setDefaultAndActivateModel(modelId)
                    viewModel.completeOnboarding()
                    navController.navigate(AlawniDestination.HOME.route) {
                      popUpTo(ROUTE_ONBOARDING) { inclusive = true }
                    }
                  },
                  onContinueToApp = {
                    viewModel.completeOnboarding()
                    navController.navigate(AlawniDestination.HOME.route) {
                      popUpTo(ROUTE_ONBOARDING) { inclusive = true }
                    }
                  },
                )
              }

              composable(AlawniDestination.HOME.route) {
                HomeDictationScreen(
                  micStatus = micStatus,
                  engineLoadState = engineLoadState,
                  activeModel = activeModel,
                  activeLanguage = activeLanguage,
                  transcript = transcript,
                  audioLevel = audioLevel,
                  engineError = engineError,
                  hasInstalledModel = hasInstalledModel,
                  onSelectLanguage = viewModel::selectLanguage,
                  onMicToggle = requestMicAndToggle,
                  onStopAndSave = { viewModel.stopDictation() },
                  onCopy = { viewModel.copyText(transcript.fullText) },
                  onShare = { viewModel.shareText(context, transcript.fullText) },
                  onClear = viewModel::clearTranscript,
                  onManualTextChange = viewModel::updateManualTranscript,
                  onOpenModels = {
                    navController.navigate(AlawniDestination.MODELS.route) {
                      launchSingleTop = true
                    }
                  },
                )
              }

              composable(AlawniDestination.SHORTCUTS.route) {
                VoiceShortcutsScreen(
                  shortcuts = shortcuts,
                  installedApps = installedApps,
                  quickSuggestions = quickSuggestions,
                  isLoadingApps = isLoadingApps,
                  isFloatingRunning = isFloatingRunning,
                  hasMicPermission = hasMicPermission,
                  hasOverlayPermission = hasOverlayPermission,
                  hasNotificationPermission = hasNotificationPermission,
                  hasEnglishModel = hasEnglishModel,
                  ecoAutoRelease = settings.ecoFloatingAutoRelease,
                  onSetEcoAutoRelease = viewModel::setEcoFloatingAutoRelease,
                  onRequestAllPermissionsAndStart = requestAllPermissionsAndStartFloating,
                  onStopFloating = viewModel::stopFloatingOrbService,
                  onRequestMicPermission = {
                    if (!hasMicPermission) {
                      floatingMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                  },
                  onRequestOverlayPermission = {
                    if (!hasOverlayPermission) {
                      showOverlayPermissionDialog = true
                    }
                  },
                  onRequestNotificationPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                      notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                  },
                  onOpenModels = {
                    navController.navigate(AlawniDestination.MODELS.route) {
                      launchSingleTop = true
                    }
                  },
                  onRefreshApps = { viewModel.refreshInstalledApps(forceRefresh = true) },
                  onSaveShortcut = viewModel::saveVoiceShortcut,
                  onLaunchShortcut = viewModel::launchShortcutApp,
                  onDeleteShortcut = viewModel::deleteVoiceShortcut,
                )
              }

              composable(AlawniDestination.MODELS.route) {
                ModelsManagerScreen(
                  models = catalogModels,
                  downloadStates = downloadStates,
                  activeModelId = activeModel?.id,
                  defaultModelId = settings.defaultModelId,
                  isOnline = isOnline,
                  onDownload = viewModel::startOrResumeDownload,
                  onPause = viewModel::pauseDownload,
                  onDelete = viewModel::deleteModel,
                  onRedownload = viewModel::redownloadModel,
                  onSetDefaultAndActivate = viewModel::setDefaultAndActivateModel,
                )
              }

              composable(AlawniDestination.HISTORY.route) {
                HistoryScreen(
                  items = historyItems,
                  searchQuery = searchQuery,
                  onSearchQueryChange = viewModel::updateSearchQuery,
                  onCopyItem = viewModel::copyText,
                  onShareItem = { text -> viewModel.shareText(context, text) },
                  onDeleteItem = viewModel::deleteHistoryItem,
                  onDeleteAll = viewModel::deleteAllHistory,
                  onExportTxt = { viewModel.exportHistoryTxt(context, historyItems) },
                )
              }

              composable(AlawniDestination.SETTINGS.route) {
                SettingsScreen(
                  settings = settings,
                  onSetCpuThreads = viewModel::setCpuThreads,
                  onSetAutoSaveHistory = viewModel::setAutoSaveHistory,
                  onSetUseForegroundService = viewModel::setUseForegroundService,
                  onSetKeepScreenOn = viewModel::setKeepScreenOn,
                  onSetEcoFloatingAutoRelease = viewModel::setEcoFloatingAutoRelease,
                  onWipeAllLocalData = viewModel::wipeAllLocalData,
                )
              }
            }
          }
        }
      }
    }
  }
}
