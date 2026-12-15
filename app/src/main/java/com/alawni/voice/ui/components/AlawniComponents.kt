package com.alawni.voice.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alawni.voice.speech.EngineLoadState
import com.alawni.voice.speech.MicStatus
import com.alawni.voice.ui.theme.EmeraldBright
import com.alawni.voice.ui.theme.EmeraldDeep
import com.alawni.voice.ui.theme.EmeraldPrimary
import com.alawni.voice.ui.theme.GoldAccent
import com.alawni.voice.ui.theme.GoldBright
import com.example.R
import kotlin.math.sin

@Composable
fun AlawniBrandHeader(
  micStatus: MicStatus,
  engineLoadState: EngineLoadState,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = EmeraldDeep,
    tonalElevation = 4.dp,
  ) {
    Box {
      Image(
        painter = painterResource(id = R.drawable.img_alawni_hero_banner_1797234019353),
        contentDescription = null,
        modifier = Modifier.matchParentSize(),
        contentScale = ContentScale.Crop,
        alpha = 0.28f,
      )
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(id = R.drawable.ic_alawni_foreground_clean),
              contentDescription = "شعار العوني للإملاء الصوتي",
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, GoldAccent.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
              contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "ALAWNI VOICE",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = GoldBright,
              )
              Text(
                text = "العوني للإملاء الصوتي",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
              )
            }
          }

          EngineStatusBadge(micStatus = micStatus, engineLoadState = engineLoadState)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier
            .testTag("offline_indicator_badge")
            .background(
              color = Color.White.copy(alpha = 0.14f),
              shape = RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = GoldBright,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = stringResource(R.string.offline_badge),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
          )
        }
      }
    }
  }
}

@Composable
fun EngineStatusBadge(
  micStatus: MicStatus,
  engineLoadState: EngineLoadState,
  modifier: Modifier = Modifier,
) {
  val label = when {
    engineLoadState == EngineLoadState.LOADING -> "جاري تحميل المحرك..."
    engineLoadState == EngineLoadState.UNLOADED -> "بانتظار حزمة الصوت"
    engineLoadState == EngineLoadState.ERROR -> "خطأ في المحرك"
    else -> micStatus.labelAr
  }
  val dotColor by animateColorAsState(
    targetValue = when {
      engineLoadState == EngineLoadState.ERROR || micStatus == MicStatus.ERROR -> Color(0xFFFF6B6B)
      engineLoadState != EngineLoadState.READY -> GoldBright
      micStatus == MicStatus.LISTENING -> EmeraldBright
      micStatus == MicStatus.PROCESSING -> GoldBright
      else -> Color(0xFF6EE7B7)
    },
    label = "statusDotColor",
  )

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .testTag("engine_status_badge")
      .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(50))
      .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
      .padding(horizontal = 10.dp, vertical = 5.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(dotColor),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = Color.White,
    )
  }
}

@Composable
fun AudioLevelWaveform(
  audioLevel: Float,
  isListening: Boolean,
  modifier: Modifier = Modifier,
) {
  val smoothLevel by animateFloatAsState(
    targetValue = if (isListening) audioLevel.coerceIn(0.08f, 1f) else 0.05f,
    animationSpec = spring(dampingRatio = 0.7f),
    label = "waveformLevel",
  )
  val infiniteTransition = rememberInfiniteTransition(label = "wavePhase")
  val phase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 6.283f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "phase",
  )

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(42.dp),
  ) {
    val barCount = 28
    val spacing = size.width / (barCount * 2f - 1f)
    val barWidth = spacing
    val midY = size.height / 2f

    for (i in 0 until barCount) {
      val centerDist = kotlin.math.abs(i - barCount / 2f) / (barCount / 2f)
      val envelope = 1f - (centerDist * 0.65f)
      val waveFactor = if (isListening) {
        0.45f + 0.55f * kotlin.math.abs(sin(phase + i * 0.45f))
      } else {
        0.25f
      }
      val barHeight = (size.height * smoothLevel * envelope * waveFactor).coerceIn(6f, size.height)
      val x = i * (barWidth + spacing)
      val color = if (isListening && i % 4 == 0) GoldAccent else EmeraldPrimary
      drawRoundRect(
        color = color.copy(alpha = if (isListening) 0.9f else 0.3f),
        topLeft = Offset(x, midY - barHeight / 2f),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
      )
    }
  }
}

@Composable
fun PulsingMicButton(
  micStatus: MicStatus,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isListening = micStatus == MicStatus.LISTENING
  val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = if (isListening) 1.18f else 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(900),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulseScale",
  )

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier.size(96.dp),
  ) {
    if (isListening) {
      Box(
        modifier = Modifier
          .size(88.dp)
          .scale(pulseScale)
          .clip(CircleShape)
          .background(EmeraldBright.copy(alpha = 0.22f)),
      )
    }
    Surface(
      onClick = onClick,
      enabled = enabled,
      shape = CircleShape,
      shadowElevation = if (isListening) 10.dp else 5.dp,
      color = Color.Transparent,
      modifier = Modifier
        .size(76.dp)
        .testTag("main_mic_button"),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.background(
          brush = if (isListening) {
            Brush.linearGradient(listOf(EmeraldBright, EmeraldPrimary))
          } else {
            Brush.linearGradient(listOf(EmeraldPrimary, EmeraldDeep))
          },
          shape = CircleShape,
        ).border(
          width = 2.dp,
          color = if (isListening) GoldBright else GoldAccent.copy(alpha = 0.7f),
          shape = CircleShape,
        ),
      ) {
        Icon(
          imageVector = when (micStatus) {
            MicStatus.LISTENING -> Icons.Rounded.Pause
            MicStatus.PROCESSING -> Icons.Rounded.GraphicEq
            else -> Icons.Rounded.Mic
          },
          contentDescription = if (isListening) "إيقاف مؤقت للتسجيل" else "بدء الإملاء الصوتي",
          tint = Color.White,
          modifier = Modifier.size(34.dp),
        )
      }
    }
  }
}

@Composable
fun VerifiedChip(text: String, modifier: Modifier = Modifier) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50))
      .padding(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.CheckCircle,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(14.dp),
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }
}
