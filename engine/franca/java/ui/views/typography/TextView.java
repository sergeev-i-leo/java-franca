package franca.java.ui.views.typography;

import franca.java.data.markdown.MarkdownParser;
import franca.java.expected.BufferedString;
import franca.java.data.blocks.Block;
import franca.java.data.blocks.typography.LettersBlock;
import franca.java.data.blocks.typography.TextBlock;
import franca.java.ui.Device;
import franca.java.ui.Painter;
import franca.java.ui.views.View;

import java.util.ArrayList;

public class TextView extends View {

  public int paddingLeft = 0;
  public int paddingTop = 0;
  public int paddingRight = 0;
  public int paddingBottom = 0;
  public int lineSpacing = 0;

  public TextBlock textBlock = null;
  public TextStyle textStyle = new TextStyle();

  public ArrayList<LettersView> lettersViews = new ArrayList<>();

  public void setText(String text) {
    MarkdownParser markdownParser = new MarkdownParser();
    textBlock = markdownParser.parseMarkdownTextBlock(text);
    setReadiness(-1);
  }

  @Override
  public void prepare(Device device, Painter painter, int availableWidth, int availableHeight, int zoomPercentage) {
    lettersViews.clear();

    width = 0;
    height = 0;

    if (textBlock == null) {
      return;
    }

    textStyle.fontName = textBlock.flavouredStyleJsonObject.getStringValue("font-name");

    ArrayList<FormatItem> formatItems = buildFormatItems(painter, zoomPercentage);

    lettersViews.clear();

    if (formatItems.isEmpty()) {
      LettersView lettersView = new LettersView();
      lettersViews.add(lettersView);
      lettersView.left = paddingLeft;
      lettersView.top = paddingTop;
      lettersView.letters = "";
      lettersView.height = painter.calculateFontHeight(textStyle.fontName, textStyle.bold, textStyle.italic, zoomPercentage);

      width = paddingLeft + lettersView.width + paddingRight;
      height = paddingTop + lettersView.height + paddingBottom;

      return;
    }

    availableWidth = availableWidth - paddingLeft - paddingRight;
    height = paddingTop;

    int i0 = 0;
    int i1 = 0;
    int accumulatedWidth = 0;
    int i2 = 0;
    while (i2 < formatItems.size()) {
      FormatItem formatItem = formatItems.get(i2);
      if (!formatItem.lettersBlock.type.equals(LettersBlock.TYPE_SPACE)) {
        accumulatedWidth += formatItem.width;
        i2++;
        continue;
      }
      // space found
      if (accumulatedWidth + formatItem.width < availableWidth) {
        i1 = i2;
        accumulatedWidth += formatItem.width;
        i2++;
        continue;
      }
      if (i1 == i0) {
        // first space on long line
        buildLettersViews(formatItems, i0, i2);
        i0 = i2 + 1;
        i1 = i2 + 1;
        accumulatedWidth = 0;
        i2++;
        continue;
      }
      buildLettersViews(formatItems, i0, i1);
      i0 = i1 + 1;
      i1 = i2;
      accumulatedWidth = 0;
      for (int i3 = i0; i3 <= i1; i3++) {
        accumulatedWidth += formatItems.get(i3).width;
      }
      i2++;
    }

    i2--;
    if (i0 <= i2) {
      buildLettersViews(formatItems, i0, i2);
    }

    height += paddingBottom;
  }

  public ArrayList<FormatItem> buildFormatItems(Painter painter, int zoomPercentage) {
    ArrayList<FormatItem> formatItems = new ArrayList<>();

    for (int i = 0; i < textBlock.getInnerBlocks().size(); i++) {
      Block block = textBlock.getInnerBlock(i);
      if (!(block instanceof LettersBlock)) {
        continue;
      }

      LettersBlock lettersBlock = (LettersBlock) block;
      FormatItem formatItem = new FormatItem(lettersBlock);
      formatItems.add(formatItem);

      formatItem.fontName = lettersBlock.flavouredStyleJsonObject.getStringValue("font-name");

      String fontWeight = lettersBlock.styleJsonObject.getStringValue("font-weight");
      if ((fontWeight != null) && (fontWeight.equals("700"))) {
        formatItem.bold = true;
      } else {
        formatItem.bold = false;
      }

      String fontStyle = lettersBlock.styleJsonObject.getStringValue("font-style");
      if ((fontStyle != null) && (fontStyle.equals("italic"))) {
        formatItem.italic = true;
      } else {
        formatItem.italic = false;
      }

      String textDecoration = lettersBlock.styleJsonObject.getStringValue("text-decoration");
      if ((textDecoration != null) && (textDecoration.equals("underline"))) {
        formatItem.underline = true;
      } else {
        formatItem.underline = false;
      }

      Integer color = lettersBlock.styleJsonObject.getIntegerValue("color");
      if (color != null) {
        formatItem.color = color;
      }

      formatItem.width = painter.calculateTextWidth(lettersBlock.letters, formatItem.fontName, formatItem.bold, formatItem.italic, zoomPercentage);
      formatItem.fontHeight = painter.calculateFontHeight(formatItem.fontName, formatItem.bold, formatItem.italic, zoomPercentage);
    }
    return formatItems;
  }


