package com.alawni.voice.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alawni.voice.models.SpeechModelSpec
import com.alawni.voice.models.SupportedLanguage
import com.alawni.voice.speech.EngineLoadState
import com.alawni.voice.speech.MicStatus
import com.alawni.voice.speech.TranscriptSnapshot
import com.alawni.voice.ui.components.AlawniBrandHeader
import com.alawni.voice.ui.components.AudioLevelWaveform
import com.alawni.voice.ui.components.PulsingMicButton
import com.alawni.voice.ui.theme.GoldAccent

@Composable
fun HomeDictationScreen(
  micStatus: MicStatus,
  engineLoadState: EngineLoadState,
  activeModel: SpeechModelSpec?,
  activeLanguage: SupportedLanguage,
  transcript: TranscriptSnapshot,
  audioLevel: Float,
  engineError: String?,
  hasInstalledModel: Boolean,
  onSelectLanguage: (SupportedLanguage) -> Unit,
  onMicToggle: () -> Unit,
  onStopAndSave: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onClear: () -> Unit,
  onManualTextChange: (String) -> Unit,
  onOpenModels: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AlawniBrandHeader(
      micStatus = micStatus,
      engineLoadState = engineLoadState,
    )

    // Language & active model selector bar
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Translate,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "اللغة الحالية: ${activeLanguage.displayNameAr}",
              style = MaterialTheme.typography.labelLarge,
            )
          }

          Surface(
            onClick = onOpenModels,
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.testTag("active_model_chip"),
          ) {
            Text(
              text = activeModel?.name ?: "اختر نموذجاً",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SupportedLanguage.entries.forEach { lang ->
            val selected = activeLanguage == lang
            FilterChip(
              selected = selected,
              onClick = { onSelectLanguage(lang) },
              label = {
                Text(
                  text = lang.displayNameAr,
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("lang_chip_${lang.code}"),
            )
          }
        }
      }
    }

    if (!hasInstalledModel) {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "لم يتم تنزيل أي حزمة صوتية بعد",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "لتفعيل الإملاء الصوتي المباشر دون إنترنت، قم بتنزيل حزمة Whisper أو Zipformer من إدارة الحزم.",
            style = MaterialTheme.typography.bodyMedium,
          )
          Button(
            onClick = onOpenModels,
            modifier = Modifier.testTag("home_go_to_models_btn"),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("تنزيل حزمة التعرف على الصوت")
          }
        }
      }
    }

    if (!engineError.isNullOrBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = engineError,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    // Live Transcription Canvas (committed text + real-time partial highlight)
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(
        width = if (micStatus == MicStatus.LISTENING) 1.5.dp else 1.dp,
        color = if (micStatus == MicStatus.LISTENING) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        },
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "مساحة النص المباشر",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (transcript.partialText.isNotBlank()) {
            Text(
              text = "كتابة حيّة...",
              style = MaterialTheme.typography.labelMedium,
              color = GoldAccent,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .verticalScroll(scrollState),
        ) {
          val isListening = micStatus == MicStatus.LISTENING
          if (transcript.fullText.isBlank()) {
            Text(
              text = if (isListening) {
                "تحدث الآن... ستظهر الكلمات مباشرة أثناء حديثك"
              } else {
                "اضغط على زر الميكروفون وابدأ التحدث بالعربية أو الإنجليزية أو الإندونيسية"
              },
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            )
          } else if (isListening || transcript.partialText.isNotBlank()) {
            val annotated = buildAnnotatedString {
              if (transcript.committedText.isNotBlank()) {
                withStyle(
                  SpanStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Normal,
                  )
                ) {
                  append(transcript.committedText)
                }
              }
              if (transcript.partialText.isNotBlank()) {
                if (transcript.committedText.isNotBlank()) append(" ")
                withStyle(
                  SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    background = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                  )
                ) {
                  append(transcript.partialText)
                }
              }
            }
            Text(
              text = annotated,
              style = MaterialTheme.typography.bodyLarge.copy(fontSize = 19.sp, lineHeight = 32.sp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("live_transcript_text"),
            )
          } else {
            // Editable when paused/stopped so the user can refine punctuation or wording
            BasicTextField(
              value = transcript.committedText,
              onValueChange = onManualTextChange,
              textStyle = TextStyle(
                fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                fontSize = 19.sp,
                lineHeight = 32.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = if (activeLanguage.isRtl) TextAlign.Start else TextAlign.Left,
              ),
              cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
              modifier = Modifier
                .fillMaxSize()
                .testTag("editable_transcript_field"),
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AudioLevelWaveform(
          audioLevel = audioLevel,
          isListening = micStatus == MicStatus.LISTENING,
        )
      }
    }

    // Bottom Control Deck: Copy / Share / Clear + Big Mic + Stop
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalIconButton(
          onClick = onCopy,
          enabled = transcript.fullText.isNotBlank(),
          modifier = Modifier
            .size(48.dp)
            .testTag("copy_transcript_btn"),
        ) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ النص")
        }
        FilledTonalIconButton(
          onClick = onShare,
          enabled = transcript.fullText.isNotBlank(),
          modifier = Modifier
            .size(48.dp)
            .testTag("share_transcript_btn"),
        ) {
          Icon(Icons.Rounded.Share, contentDescription = "مشاركة النص")
        }
        FilledTonalIconButton(
          onClick = onClear,
          enabled = transcript.fullText.isNotBlank(),
          modifier = Modifier
            .size(48.dp)
            .testTag("clear_transcript_btn"),
        ) {
          Icon(Icons.Rounded.Clear, contentDescription = "مسح النص")
        }
      }

      PulsingMicButton(
        micStatus = micStatus,
        enabled = hasInstalledModel && engineLoadState != EngineLoadState.LOADING,
        onClick = onMicToggle,
      )

      OutlinedButton(
        onClick = onStopAndSave,
        enabled = micStatus == MicStatus.LISTENING || micStatus == MicStatus.PAUSED || transcript.fullText.isNotBlank(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier
          .height(48.dp)
          .testTag("stop_save_btn"),
      ) {
        Icon(Icons.Rounded.Stop, contentDescription = null)
        Spacer(modifier = Modifier.width(4.dp))
        Text("إيقاف")
      }
    }
  }
}
