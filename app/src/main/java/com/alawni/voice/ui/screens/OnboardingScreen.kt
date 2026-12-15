package com.alawni.voice.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alawni.voice.models.ModelDownloadState
import com.alawni.voice.models.SpeechModelSpec
import com.alawni.voice.ui.theme.EmeraldDeep
import com.alawni.voice.ui.theme.GoldBright
import com.example.R

@Composable
fun OnboardingScreen(
  models: List<SpeechModelSpec>,
  downloadStates: Map<String, ModelDownloadState>,
  hasInstalledModel: Boolean,
  onDownload: (String) -> Unit,
  onPause: (String) -> Unit,
  onDelete: (String) -> Unit,
  onRedownload: (String) -> Unit,
  onActivateAndProceed: (String) -> Unit,
  onContinueToApp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = EmeraldDeep,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box {
          Image(
            painter = painterResource(id = R.drawable.img_alawni_hero_banner_1797234019353),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.32f,
          )
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Image(
                painter = painterResource(id = R.drawable.ic_alawni_foreground_clean),
                contentDescription = "شعار العوني",
                modifier = Modifier
                  .size(54.dp)
                  .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "ALAWNI VOICE",
                  style = MaterialTheme.typography.titleMedium,
                  color = GoldBright,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = stringResource(R.string.offline_badge),
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White.copy(alpha = 0.88f),
                )
              }
            }

            Text(
              text = stringResource(R.string.welcome_title),
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.testTag("welcome_title_text"),
            )
            Text(
              text = stringResource(R.string.welcome_subtitle),
              style = MaterialTheme.typography.bodyLarge,
              color = Color.White.copy(alpha = 0.92f),
              modifier = Modifier.testTag("welcome_subtitle_text"),
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "التطبيق خفيف الوزن ويتم تنزيل النماذج بعد التثبيت لضمان الخصوصية الكاملة.",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }
        }
      }
    }

    if (hasInstalledModel) {
      item {
        Button(
          onClick = onContinueToApp,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("onboarding_continue_btn"),
          shape = RoundedCornerShape(16.dp),
        ) {
          Text("ابدأ الإملاء الصوتي الآن", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.width(8.dp))
          Icon(Icons.Rounded.ArrowBack, contentDescription = null)
        }
      }
    }

    items(models, key = { it.id }) { spec ->
      val state = downloadStates[spec.id] ?: ModelDownloadState.NotInstalled
      ModelCatalogCard(
        spec = spec,
        state = state,
        isActive = false,
        isDefault = false,
        onDownload = { onDownload(spec.id) },
        onPause = { onPause(spec.id) },
        onDelete = { onDelete(spec.id) },
        onRedownload = { onRedownload(spec.id) },
        onSetDefaultAndActivate = { onActivateAndProceed(spec.id) },
      )
    }

    item {
      OutlinedButton(
        onClick = onContinueToApp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("onboarding_skip_btn"),
      ) {
        Text("الدخول إلى التطبيق وتنزيل الحزم لاحقاً")
      }
    }
  }
}
