package com.alawni.voice.keyboard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.alawni.voice.AlawniVoiceApplication
import com.alawni.voice.models.ModelDownloadState
import com.alawni.voice.models.SupportedLanguage
import com.alawni.voice.speech.MicStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Standalone Android InputMethodService keyboard allowing users to dictate offline in Arabic,
 * English, and Indonesian directly inside WhatsApp, Telegram, or any Android app.
 */
class AlawniVoiceImeService : InputMethodService() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private val inputController = ImeInputController()

  private var stateCollectJob: Job? = null
  private var statusLabel: TextView? = null
  private var langButton: Button? = null
  private var micButton: Button? = null

  private val app: AlawniVoiceApplication
    get() = applicationContext as AlawniVoiceApplication

  override fun onCreateInputView(): View {
    val density = resources.displayMetrics.density
    fun dp(value: Int): Int = (value * density).toInt()

    val root = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      setBackgroundColor(Color.parseColor("#F4F8F6"))
      setPadding(dp(12), dp(10), dp(12), dp(12))
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
      )
    }

    // Header bar: Status + Language Switch + Switch Keyboard
    val headerRow = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
      )
    }

    val titleBadge = TextView(this).apply {
      text = "العوني الصوتي • محلي"
      setTextColor(Color.parseColor("#064E38"))
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
      setTypeface(typeface, Typeface.BOLD)
    }

    statusLabel = TextView(this).apply {
      text = "جاهز"
      setTextColor(Color.parseColor("#057A55"))
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      setPadding(dp(10), dp(4), dp(10), dp(4))
      background = GradientDrawable().apply {
        setColor(Color.parseColor("#D1FAE5"))
        cornerRadius = dp(16).toFloat()
      }
    }

    langButton = createPillButton("العربية", bgHex = "#FFFFFF", fgHex = "#064E38", borderHex = "#C99B2B") {
      cycleLanguage()
    }

    val switchImeButton = createPillButton("لوحة أخرى", bgHex = "#E6EFEA", fgHex = "#0F241D") {
      switchKeyboard()
    }

    headerRow.addView(titleBadge)
    headerRow.addView(View(this).apply {
      layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
    })
    headerRow.addView(statusLabel)
    headerRow.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(6), 1) })
    headerRow.addView(langButton)
    headerRow.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(6), 1) })
    headerRow.addView(switchImeButton)

    // Punctuation & Edit Row
    val toolsRow = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      val params = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
      )
      params.topMargin = dp(8)
      layoutParams = params
    }

    val quickTokens = listOf("،", ".", "؟", "!", "↵")
    quickTokens.forEach { token ->
      val insertVal = if (token == "↵") "\n" else token
      val btn = createKeyButton(token, bgHex = "#FFFFFF", fgHex = "#0F241D") {
        inputController.insertText(currentInputConnection, insertVal)
      }
      val lp = LinearLayout.LayoutParams(0, dp(42), 1f).apply {
        marginEnd = dp(6)
      }
      toolsRow.addView(btn, lp)
    }

    val backspaceBtn = createKeyButton("⌫", bgHex = "#FDE8E8", fgHex = "#9B1C1C") {
      inputController.handleBackspace(currentInputConnection)
    }
    toolsRow.addView(backspaceBtn, LinearLayout.LayoutParams(0, dp(42), 1.3f))

    // Main Voice Control Row: Spacebar + Primary Mic Button
    val actionRow = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      val params = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
      )
      params.topMargin = dp(8)
      layoutParams = params
    }

    val spaceBtn = createKeyButton("مسافة", bgHex = "#FFFFFF", fgHex = "#0F241D") {
      inputController.insertText(currentInputConnection, " ")
    }
    actionRow.addView(
      spaceBtn,
      LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginEnd = dp(8) },
    )

    micButton = createKeyButton("🎙 اضغط للإملاء الصوتي", bgHex = "#057A55", fgHex = "#FFFFFF", borderHex = "#C99B2B") {
      toggleDictation()
    }.apply {
      setTypeface(typeface, Typeface.BOLD)
    }
    actionRow.addView(micButton, LinearLayout.LayoutParams(0, dp(50), 2.2f))

    root.addView(headerRow)
    root.addView(toolsRow)
    root.addView(actionRow)

    observeEngineState()
    return root
  }

  override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
    super.onStartInputView(info, restarting)
    inputController.resetSession()
    ensureModelLoadedIfNeeded()
    observeEngineState()
  }

  override fun onFinishInputView(finishingInput: Boolean) {
    stopDictationSafely()
    super.onFinishInputView(finishingInput)
  }

  override fun onFinishInput() {
    stopDictationSafely()
    super.onFinishInput()
  }

  override fun onDestroy() {
    stopDictationSafely()
    stateCollectJob?.cancel()
    serviceScope.cancel()
    super.onDestroy()
  }

  private fun observeEngineState() {
    stateCollectJob?.cancel()
    stateCollectJob = serviceScope.launch {
      launch {
        app.speechEngineManager.micStatus.collect { status ->
          statusLabel?.text = status.labelAr
          micButton?.text = when (status) {
            MicStatus.LISTENING -> "⏹ إيقاف الإملاء"
            MicStatus.PROCESSING -> "⏳ جاري المعالجة..."
            else -> "🎙 اضغط للإملاء الصوتي"
          }
          val bgHex = if (status == MicStatus.LISTENING) "#064E38" else "#057A55"
          (micButton?.background as? GradientDrawable)?.setColor(Color.parseColor(bgHex))
        }
      }
      launch {
        app.speechEngineManager.activeLanguage.collect { lang ->
          langButton?.text = lang.displayNameAr
        }
      }
      launch {
        app.speechEngineManager.transcript.collect { snapshot ->
          if (app.speechEngineManager.micStatus.value == MicStatus.LISTENING ||
            app.speechEngineManager.micStatus.value == MicStatus.PROCESSING
          ) {
            inputController.applyTranscriptSnapshot(currentInputConnection, snapshot)
          }
        }
      }
    }
  }

  private fun ensureModelLoadedIfNeeded() {
    serviceScope.launch {
      if (app.speechEngineManager.activeModel.value != null) return@launch
      app.downloadManager.refreshAllStates()
      val installedIds = app.downloadManager.states.value
        .filterValues { it is ModelDownloadState.Installed }
        .keys
      if (installedIds.isEmpty()) {
        statusLabel?.text = "نزّل نموذجاً أولاً"
        return@launch
      }
      val prefs = app.settingsRepository.settingsFlow.first()
      val lang = SupportedLanguage.fromCode(prefs.selectedLanguageCode)
      val catalog = app.catalogRepository.loadCatalog().models
      val targetId = prefs.defaultModelId.takeIf { it in installedIds }
        ?: catalog.firstOrNull { it.id in installedIds && it.supports(lang.code) }?.id
        ?: installedIds.first()
      val spec = catalog.firstOrNull { it.id == targetId } ?: return@launch
      val effectiveLang = if (spec.supports(lang.code)) lang else SupportedLanguage.fromCode(spec.primaryLanguage)
      app.speechEngineManager.loadModel(targetId, effectiveLang, prefs.cpuThreads)
    }
  }

  private fun toggleDictation() {
    val engine = app.speechEngineManager
    if (engine.micStatus.value == MicStatus.LISTENING) {
      stopDictationSafely()
      return
    }

    val hasMic = ContextCompat.checkSelfPermission(
      this,
      Manifest.permission.RECORD_AUDIO,
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasMic) {
      statusLabel?.text = "اسمح بالميكروفون من التطبيق"
      return
    }

    serviceScope.launch {
      if (engine.activeModel.value == null) {
        ensureModelLoadedIfNeeded()
      }
      if (engine.activeModel.value == null) {
        statusLabel?.text = "لا توجد حزمة صوتية"
        return@launch
      }
      engine.clearTranscript()
      inputController.resetSession()
      engine.startListening()
    }
  }

  private fun cycleLanguage() {
    serviceScope.launch {
      val engine = app.speechEngineManager
      val wasListening = engine.micStatus.value == MicStatus.LISTENING
      if (wasListening) {
        engine.pauseListening()
      }
      val langs = SupportedLanguage.entries
      val nextIndex = (langs.indexOf(engine.activeLanguage.value) + 1) % langs.size
      val nextLang = langs[nextIndex]

      app.downloadManager.refreshAllStates()
      val installedIds = app.downloadManager.states.value
        .filterValues { it is ModelDownloadState.Installed }
        .keys
      val catalog = app.catalogRepository.loadCatalog().models
      val activeId = engine.activeModel.value?.id
      val targetId = if (activeId != null && activeId in installedIds &&
        catalog.firstOrNull { it.id == activeId }?.supports(nextLang.code) == true
      ) {
        activeId
      } else {
        catalog.firstOrNull { it.id in installedIds && it.supports(nextLang.code) }?.id
      }

      if (targetId == null) {
        statusLabel?.text = "لا يوجد نموذج لـ ${nextLang.displayNameAr}"
        return@launch
      }

      val prefs = app.settingsRepository.settingsFlow.first()
      app.settingsRepository.setSelectedLanguage(nextLang.code)
      engine.loadModel(targetId, nextLang, prefs.cpuThreads)
    }
  }

  private fun stopDictationSafely() {
    val engine = app.speechEngineManager
    if (engine.micStatus.value == MicStatus.LISTENING || engine.micStatus.value == MicStatus.PAUSED) {
      serviceScope.launch {
        val result = engine.stopListening()
        inputController.applyTranscriptSnapshot(currentInputConnection, engine.transcript.value)
        if (result != null) {
          val prefs = app.settingsRepository.settingsFlow.first()
          if (prefs.autoSaveHistory) {
            app.transcriptionRepository.saveTranscription(
              text = result.text,
              languageCode = result.languageCode,
              durationMs = result.durationMs,
              modelName = result.modelName,
            )
          }
        }
        engine.clearTranscript()
        inputController.resetSession()
      }
    }
  }

  private fun switchKeyboard() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      val switched = switchToNextInputMethod(false)
      if (!switched) {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
      }
    } else {
      val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
      imm?.showInputMethodPicker()
    }
  }

  private fun createPillButton(
    label: String,
    bgHex: String,
    fgHex: String,
    borderHex: String? = null,
    onClick: () -> Unit,
  ): Button {
    val dp = resources.displayMetrics.density
    return Button(this).apply {
      text = label
      isAllCaps = false
      setTextColor(Color.parseColor(fgHex))
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
      minHeight = (36 * dp).toInt()
      minimumHeight = (36 * dp).toInt()
      setPadding((10 * dp).toInt(), (4 * dp).toInt(), (10 * dp).toInt(), (4 * dp).toInt())
      background = GradientDrawable().apply {
        setColor(Color.parseColor(bgHex))
        cornerRadius = 18 * dp
        if (borderHex != null) {
          setStroke((1 * dp).toInt(), Color.parseColor(borderHex))
        }
      }
      setOnClickListener { onClick() }
    }
  }

  private fun createKeyButton(
    label: String,
    bgHex: String,
    fgHex: String,
    borderHex: String? = null,
    onClick: () -> Unit,
  ): Button {
    val dp = resources.displayMetrics.density
    return Button(this).apply {
      text = label
      isAllCaps = false
      setTextColor(Color.parseColor(fgHex))
      setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
      background = GradientDrawable().apply {
        setColor(Color.parseColor(bgHex))
        cornerRadius = 12 * dp
        if (borderHex != null) {
          setStroke((1.5f * dp).toInt(), Color.parseColor(borderHex))
        }
      }
      setOnClickListener { onClick() }
    }
  }
}
