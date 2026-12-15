package com.alawni.voice.shortcuts

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.text.Collator
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledAppInfo(
  val packageName: String,
  val appName: String,
  val iconBitmap: ImageBitmap? = null,
)

data class SuggestedShortcut(
  val phrase: String,
  val app: InstalledAppInfo,
)

class InstalledAppsRepository(private val context: Context) {

  private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

  @Volatile
  private var cachedApps: List<InstalledAppInfo>? = null

  suspend fun getInstalledLaunchableApps(forceRefresh: Boolean = false): List<InstalledAppInfo> =
    withContext(Dispatchers.IO) {
      if (!forceRefresh) {
        cachedApps?.let { return@withContext it }
      }

      val pm = context.packageManager
      val mainIntent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
      }

      val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
      } else {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(mainIntent, 0)
      }

      val ownPkg = context.packageName
      val byPackage = LinkedHashMap<String, InstalledAppInfo>()
      for (info in resolveInfos) {
        val activityInfo = info.activityInfo ?: continue
        val pkg = activityInfo.packageName ?: continue
        if (pkg == ownPkg || byPackage.containsKey(pkg)) continue

        val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: pkg
        val icon = iconCache[pkg] ?: runCatching {
          drawableToImageBitmap(info.loadIcon(pm), sizePx = 96)
        }.getOrNull()?.also { iconCache[pkg] = it }

        byPackage[pkg] = InstalledAppInfo(
          packageName = pkg,
          appName = label,
          iconBitmap = icon,
        )
      }

      val collator = Collator.getInstance(Locale.getDefault())
      val sorted = byPackage.values.sortedWith { a, b -> collator.compare(a.appName, b.appName) }
      cachedApps = sorted
      sorted
    }

  fun getAppIcon(packageName: String): ImageBitmap? {
    iconCache[packageName]?.let { return it }
    val pm = context.packageManager
    val icon = runCatching {
      val drawable = pm.getApplicationIcon(packageName)
      drawableToImageBitmap(drawable, sizePx = 96)
    }.getOrNull()
    if (icon != null) {
      iconCache[packageName] = icon
    }
    return icon
  }

  fun launchApp(packageName: String): Boolean {
    val pm = context.packageManager
    val launchIntent = pm.getLaunchIntentForPackage(packageName) ?: return false
    launchIntent.addFlags(
      Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
    )
    return runCatching {
      context.startActivity(launchIntent)
      true
    }.getOrDefault(false)
  }

  fun forceStopPackage(packageName: String): Boolean {
    return runCatching {
      val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
      am?.killBackgroundProcesses(packageName)
      true
    }.getOrDefault(false)
  }

  fun buildQuickSuggestions(apps: List<InstalledAppInfo>): List<SuggestedShortcut> {
    if (apps.isEmpty()) return emptyList()
    val candidates = listOf(
      "camera" to listOf("camera", "cam", "opencamera", "كاميرا", "الكاميرا"),
      "open WhatsApp" to listOf("whatsapp", "واتساب"),
      "open Settings" to listOf("settings", "الإعدادات", "الاعدادات"),
      "open Chrome" to listOf("chrome", "browser", "كروم"),
      "open YouTube" to listOf("youtube", "يوتيوب"),
      "open Maps" to listOf("maps", "خرائط"),
    )
    val results = mutableListOf<SuggestedShortcut>()
    for ((phrase, keywords) in candidates) {
      val matchedApp = apps.firstOrNull { app ->
        val lowerName = app.appName.lowercase(Locale.ROOT)
        val lowerPkg = app.packageName.lowercase(Locale.ROOT)
        keywords.any { kw -> lowerName.contains(kw) || lowerPkg.contains(kw) }
      }
      if (matchedApp != null && results.none { it.app.packageName == matchedApp.packageName }) {
        results += SuggestedShortcut(phrase = phrase, app = matchedApp)
      }
    }
    return results.take(4)
  }

  private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
      val bmp = drawable.bitmap
      if (bmp.width <= sizePx && bmp.height <= sizePx) {
        return bmp.asImageBitmap()
      }
      val scaled = Bitmap.createScaledBitmap(bmp, sizePx, sizePx, true)
      return scaled.asImageBitmap()
    }
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap.asImageBitmap()
  }
}
