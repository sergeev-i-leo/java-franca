package franca.java

import franca.java.ui.Painter
import java.awt.Color
import java.awt.Graphics2D
import java.awt.RenderingHints

open class Graphics2DPainter(
  val graphics2DDevice: Graphics2DDevice,
) : Painter() {

  lateinit var graphics2D: Graphics2D

  open fun assignGraphics2D(graphics2D: Graphics2D) {
    this.graphics2D = graphics2D
    this.graphics2D.setRenderingHint(
      RenderingHints.KEY_TEXT_ANTIALIASING,
      RenderingHints.VALUE_TEXT_ANTIALIAS_ON
    )
  }

  override fun calculateTextWidth(text: String?, fontName: String?, bold: Boolean?, italic: Boolean?, zoomPercentage: Int): Int {
    if (text == null) {
      return 0
    }

    var resolvedFontName = fontName
    var resolvedFontBold = bold
    var resolvedFontItalic = italic
    if (currentTextStyle != null) {
      if (resolvedFontName == null) {
        resolvedFontName = currentTextStyle.fontName
      }
      if (bold == null) {
        resolvedFontBold = currentTextStyle.bold
      }
      if (resolvedFontItalic == null) {
        resolvedFontItalic = currentTextStyle.italic
      }
    }

    val font = graphics2DDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, 0)
    val metrics = graphics2D.getFontMetrics(font)
    if (zoomPercentage == 100) {
      return metrics.stringWidth(text)
    }
    return metrics.stringWidth(text) * zoomPercentage / 100;
  }

  override fun calculateFontHeight(fontName: String?, bold: Boolean?, italic: Boolean?, zoomPercentage: Int): Int {

    var resolvedFontName = fontName
    var resolvedFontBold = bold
    var resolvedFontItalic = italic
    if (currentTextStyle != null) {
      if (resolvedFontName == null) {
        resolvedFontName = currentTextStyle.fontName
      }
      if (bold == null) {
        resolvedFontBold = currentTextStyle.bold
      }
      if (resolvedFontItalic == null) {
        resolvedFontItalic = currentTextStyle.italic
      }
    }

    val font = graphics2DDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, 0)
    val metrics = graphics2D.getFontMetrics(font)
    if (zoomPercentage == 100) {
      return metrics.height
    }
    return metrics.height * zoomPercentage / 100
  }

  override fun paintLine(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) {
    val withOpacity = ((color shr 24) and 0xFF) != 0
    val finalColor = if (withOpacity) {
      color
    } else {
      (currentOpacity shl 24) or (color and 0x00FFFFFF)
    }
    graphics2D.color = Color(finalColor, true)

    val painterX0 = (x0.toFloat() / PRECISION.toFloat()).toInt()
    val painterY0 = (y0.toFloat() / PRECISION.toFloat()).toInt()
    val painterX1 = (x1.toFloat() / PRECISION.toFloat()).toInt()
    val painterY1 = (y1.toFloat() / PRECISION.toFloat()).toInt()

    graphics2D.drawLine(painterX0, painterY0, painterX1, painterY1)

  }

  override fun fillCircle(x: Int, y: Int, radius: Int, color: Int) {
    val withOpacity = ((color shr 24) and 0xFF) != 0
    val finalColor = if (withOpacity) {
      color
    } else {
      (currentOpacity shl 24) or (color and 0x00FFFFFF)
    }
    graphics2D.color = Color(finalColor, true)

    val px = (x.toFloat() / PRECISION.toFloat()).toInt()
    val py = (y.toFloat() / PRECISION.toFloat()).toInt()
    val pr = (radius.toFloat() / PRECISION.toFloat()).toInt()

    graphics2D.fillOval(px - pr, py - pr, pr * 2, pr * 2)
  }

  override fun paintText(text: String, x: Int, y: Int, fontName: String?, bold: Boolean?, italic: Boolean?, color: Int, zoomPercentage: Int) {
    var resolvedFontName = fontName
    var resolvedFontBold = bold
    var resolvedFontItalic = italic
    var resolvedColor = color;
    if (currentTextStyle != null) {
      if (resolvedFontName == null) {
        resolvedFontName = currentTextStyle.fontName
      }
      if (resolvedFontBold == null) {
        resolvedFontBold = currentTextStyle.bold
      }
      if (resolvedFontItalic == null) {
        resolvedFontItalic = currentTextStyle.italic
      }
      if (resolvedColor == 0) {
        resolvedColor = currentTextStyle.color
      }
    }
    val resolvedFont = graphics2DDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, zoomPercentage)
    graphics2D.font = resolvedFont
    val metrics = graphics2D.getFontMetrics(resolvedFont)
    val resolvedY = (y * zoomPercentage / (PRECISION * 100) + metrics.ascent)

    val withOpacity = ((resolvedColor shr 24) and 0xFF) != 0
    resolvedColor = if (withOpacity) {
      resolvedColor
    } else {
      (currentOpacity shl 24) or (resolvedColor and 0x00FFFFFF)
    }
    graphics2D.color = Color(resolvedColor, true)

    graphics2D.drawString(text, x * zoomPercentage / (PRECISION * 100), resolvedY)
  }

  override fun underlineText(text: String, x: Int, y: Int, fontName: String?, bold: Boolean?, italic: Boolean?, color: Int, zoomPercentage: Int) {
    var resolvedFontName = fontName
    var resolvedFontBold = bold
    var resolvedFontItalic = italic
    var resolvedColor = color;
    if (currentTextStyle != null) {
      if (resolvedFontName == null) {
        resolvedFontName = currentTextStyle.fontName
      }
      if (resolvedFontBold == null) {
        resolvedFontBold = currentTextStyle.bold
      }
      if (resolvedFontItalic == null) {
        resolvedFontItalic = currentTextStyle.italic
      }
      if (resolvedColor == 0) {
        resolvedColor = currentTextStyle.color
      }
    }
    val resolvedFont = graphics2DDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, zoomPercentage)
    graphics2D.font = resolvedFont
    val metrics = graphics2D.getFontMetrics(resolvedFont)
    val resolvedY = (y * zoomPercentage / (PRECISION * 100) + metrics.ascent)

    val withOpacity = ((resolvedColor shr 24) and 0xFF) != 0
    resolvedColor = if (withOpacity) {
      resolvedColor
    } else {
      (currentOpacity shl 24) or (resolvedColor and 0x00FFFFFF)
    }
    graphics2D.color = Color(resolvedColor, true)
    val textWidth = metrics.stringWidth(text)
    val startX = x * zoomPercentage / (PRECISION * 100)
    val underlineY = resolvedY + metrics.descent

    graphics2D.drawLine(startX, underlineY, startX + textWidth, underlineY)
  }
}
