package com.alawni.voice.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.alawni.voice.models.ModelDownloadState
import com.alawni.voice.models.SpeechModelSpec
import com.alawni.voice.models.SupportedLanguage
import com.alawni.voice.speech.EngineLoadState
import com.alawni.voice.speech.MicStatus
import com.alawni.voice.speech.TranscriptSnapshot
import com.alawni.voice.ui.screens.HomeDictationScreen
import com.alawni.voice.ui.screens.OnboardingScreen
import com.alawni.voice.ui.theme.AlawniTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import androidx.compose.ui.test.performClick
import com.alawni.voice.database.VoiceShortcutEntity
import com.alawni.voice.shortcuts.InstalledAppInfo
import com.alawni.voice.ui.screens.VoiceShortcutsScreen

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h780dp")
class AlawniUiRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val sampleModel = SpeechModelSpec(
    id = "whisper-base-multilingual",
    name = "Whisper Base (متعدد اللغات - موصى به)",
    englishName = "Whisper Base Multilingual (INT8)",
    engineType = "WHISPER_VAD",
    supportedLanguages = listOf("ar", "en", "id"),
    primaryLanguage = "ar",
    downloadUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-whisper-base.tar.bz2",
    archiveFileName = "sherpa-onnx-whisper-base.tar.bz2",
    extractedDirName = "sherpa-onnx-whisper-base",
    downloadSizeBytes = 218_103_808L,
    estimatedRamMb = 360,
    qualityRating = 4,
    speedRating = 4,
    qualityLabelAr = "دقة ممتازة",
    speedLabelAr = "متوازن",
    descriptionAr = "يدعم العربية والإنجليزية والإندونيسية",
    recommended = true,
  )

  @Test
  fun `onboarding screen displays Arabic welcome text and download button`() {
    composeTestRule.setContent {
      AlawniTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 752.dp)) {
          OnboardingScreen(
            models = listOf(sampleModel),
            downloadStates = mapOf(sampleModel.id to ModelDownloadState.NotInstalled),
            hasInstalledModel = false,
            onDownload = {},
            onPause = {},
            onDelete = {},
            onRedownload = {},
            onActivateAndProceed = {},
            onContinueToApp = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("مرحباً بك في العوني للإملاء الصوتي").assertIsDisplayed()
    composeTestRule.onNodeWithText("اختر حزمة التعرف على الصوت التي تريد تنزيلها").assertIsDisplayed()
    composeTestRule.onNodeWithTag("download_btn_${sampleModel.id}").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `home screen renders offline badge, language chips, and live transcript`() {
    composeTestRule.setContent {
      AlawniTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 752.dp)) {
          HomeDictationScreen(
            micStatus = MicStatus.LISTENING,
            engineLoadState = EngineLoadState.READY,
            activeModel = sampleModel,
            activeLanguage = SupportedLanguage.ARABIC,
            transcript = TranscriptSnapshot(committedText = "السلام عليكم", partialText = "كيف حالك"),
            audioLevel = 0.6f,
            engineError = null,
            hasInstalledModel = true,
            onSelectLanguage = {},
            onMicToggle = {},
            onStopAndSave = {},
            onCopy = {},
            onShare = {},
            onClear = {},
            onManualTextChange = {},
            onOpenModels = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_indicator_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("lang_chip_ar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("lang_chip_en").assertIsDisplayed()
    composeTestRule.onNodeWithTag("lang_chip_id").assertIsDisplayed()
    composeTestRule.onNodeWithTag("main_mic_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("live_transcript_text").assertIsDisplayed()
  }

  @Test
  fun `voice shortcuts screen shows eco mode toggle, app manager picker, and saves shortcut`() {
    val installedApps = listOf(
      InstalledAppInfo(packageName = "com.android.camera", appName = "Camera"),
      InstalledAppInfo(packageName = "com.whatsapp", appName = "WhatsApp"),
    )
    var savedPhrase: String? = null
    var savedPkg: String? = null
    var ecoToggleState: Boolean? = null

    composeTestRule.setContent {
      AlawniTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 752.dp)) {
          VoiceShortcutsScreen(
            shortcuts = listOf(
              VoiceShortcutEntity(
                id = 1L,
                phrase = "camera",
                targetPackageName = "com.android.camera",
                targetAppName = "Camera",
                createdAtMillis = 1000L,
              )
            ),
            installedApps = installedApps,
            quickSuggestions = emptyList(),
            isLoadingApps = false,
            isFloatingRunning = false,
            hasMicPermission = true,
            hasOverlayPermission = false,
            hasNotificationPermission = true,
            hasEnglishModel = true,
            ecoAutoRelease = true,
            onSetEcoAutoRelease = { ecoToggleState = it },
            onRequestAllPermissionsAndStart = {},
            onStopFloating = {},
            onRequestMicPermission = {},
            onRequestOverlayPermission = {},
            onRequestNotificationPermission = {},
            onOpenModels = {},
            onRefreshApps = {},
            onSaveShortcut = { phrase, app, _ ->
              savedPhrase = phrase
              savedPkg = app.packageName
            },
            onLaunchShortcut = {},
            onDeleteShortcut = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("perm_mic_pill").assertIsDisplayed()
    composeTestRule.onNodeWithTag("perm_overlay_pill").assertIsDisplayed()
    composeTestRule.onNodeWithTag("eco_mode_panel").assertIsDisplayed()
    composeTestRule.onNodeWithTag("eco_auto_release_switch").performClick()
    composeTestRule.waitForIdle()
    org.junit.Assert.assertEquals(false, ecoToggleState)

    composeTestRule.onNodeWithTag("toggle_floating_orb_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("shortcut_phrase_input").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("pick_installed_app_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("installed_apps_picker_dialog").assertIsDisplayed()
    composeTestRule.onNodeWithTag("picker_app_com.whatsapp").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("save_shortcut_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    org.junit.Assert.assertEquals("open WhatsApp", savedPhrase)
    org.junit.Assert.assertEquals("com.whatsapp", savedPkg)
  }

  @Test
  fun `backend output sanitizer strips language control tags and SentencePiece spacing`() {
    val cleaned = com.alawni.voice.speech.SherpaRecognizerBackend.sanitizeDecodedText(
      "<AR> ▁السلام▁عليكم  ورحمة الله <sos/eos>",
    )
    org.junit.Assert.assertEquals("السلام عليكم ورحمة الله", cleaned)
  }
}
