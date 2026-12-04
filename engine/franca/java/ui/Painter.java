package franca.java.ui;

import franca.java.ui.views.typography.TextStyle;

public class Painter {

  public static final int PRECISION = 100;

  public int currentOpacity = 255;

  public String textFontName = null;
  public Boolean textBold = null;
  public Boolean textItalic = null;
  public Boolean textUnderline = null;
  public Integer textColor = null;

  public int setCurrentOpacity(int opacity) {
    int currentOpacity = this.currentOpacity;
    this.currentOpacity = opacity;
    return currentOpacity;
  }

  public int getCurrentOpacity() {
    return currentOpacity;
  }

  public void setCurrentTextStyle(TextStyle textStyle) {
    if (textStyle == null) {
      return;
    }
    textFontName = textStyle.fontName;
    textBold = textStyle.bold;
    textItalic = textStyle.bold;
    textUnderline = textStyle.bold;
    textColor = textStyle.color;
  }

  public int calculateTextWidth(String text, String fontName, Boolean bold, Boolean italic, int zoomPercentage) {
    return 0;
  }

  public int calculateFontHeight(String fontName, Boolean bold, Boolean italic, int zoomPercentage) {
    return 0;
  }

  public void paintLine(int x0, int y0, int x1, int y1, int color) {

  }

  public void fillCircle(int x, int y, int radius, int color) {

  }

  public void paintText(String text, int x, int y, String fontName, Boolean bold, Boolean italic, Integer color, int zoomPercentage) {

  }

  public void underlineText(String text, int x, int y, String fontName, Boolean bold, Boolean italic, Integer color, int zoomPercentage) {
  }
}
