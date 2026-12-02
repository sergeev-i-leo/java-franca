package franca.java

import franca.java.ui.Painter
import org.jetbrains.skia.*

class SkiaPainter(
  private val skiaDevice: SkiaDevice,
) : Painter() {

  lateinit var canvas: Canvas

  fun assignCanvas(canvas: Canvas) {
    this.canvas = canvas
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

    val font = skiaDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, 0)
    if (zoomPercentage == 100) {
      return font.measureTextWidth(text).toInt()
    }
    return (font.measureTextWidth(text) * zoomPercentage / 100).toInt();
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

    val font = skiaDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, 0)
    if (zoomPercentage == 100) {
      return font.metrics.height.toInt()
    }
    return (font.metrics.height * zoomPercentage / 100).toInt()
  }

  override fun fillCircle(x: Int, y: Int, radius: Int, color: Int) {
    val px = x.toFloat() / PRECISION.toFloat()
    val py = y.toFloat() / PRECISION.toFloat()
    val pr = radius.toFloat() / PRECISION.toFloat()

    val paint = Paint()
    paint.mode = PaintMode.FILL

    val withOpacity = ((color shr 24) and 0xFF) != 0
    val finalColor = if (withOpacity) {
      color
    } else {
      (currentOpacity shl 24) or (color and 0x00FFFFFF)
    }
    paint.color = finalColor
    paint.isAntiAlias = true

    canvas.drawCircle(px, py, pr, paint)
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

    val font = skiaDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, zoomPercentage)

    val withOpacity = ((resolvedColor shr 24) and 0xFF) != 0
    resolvedColor = if (withOpacity) {
      resolvedColor
    } else {
      (currentOpacity shl 24) or (resolvedColor and 0x00FFFFFF)
    }
    val textPaint = Paint().apply {
      this.color = resolvedColor
      isAntiAlias = true
    }
    val metrics = font.metrics
    val baselineY = (y * zoomPercentage / (PRECISION * 100) - metrics.ascent)
    canvas.drawString(text, (x * zoomPercentage / (PRECISION * 100)).toFloat(), baselineY, font, textPaint)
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

    val font = skiaDevice.resolveFont(resolvedFontName, resolvedFontBold, resolvedFontItalic, zoomPercentage)

    val withOpacity = ((resolvedColor shr 24) and 0xFF) != 0
    resolvedColor = if (withOpacity) {
      resolvedColor
    } else {
      (currentOpacity shl 24) or (resolvedColor and 0x00FFFFFF)
    }
    val textPaint = Paint().apply {
      this.color = resolvedColor
      isAntiAlias = true
    }
    val metrics = font.metrics
    val baselineY = (y * zoomPercentage / (PRECISION * 100) - metrics.ascent)
    val measure = font.measureText(text)
    val startX = (x * zoomPercentage / (PRECISION * 100)).toFloat()
    val underlineY = baselineY + metrics.descent

    canvas.drawLine(startX, underlineY, startX + measure.width, underlineY, textPaint)
  }
}
