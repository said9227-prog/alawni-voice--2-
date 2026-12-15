package com.alawni.voice.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.alawni.voice.database.VoiceShortcutEntity
import com.alawni.voice.shortcuts.InstalledAppInfo
import com.alawni.voice.shortcuts.SuggestedShortcut
import com.alawni.voice.ui.theme.EmeraldDeep
import com.alawni.voice.ui.theme.EmeraldPrimary
import com.alawni.voice.ui.theme.GoldAccent
import com.alawni.voice.ui.theme.GoldBright

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceShortcutsScreen(
  shortcuts: List<VoiceShortcutEntity>,
  installedApps: List<InstalledAppInfo>,
  quickSuggestions: List<SuggestedShortcut>,
  isLoadingApps: Boolean,
  isFloatingRunning: Boolean,
  hasMicPermission: Boolean,
  hasOverlayPermission: Boolean,
  hasNotificationPermission: Boolean,
  hasEnglishModel: Boolean,
  ecoAutoRelease: Boolean = true,
  onSetEcoAutoRelease: (Boolean) -> Unit = {},
  onRequestAllPermissionsAndStart: () -> Unit,
  onStopFloating: () -> Unit,
  onRequestMicPermission: () -> Unit,
  onRequestOverlayPermission: () -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onOpenModels: () -> Unit,
  onRefreshApps: () -> Unit,
  onSaveShortcut: (phrase: String, app: InstalledAppInfo, editingId: Long?) -> Unit,
  onLaunchShortcut: (VoiceShortcutEntity) -> Unit,
  onDeleteShortcut: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  var phraseInput by rememberSaveable { mutableStateOf("") }
  var selectedAppPkg by rememberSaveable { mutableStateOf<String?>(null) }
  var editingShortcutId by rememberSaveable { mutableStateOf<Long?>(null) }
  var showAppPicker by remember { mutableStateOf(false) }

  val selectedApp = remember(selectedAppPkg, installedApps) {
    installedApps.firstOrNull { it.packageName == selectedAppPkg }
  }

  val iconLookup = remember(installedApps) {
    installedApps.associate { it.packageName to it.iconBitmap }
  }

  val allCorePermissionsReady = hasMicPermission && hasOverlayPermission

  if (showAppPicker) {
    InstalledAppsPickerDialog(
      apps = installedApps,
      isLoading = isLoadingApps,
      onRefresh = onRefreshApps,
      onSelect = { app ->
        selectedAppPkg = app.packageName
        if (phraseInput.isBlank()) {
          phraseInput = "open ${app.appName}"
        }
        showAppPicker = false
      },
      onDismiss = { showAppPicker = false },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Floating Voice Launcher Hero Control Card
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier
          .fillMaxWidth()
          .background(
            brush = Brush.linearGradient(listOf(EmeraldDeep, EmeraldPrimary)),
            shape = RoundedCornerShape(24.dp),
          ),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier = Modifier
                  .size(54.dp)
                  .clip(CircleShape)
                  .background(
                    if (isFloatingRunning) GoldBright else Color.White.copy(alpha = 0.14f),
                  )
                  .border(2.dp, GoldBright, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Mic,
                  contentDescription = null,
                  tint = if (isFloatingRunning) EmeraldDeep else GoldBright,
                  modifier = Modifier.size(28.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "الزر الصوتي العائم",
                  style = MaterialTheme.typography.titleLarge,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = if (isFloatingRunning) {
                    "مُفعّل فوق التطبيقات • اضغط وقل مثلاً open WhatsApp"
                  } else {
                    "افتح أي تطبيق فوراً بصوتك من أي شاشة دون إنترنت"
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.88f),
                )
              }
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            PermissionStatusPill(
              label = "الميكروفون",
              granted = hasMicPermission,
              onClick = onRequestMicPermission,
              tag = "perm_mic_pill",
            )
            PermissionStatusPill(
              label = "الظهور فوق التطبيقات",
              granted = hasOverlayPermission,
              onClick = onRequestOverlayPermission,
              tag = "perm_overlay_pill",
            )
            PermissionStatusPill(
              label = "الإشعارات",
              granted = hasNotificationPermission,
              onClick = onRequestNotificationPermission,
              tag = "perm_notif_pill",
            )
            PermissionStatusPill(
              label = if (hasEnglishModel) "نموذج إنجليزي جاهز" else "حمّل نموذجاً إنجليزياً",
              granted = hasEnglishModel,
              onClick = onOpenModels,
              tag = "perm_en_model_pill",
            )
          }

          // Eco RAM & Battery Mode Banner + Toggle
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.11f),
            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("eco_mode_panel"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                  Text(
                    text = "⚡ وضع توفير البطارية والرام (عند الضغط فقط)",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = if (ecoAutoRelease) {
                      "خمول: 0% ميكروفون وذاكرة • يتفعل عند الضغط ويحرر الرام فور فتح التطبيق"
                    } else {
                      "إبقاء النموذج الإنجليزي محمّلاً بالذاكرة لاستجابة فورية"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.88f),
                  )
                }
                Switch(
                  checked = ecoAutoRelease,
                  onCheckedChange = onSetEcoAutoRelease,
                  colors = SwitchDefaults.colors(
                    checkedThumbColor = EmeraldDeep,
                    checkedTrackColor = GoldBright,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.White.copy(alpha = 0.28f),
                  ),
                  modifier = Modifier.testTag("eco_auto_release_switch"),
                )
              }
              Text(
                text = "اسحب الزر لحواف الشاشة • أو للأسفل للإخفاء • أو تحكم به من لوحة الإعدادات السريعة",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
              )
            }
          }

          Button(
            onClick = {
              if (isFloatingRunning) {
                onStopFloating()
              } else {
                onRequestAllPermissionsAndStart()
              }
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isFloatingRunning) Color.White else GoldBright,
              contentColor = EmeraldDeep,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("toggle_floating_orb_btn"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(
              imageVector = if (isFloatingRunning) Icons.Rounded.Close else Icons.Rounded.Bolt,
              contentDescription = null,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = when {
                isFloatingRunning -> "إيقاف الزر العائم"
                allCorePermissionsReady -> "تشغيل الزر العائم فوق التطبيقات"
                else -> "منح جميع الأذونات وتشغيل الزر العائم"
              },
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    // 2. Inline Word/Phrase <-> Installed App Builder Card
    item {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (editingShortcutId != null) "تعديل الأمر الصوتي" else "إضافة أمر صوتي لفتح تطبيق",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            if (editingShortcutId != null) {
              TextButton(
                onClick = {
                  editingShortcutId = null
                  phraseInput = ""
                  selectedAppPkg = null
                },
              ) {
                Text("إلغاء التعديل")
              }
            }
          }

          // Side-by-side layout: Spoken English phrase + App Picker from Phone App Manager
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              OutlinedTextField(
                value = phraseInput,
                onValueChange = { phraseInput = it },
                label = { Text("الكلمة / العبارة") },
                placeholder = { Text("camera / open WhatsApp") },
                singleLine = true,
                modifier = Modifier
                  .weight(1.05f)
                  .testTag("shortcut_phrase_input"),
                shape = RoundedCornerShape(14.dp),
              )
            }

            Surface(
              onClick = { showAppPicker = true },
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              border = BorderStroke(
                width = 1.dp,
                color = if (selectedApp != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              ),
              modifier = Modifier
                .weight(0.95f)
                .heightIn(min = 56.dp)
                .testTag("pick_installed_app_btn"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (selectedApp != null) {
                  AppIconAvatar(
                    icon = selectedApp.iconBitmap,
                    appName = selectedApp.appName,
                    sizeDp = 32,
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = selectedApp.appName,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "تغيير التطبيق",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = if (isLoadingApps) "جاري الجلب..." else "حدد التطبيق",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          if (quickSuggestions.isNotEmpty() && editingShortcutId == null) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "اقتراحات سريعة من تطبيقات جهازك:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                quickSuggestions.forEach { suggestion ->
                  AssistChip(
                    onClick = {
                      phraseInput = suggestion.phrase
                      selectedAppPkg = suggestion.app.packageName
                    },
                    label = { Text("${suggestion.phrase} ← ${suggestion.app.appName}") },
                  )
                }
              }
            }
          }

          Button(
            onClick = {
              val target = selectedApp ?: return@Button
              onSaveShortcut(phraseInput, target, editingShortcutId)
              phraseInput = ""
              selectedAppPkg = null
              editingShortcutId = null
            },
            enabled = phraseInput.isNotBlank() && selectedApp != null,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("save_shortcut_btn"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (editingShortcutId != null) "تحديث الاختصار" else "حفظ الاختصار الصوتي")
          }
        }
      }
    }

    // 3. Shortcuts List Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "الاختصارات المحفوظة (${shortcuts.size})",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "تطبيقات الجهاز: ${installedApps.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (shortcuts.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Apps,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp),
            )
            Text(
              text = "لا توجد أوامر صوتية محفوظة بعد",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "اكتب كلمة مثل camera أو open WhatsApp واختر التطبيق بجانبها ليتم فتحه فور النطق عبر الزر العائم.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(shortcuts, key = { it.id }) { item ->
        VoiceShortcutCard(
          shortcut = item,
          icon = iconLookup[item.targetPackageName],
          onLaunch = { onLaunchShortcut(item) },
          onEdit = {
            editingShortcutId = item.id
            phraseInput = item.phrase
            selectedAppPkg = item.targetPackageName
          },
          onDelete = { onDeleteShortcut(item.id) },
        )
      }
    }
  }
}

