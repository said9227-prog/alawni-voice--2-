package com.alawni.voice.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alawni.voice.settings.AppSettings

@Composable
fun SettingsScreen(
  settings: AppSettings,
  onSetCpuThreads: (Int) -> Unit,
  onSetAutoSaveHistory: (Boolean) -> Unit,
  onSetUseForegroundService: (Boolean) -> Unit,
  onSetKeepScreenOn: (Boolean) -> Unit,
  onSetEcoFloatingAutoRelease: (Boolean) -> Unit = {},
  onWipeAllLocalData: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val imm = remember(context) {
    context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
  }
  val isImeEnabled = remember(imm) {
    imm?.enabledInputMethodList?.any {
      it.packageName == context.packageName
    } ?: false
  }
  var showWipeDialog by remember { mutableStateOf(false) }

  if (showWipeDialog) {
    AlertDialog(
      onDismissRequest = { showWipeDialog = false },
      title = { Text("حذف جميع البيانات المحلية") },
      text = {
        Text("سيتم حذف جميع نماذج الذكاء الاصطناعي المثبتة وسجل النصوص وإعدادات التطبيق بالكامل.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showWipeDialog = false
            onWipeAllLocalData()
          },
        ) {
          Text("تأكيد الحذف", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showWipeDialog = false }) { Text("إلغاء") }
      },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text(
        text = "الإعدادات والخصوصية",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
    }

    // Standalone Voice Keyboard IME Card
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Keyboard,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "لوحة مفاتيح العوني الصوتية (IME)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "استخدم الإملاء الصوتي المحلي مباشرة داخل واتساب وتيليجرام وجميع التطبيقات عبر InputMethodService.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = if (isImeEnabled) "الحالة: مُفعّلة في إعدادات النظام" else "الحالة: غير مُفعّلة بعد في إعدادات لوحة المفاتيح",
            style = MaterialTheme.typography.labelLarge,
            color = if (isImeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(intent) }
              },
              modifier = Modifier
                .weight(1f)
                .testTag("open_ime_settings_btn"),
            ) {
              Text("تفعيل لوحة المفاتيح")
            }
            OutlinedButton(
              onClick = { imm?.showInputMethodPicker() },
              modifier = Modifier
                .weight(1f)
                .testTag("pick_ime_btn"),
            ) {
              Text("اختيار اللوحة")
            }
          }
        }
      }
    }

    // Performance & CPU Tuning Card
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "الأداء والمعالج (CPU / MT6765)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "عدد خيوط المعالج لـ Sherpa-ONNX (الافتراضي 2 لتوازن الحرارة والبطارية):",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 2, 3, 4).forEach { count ->
              FilterChip(
                selected = settings.cpuThreads == count,
                onClick = { onSetCpuThreads(count) },
                label = { Text("$count خيوط") },
                modifier = Modifier.weight(1f),
              )
            }
          }

          SettingToggleRow(
            title = "حفظ النصوص تلقائياً في السجل",
            subtitle = "تخزين النص والمدة في قاعدة بيانات Room المحلية",
            checked = settings.autoSaveHistory,
            onCheckedChange = onSetAutoSaveHistory,
          )
          SettingToggleRow(
            title = "خدمة الخلفية للتسجيل المستمر",
            subtitle = "تشغيل Foreground Service لاستقرار الميكروفون",
            checked = settings.useForegroundService,
            onCheckedChange = onSetUseForegroundService,
          )
          SettingToggleRow(
            title = "إبقاء الشاشة مضاءة أثناء الإملاء",
            subtitle = "منع انطفاء الشاشة في الجلسات الطويلة",
            checked = settings.keepScreenOn,
            onCheckedChange = onSetKeepScreenOn,
          )
          SettingToggleRow(
            title = "توفير الرام والبطارية للزر العائم",
            subtitle = "تفريغ النموذج الصوتي من الذاكرة فور تنفيذ الأمر العائم أو مغادرة التطبيق",
            checked = settings.ecoFloatingAutoRelease,
            onCheckedChange = onSetEcoFloatingAutoRelease,
          )
        }
      }
    }

    // Security & Privacy Card
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Security,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "الأمان والخصوصية",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "• تتم معالجة الصوت محلياً عبر ONNX Runtime دون اتصال بالإنترنت.\n• لا يتم إرسال التسجيلات أو النصوص إلى أي خادم خارجي.\n• لا يتم حفظ الملفات الصوتية الخام افتراضياً.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = { showWipeDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("wipe_all_data_btn"),
          ) {
            Icon(Icons.Rounded.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("حذف جميع البيانات والنماذج المحلية")
          }
        }
      }
    }
  }
}

@Composable
private fun SettingToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
