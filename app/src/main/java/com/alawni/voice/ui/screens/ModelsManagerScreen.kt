package com.alawni.voice.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alawni.voice.models.EngineType
import com.alawni.voice.models.ModelDownloadState
import com.alawni.voice.models.SpeechModelSpec
import com.alawni.voice.models.SupportedLanguage
import com.alawni.voice.ui.components.VerifiedChip
import com.alawni.voice.ui.theme.GoldAccent
import com.alawni.voice.utils.FormatUtils

@Composable
fun ModelsManagerScreen(
  models: List<SpeechModelSpec>,
  downloadStates: Map<String, ModelDownloadState>,
  activeModelId: String?,
  defaultModelId: String,
  isOnline: Boolean,
  onDownload: (String) -> Unit,
  onPause: (String) -> Unit,
  onDelete: (String) -> Unit,
  onRedownload: (String) -> Unit,
  onSetDefaultAndActivate: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "إدارة حزم الذكاء الاصطناعي",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "يتم تنزيل النماذج مرة واحدة عبر HTTPS والتحقق من سلامتها بـ SHA-256، ثم تعمل محلياً دون إنترنت.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!isOnline) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "أنت غير متصل بالإنترنت حالياً. يمكنك تفعيل النماذج المثبتة مسبقاً دون إنترنت.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
      }
    }

    items(models, key = { it.id }) { spec ->
      val state = downloadStates[spec.id] ?: ModelDownloadState.NotInstalled
      ModelCatalogCard(
        spec = spec,
        state = state,
        isActive = activeModelId == spec.id,
        isDefault = defaultModelId == spec.id,
        onDownload = { onDownload(spec.id) },
        onPause = { onPause(spec.id) },
        onDelete = { onDelete(spec.id) },
        onRedownload = { onRedownload(spec.id) },
        onSetDefaultAndActivate = { onSetDefaultAndActivate(spec.id) },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelCatalogCard(
  spec: SpeechModelSpec,
  state: ModelDownloadState,
  isActive: Boolean,
  isDefault: Boolean,
  onDownload: () -> Unit,
  onPause: () -> Unit,
  onDelete: () -> Unit,
  onRedownload: () -> Unit,
  onSetDefaultAndActivate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("model_card_${spec.id}"),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isActive) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
      } else {
        MaterialTheme.colorScheme.surface
      },
    ),
    border = BorderStroke(
      width = if (isActive || spec.recommended) 1.5.dp else 1.dp,
      color = when {
        isActive -> MaterialTheme.colorScheme.primary
        spec.recommended -> GoldAccent.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
      },
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = spec.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = spec.englishName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (spec.recommended) {
          Surface(
            color = GoldAccent.copy(alpha = 0.16f),
            shape = RoundedCornerShape(50),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "موصى به",
                style = MaterialTheme.typography.labelMedium,
                color = GoldAccent,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }

      Text(
        text = spec.descriptionAr,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        val langsLabel = spec.supportedLanguages.joinToString(" • ") {
          SupportedLanguage.fromCode(it).displayNameAr
        }
        AssistChip(
          onClick = {},
          label = { Text(langsLabel, style = MaterialTheme.typography.labelMedium) },
        )
        AssistChip(
          onClick = {},
          leadingIcon = {
            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(15.dp))
          },
          label = {
            Text(
              "الحجم: ${FormatUtils.formatBytes(spec.downloadSizeBytes)}",
              style = MaterialTheme.typography.labelMedium,
            )
          },
        )
        AssistChip(
          onClick = {},
          leadingIcon = {
            Icon(Icons.Rounded.Memory, null, modifier = Modifier.size(15.dp))
          },
          label = {
            Text("RAM: ~${spec.estimatedRamMb} MB", style = MaterialTheme.typography.labelMedium)
          },
        )
        AssistChip(
          onClick = {},
          leadingIcon = {
            Icon(Icons.Rounded.Speed, null, modifier = Modifier.size(15.dp))
          },
          label = {
            Text(
              when (spec.resolvedEngineType()) {
                EngineType.ZIPFORMER_ONLINE -> "بث فوري (Zipformer)"
                EngineType.NEMO_TRANSDUCER_VAD -> "NeMo FastConformer / Parakeet TDT"
                EngineType.NEMO_CTC_VAD -> "NVIDIA Parakeet CTC السريع"
                EngineType.OMNILINGUAL_CTC_VAD -> "Omnilingual CTC + VAD"
                EngineType.WHISPER_VAD -> "Whisper + VAD"
              },
              style = MaterialTheme.typography.labelMedium,
            )
          },
        )
      }

      if (!spec.sourceRepo.isNullOrBlank()) {
        Text(
          text = "المستودع: ${spec.sourceRepo}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "الجودة: ${spec.qualityLabelAr}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "السرعة: ${spec.speedLabelAr}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      when (state) {
        is ModelDownloadState.NotInstalled -> {
          Button(
            onClick = onDownload,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("download_btn_${spec.id}"),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("تنزيل الحزمة (${FormatUtils.formatBytes(spec.downloadSizeBytes)})")
          }
        }

        is ModelDownloadState.Downloading -> {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
              progress = { state.progress },
              modifier = Modifier.fillMaxWidth(),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "${state.percent}% • ${FormatUtils.formatBytes(state.downloadedBytes)} / ${FormatUtils.formatBytes(state.totalBytes)}",
                style = MaterialTheme.typography.labelMedium,
              )
              Text(
                text = "المتبقي: ${FormatUtils.formatEta(state.etaSeconds)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Text(
              text = state.statusTextAr,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
              onClick = onPause,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("pause_btn_${spec.id}"),
            ) {
              Icon(Icons.Rounded.Pause, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("إيقاف التنزيل مؤقتاً")
            }
          }
        }

        is ModelDownloadState.Paused -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LinearProgressIndicator(
              progress = { state.progress },
              modifier = Modifier.fillMaxWidth(),
            )
            Text(
              text = "متوقف عند ${state.percent}% (${FormatUtils.formatBytes(state.downloadedBytes)})",
              style = MaterialTheme.typography.labelMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = onDownload,
                modifier = Modifier
                  .weight(1f)
                  .testTag("resume_btn_${spec.id}"),
              ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("استكمال التنزيل")
              }
              OutlinedButton(
                onClick = onDelete,
                modifier = Modifier.testTag("cancel_btn_${spec.id}"),
              ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "إلغاء التنزيل")
              }
            }
          }
        }

        is ModelDownloadState.Verifying -> {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(state.stageAr, style = MaterialTheme.typography.labelLarge)
            }
          }
        }

        is ModelDownloadState.Installed -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              VerifiedChip(
                text = "مكتمل ومفحوص (${FormatUtils.formatBytes(state.totalSizeOnDiskBytes)})",
              )
              if (isActive) {
                Text(
                  text = "قيد التشغيل",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
              } else if (isDefault) {
                Text(
                  text = "الافتراضي",
                  style = MaterialTheme.typography.labelMedium,
                  color = GoldAccent,
                )
              }
            }
            if (state.verifiedSha256.isNotBlank()) {
              Text(
                text = "SHA-256: ${state.verifiedSha256.take(16)}...",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Button(
                onClick = onSetDefaultAndActivate,
                enabled = !isActive,
                modifier = Modifier
                  .weight(1f)
                  .testTag("activate_btn_${spec.id}"),
              ) {
                Icon(
                  imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.CloudDone,
                  contentDescription = null,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isActive) "مُفعّل حالياً" else "تفعيل كافتراضي")
              }
              IconButton(
                onClick = onRedownload,
                modifier = Modifier.testTag("redownload_btn_${spec.id}"),
              ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "إعادة تنزيل النموذج")
              }
              IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_btn_${spec.id}"),
              ) {
                Icon(
                  Icons.Rounded.DeleteOutline,
                  contentDescription = "حذف النموذج",
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }

        is ModelDownloadState.Failed -> {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = state.reasonAr,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.error,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                  .weight(1f)
                  .testTag("retry_btn_${spec.id}"),
              ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (state.canResume) "استكمال وإعادة المحاولة" else "إعادة المحاولة")
              }
              OutlinedButton(onClick = onDelete) {
                Text("حذف")
              }
            }
          }
        }
      }
    }
  }
}