      if (formatItem0 != null) {
        formatItem.startsFormat = false;
        if ((formatItem.fontName != null) && (formatItem0.fontName != null)) {
          if (!formatItem.fontName.equals(formatItem0.fontName)) {
            formatItem.startsFormat = true;
          }
        } else if ((formatItem.fontName != null) || (formatItem0.fontName != null)) {
          formatItem.startsFormat = true;
        }

        if ((formatItem.bold != null) && (formatItem0.bold != null)) {
          if (formatItem.bold != formatItem0.bold) {
            formatItem.startsFormat = true;
          }
        } else if ((formatItem.bold != null) || (formatItem0.bold != null)) {
          formatItem.startsFormat = true;
        }

        if ((formatItem.italic != null) && (formatItem0.italic != null)) {
          if (formatItem.italic != formatItem0.italic) {
            formatItem.startsFormat = true;
          }
        } else if ((formatItem.italic != null) || (formatItem0.italic != null)) {
          formatItem.startsFormat = true;
        }

        if ((formatItem.underline != null) && (formatItem0.underline != null)) {
          if (formatItem.underline != formatItem0.underline) {
            formatItem.startsFormat = true;
          }
        } else if ((formatItem.underline != null) || (formatItem0.underline != null)) {
          formatItem.startsFormat = true;
        }

        if (formatItem.color != formatItem0.color) {
          formatItem.startsFormat = true;
        }
      }

      formatItem0 = formatItem;

      accumulatedWidth += formatItem.width;
      if (!formatItem0.lettersBlock.type.equals(LettersBlock.TYPE_SPACE)) {
      }
    }
    FormatItem formatItem0 = null;

  }

  public void buildLettersViews(ArrayList<FormatItem> formatItems, int i0, int i1) {
    FormatItem formatItem = formatItems.get(i0);
    String fontName = formatItem.fontName;
    Boolean bold = formatItem.bold;
    Boolean italic = formatItem.italic;
    Boolean underline = formatItem.underline;
    int color = formatItem.color;
    int fontHeight = formatItem.fontHeight;

    if (!lettersViews.isEmpty()) {
      height += lineSpacing;
    }

    int x = paddingLeft;
    int allocatedWidth = 0;
    int lineHeight = 0;

    BufferedString bufferedString = new BufferedString();
    for (int i2 = i0; i2 <= i1; i2++) {
      formatItem = formatItems.get(i2);
      boolean formatChanged = false;
      if ((formatItem.fontName != null) && (fontName != null)) {
        if (!formatItem.fontName.equals(fontName)) {
          formatChanged = true;
        }
      } else if ((formatItem.fontName != null) || (fontName != null)) {
        formatChanged = true;
      }
      if ((formatItem.bold != null) && (bold != null)) {
        if (formatItem.bold != bold) {
          formatChanged = true;
        }
      } else if ((formatItem.bold != null) || (bold != null)) {
        formatChanged = true;
      }
      if ((formatItem.italic != null) && (italic != null)) {
        if (formatItem.italic != italic) {
          formatChanged = true;
        }
      } else if ((formatItem.italic != null) || (italic != null)) {
        formatChanged = true;
      }
      if ((formatItem.underline != null) && (underline != null)) {
        if (formatItem.underline != underline) {
          formatChanged = true;
        }
      } else if ((formatItem.underline != null) || (underline != null)) {
        formatChanged = true;
      }
      if (formatItem.color != color) {
        formatChanged = true;
      }

      if (!formatChanged) {
        bufferedString.appendString(formatItem.lettersBlock.letters);
        allocatedWidth += formatItem.width;
        continue;
      }
      LettersView lettersView = new LettersView();
      lettersViews.add(lettersView);
      lettersView.letters = bufferedString.getString();
      lettersView.left = x;
      lettersView.top = height;
      lettersView.width = allocatedWidth;
      lettersView.height = fontHeight;

      lettersView.textStyle = new TextStyle();
      lettersView.textStyle.fontName = fontName;
      lettersView.textStyle.bold = bold;
      lettersView.textStyle.italic = italic;
      lettersView.textStyle.underline = underline;
      lettersView.textStyle.color = color;

      x += allocatedWidth;
      lineHeight = Math.max(fontHeight, lineHeight);

      bufferedString.clear();
      bufferedString.appendString(formatItem.lettersBlock.letters);

      fontName = formatItem.fontName;
      bold = formatItem.bold;
      italic = formatItem.italic;
      underline = formatItem.underline;
      color = formatItem.color;
      fontHeight = formatItem.fontHeight;
    }

    if (bufferedString.isNotEmpty()) {
      LettersView lettersView = new LettersView();
      lettersViews.add(lettersView);
      lettersView.letters = bufferedString.getString();
      lettersView.left = x;
      lettersView.top = height;
      lettersView.width = allocatedWidth;
      lettersView.height = fontHeight;

      lineHeight = Math.max(fontHeight, lineHeight);
    }

    height += lineHeight;
  }

  public void paint(Device device, Painter painter, int painterX, int painterY, int zoomPercentage) {
    painter.setCurrentTextStyle(textStyle);
    for (int i = 0; i < lettersViews.size(); i++) {
      LettersView letterView = lettersViews.get(i);
      letterView.paint(device, painter, painterX + left + paddingLeft, painterY + top + paddingTop, zoomPercentage);
    }
  }
}

class FormatItem extends TextStyle {

  LettersBlock lettersBlock;
  int width = 0;
  int fontHeight = 0;

  FormatItem(LettersBlock lettersBlock) {
    this.lettersBlock = lettersBlock;
  }
}
