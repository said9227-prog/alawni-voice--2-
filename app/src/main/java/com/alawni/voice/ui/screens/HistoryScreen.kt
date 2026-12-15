package com.alawni.voice.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alawni.voice.database.TranscriptionEntity
import com.alawni.voice.models.SupportedLanguage
import com.alawni.voice.utils.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
  items: List<TranscriptionEntity>,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  onCopyItem: (String) -> Unit,
  onShareItem: (String) -> Unit,
  onDeleteItem: (Long) -> Unit,
  onDeleteAll: () -> Unit,
  onExportTxt: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showClearDialog by remember { mutableStateOf(false) }
  val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US) }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = { Text("حذف جميع السجلات") },
      text = { Text("هل أنت متأكد من رغبتك في حذف كافة النصوص المحفوظة محلياً؟ لا يمكن التراجع عن هذا الإجراء.") },
      confirmButton = {
        TextButton(
          onClick = {
            showClearDialog = false
            onDeleteAll()
          },
        ) {
          Text("حذف الكل", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDialog = false }) {
          Text("إلغاء")
        }
      },
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "سجل النصوص",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = onExportTxt,
          enabled = items.isNotEmpty(),
          modifier = Modifier.testTag("export_txt_btn"),
        ) {
          Icon(Icons.Rounded.Download, contentDescription = null)
          Spacer(modifier = Modifier.width(4.dp))
          Text("TXT")
        }
        IconButton(
          onClick = { showClearDialog = true },
          enabled = items.isNotEmpty(),
          modifier = Modifier.testTag("delete_all_history_btn"),
        ) {
          Icon(
            Icons.Rounded.DeleteSweep,
            contentDescription = "حذف جميع السجلات",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchQueryChange,
      placeholder = { Text("ابحث في سجل النصوص...") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("history_search_input"),
    )

    if (items.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = Icons.Rounded.History,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
          modifier = Modifier.padding(bottom = 10.dp),
        )
        Text(
          text = if (searchQuery.isBlank()) "لا توجد نصوص محفوظة بعد" else "لا توجد نتائج مطابقة للبحث",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items, key = { it.id }) { entity ->
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("history_item_${entity.id}"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer,
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = SupportedLanguage.fromCode(entity.languageCode).displayNameAr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
                Text(
                  text = "${dateFormat.format(Date(entity.createdAt))} • ${FormatUtils.formatDuration(entity.durationMs)}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Text(
                text = entity.text,
                style = MaterialTheme.typography.bodyLarge,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = entity.modelName,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row {
                  IconButton(onClick = { onCopyItem(entity.text) }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ")
                  }
                  IconButton(onClick = { onShareItem(entity.text) }) {
                    Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                  }
                  IconButton(onClick = { onDeleteItem(entity.id) }) {
                    Icon(
                      Icons.Rounded.DeleteOutline,
                      contentDescription = "حذف",
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
