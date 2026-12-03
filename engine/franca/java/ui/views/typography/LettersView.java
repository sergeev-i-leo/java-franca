package franca.java.ui.views.typography;

import franca.java.ui.Device;
import franca.java.ui.Painter;
import franca.java.ui.views.View;

public class LettersView extends View {

  public String letters = null;
  public TextStyle textStyle = null;

  @Override
  public void paint(Device device, Painter painter, int painterX, int painterY, int zoomPercentage) {
    if (textStyle != null) {
      painter.paintText(letters, painterX + left, painterY + top, textStyle.fontName, textStyle.bold, textStyle.italic, textStyle.color, zoomPercentage);
      if ((textStyle.underline != null) && (textStyle.underline)) {
        painter.underlineText(letters, painterX + left, painterY + top, textStyle.fontName, textStyle.bold, textStyle.italic, textStyle.color, zoomPercentage);
      }
    } else {
      painter.paintText(letters, painterX + left, painterY + top, null, null, null, null, zoomPercentage);
    }
  }
}
