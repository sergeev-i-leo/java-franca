package franca.java

import franca.java.ui.Device
import franca.java.ui.Painter
import org.jetbrains.skia.Font
import org.jetbrains.skia.Typeface
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities

open class SkiaDevice() : Device() {

  lateinit var skiaPanel: SkiaPanel
  private var scheduler: ScheduledExecutorService? = null
  private var lastTickTime = 0L

  override fun getTime(): Long {
    return System.nanoTime() / 1000000
  }

  override fun getWidth(): Int {
    return skiaPanel.skiaLayer.width * Painter.PRECISION;
  }

  override fun getHeight(): Int {
    return skiaPanel.skiaLayer.height * Painter.PRECISION;
  }

  override fun startPainting() {
    if (scheduler != null) {
      return
    }

    scheduler = Executors.newSingleThreadScheduledExecutor()
    scheduler?.scheduleAtFixedRate({
      val tickTime = time
      if (tickTime - lastTickTime < 16) {
        return@scheduleAtFixedRate
      }
      lastTickTime = tickTime

      if (needsPainting()) {
        SwingUtilities.invokeLater { skiaPanel.skiaLayer.needRedraw() }
      }

      if (!needsNextPainting()) {
        scheduler?.shutdown()
        scheduler = null
      }
    }, 0, 2, TimeUnit.MILLISECONDS)
  }

  open fun resolveColor(color: Int?, currentOpacity: Int): Int {
    var resolvedColor = color
    if (resolvedColor == null) {
      resolvedColor = PRIMARY_TEXT_COLOR
    }
    when (resolvedColor) {
      PRIMARY_BACKGROUND_COLOR -> {
        resolvedColor = 0xFFFFFF
      }
      SECONDARY_BACKGROUND_COLOR -> {
        resolvedColor = 0xFFFFFF
      }
      TERTIARY_BACKGROUND_COLOR -> {
        resolvedColor = 0xFFFFFF
      }
      PRIMARY_TEXT_COLOR -> {
        resolvedColor = 0
      }
      SECONDARY_TEXT_COLOR -> {
        resolvedColor = 0
      }
      TERTIARY_TEXT_COLOR -> {
        resolvedColor = 0
      }
    }
    val colorAlpha = (resolvedColor ushr 24) and 0xFF
    val finalAlpha = (colorAlpha * currentOpacity) / 255
    return (finalAlpha shl 24) or (resolvedColor and 0x00FFFFFF)
  }

  open fun resolveFont(fontName: String?, bold: Boolean?, italic: Boolean?, zoomPercentage: Int): Font {
    if (zoomPercentage == 0) {
      return Font(Typeface.makeDefault(), 18f * Painter.PRECISION)
    }
    if (zoomPercentage == 100) {
      return Font(Typeface.makeDefault(), 18f)
    }
    return Font(Typeface.makeDefault(), 18f * zoomPercentage / 100)
  }
}