@Composable
private fun PermissionStatusPill(
  label: String,
  granted: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = if (granted) Color.White.copy(alpha = 0.16f) else Color(0x55F59E0B),
    border = BorderStroke(
      1.dp,
      if (granted) GoldBright.copy(alpha = 0.7f) else Color(0xFFFDE047),
    ),
    modifier = Modifier.testTag(tag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
        contentDescription = null,
        tint = if (granted) GoldBright else Color(0xFFFDE047),
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
      )
    }
  }
}

@Composable
private fun VoiceShortcutCard(
  shortcut: VoiceShortcutEntity,
  icon: ImageBitmap?,
  onLaunch: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("shortcut_card_${shortcut.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AppIconAvatar(icon = icon, appName = shortcut.targetAppName, sizeDp = 44)

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
          color = GoldAccent.copy(alpha = 0.15f),
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = "\"${shortcut.phrase}\"",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = shortcut.targetAppName,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${shortcut.targetPackageName} • فُتح ${shortcut.usageCount} مرة",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onLaunch,
          modifier = Modifier.testTag("launch_shortcut_${shortcut.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "تجربة فتح التطبيق",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(
          onClick = onEdit,
          modifier = Modifier.testTag("edit_shortcut_${shortcut.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = "تعديل الاختصار",
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_shortcut_${shortcut.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "حذف الاختصار",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }
  }
}

@Composable
private fun InstalledAppsPickerDialog(
  apps: List<InstalledAppInfo>,
  isLoading: Boolean,
  onRefresh: () -> Unit,
  onSelect: (InstalledAppInfo) -> Unit,
  onDismiss: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  val filtered = remember(apps, searchQuery) {
    val q = searchQuery.trim()
    if (q.isEmpty()) {
      apps
    } else {
      apps.filter {
        it.appName.contains(q, ignoreCase = true) ||
          it.packageName.contains(q, ignoreCase = true)
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .heightIn(min = 340.dp, max = 580.dp)
        .testTag("installed_apps_picker_dialog"),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "اختر التطبيق من الهاتف (${filtered.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Row {
            IconButton(onClick = onRefresh) {
              Icon(Icons.Rounded.Refresh, contentDescription = "تحديث قائمة التطبيقات")
            }
            IconButton(onClick = onDismiss) {
              Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
            }
          }
        }

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          placeholder = { Text("ابحث باسم التطبيق مثل WhatsApp أو Camera...") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .testTag("apps_picker_search_input"),
        )

        HorizontalDivider()

        if (isLoading) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(220.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator()
          }
        } else if (filtered.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "لا توجد تطبيقات مطابقة لبحثك",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f, fill = false),
            contentPadding = PaddingValues(vertical = 6.dp),
          ) {
            items(filtered, key = { it.packageName }) { appInfo ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onSelect(appInfo) }
                  .padding(horizontal = 8.dp, vertical = 10.dp)
                  .testTag("picker_app_${appInfo.packageName}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                AppIconAvatar(icon = appInfo.iconBitmap, appName = appInfo.appName, sizeDp = 40)
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = appInfo.appName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = appInfo.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("إلغاء")
        }
      }
    }
  }
}

@Composable
private fun AppIconAvatar(
  icon: ImageBitmap?,
  appName: String,
  sizeDp: Int,
) {
  if (icon != null) {
    Image(
      bitmap = icon,
      contentDescription = appName,
      modifier = Modifier
        .size(sizeDp.dp)
        .clip(RoundedCornerShape((sizeDp / 4).dp)),
    )
  } else {
    Box(
      modifier = Modifier
        .size(sizeDp.dp)
        .clip(RoundedCornerShape((sizeDp / 4).dp))
        .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Apps,
        contentDescription = appName,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size((sizeDp * 0.6f).dp),
      )
    }
  }
}
