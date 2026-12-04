package franca.java

import franca.java.ui.Device
import franca.java.ui.Painter
import java.awt.Font
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities

open class Graphics2DDevice() : Device() {

  lateinit var graphics2DPanel: Graphics2DPanel
  private var scheduledExecutorService: ScheduledExecutorService? = null
  private var lastTickTime = 0L

  override fun getTime(): Long {
    return System.nanoTime() / 1000000
  }

  override fun getWidth(): Int {
    return graphics2DPanel.width * Painter.PRECISION;
  }

  override fun getHeight(): Int {
    return graphics2DPanel.height * Painter.PRECISION;
  }

  override fun startPainting() {
    if (scheduledExecutorService != null) {
      return
    }
    scheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
    scheduledExecutorService?.scheduleAtFixedRate({ tick() }, 0, 2, TimeUnit.MILLISECONDS)
  }

  private fun tick() {
    val tickTime = time
    if (tickTime - lastTickTime < 16) {
      return
    }
    lastTickTime = tickTime
    if (needsPainting()) {
      SwingUtilities.invokeLater {
        graphics2DPanel.repaint()
      }
    }
    if (!needsNextPainting()) {
      scheduledExecutorService!!.shutdown()
      scheduledExecutorService = null
    }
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
      return Font("SansSerif", Font.PLAIN, 18 * Painter.PRECISION)
    }
    if (zoomPercentage == 100) {
      return Font("SansSerif", Font.PLAIN, 18)
    }

    return Font("SansSerif", Font.PLAIN, 18 * zoomPercentage / 100)
  }
}
