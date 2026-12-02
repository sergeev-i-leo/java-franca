package franca.java.ui;

import franca.java.ui.views.typography.TextStyle;

public class Painter {

  public static final int PRECISION = 100;

  public static final int PRIMARY_BACKGROUND_COLOR = 1;
  public static final int SECONDARY_BACKGROUND_COLOR = 2;
  public static final int TERTIARY_BACKGROUND_COLOR = 3;

  public static final int PRIMARY_TEXT_COLOR = 4;
  public static final int SECONDARY_TEXT_COLOR = 5;
  public static final int TERTIARY_TEXT_COLOR = 6;

  public int currentOpacity = 255;

  public TextStyle currentTextStyle = null;

  public int setCurrentOpacity(int opacity) {
    int currentOpacity = this.currentOpacity;
    this.currentOpacity = opacity;
    return currentOpacity;
  }

  public void setCurrentTextStyle(TextStyle textStyle) {
    currentTextStyle = textStyle;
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

  public void paintText(String text, int x, int y, String fontName, Boolean bold, Boolean italic, int color, int zoomPercentage) {
  }

  public void underlineText(String text, int x, int y, String fontName, Boolean bold, Boolean italic, int color, int zoomPercentage) {
  }
}
