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

    availableWidth -= paddingLeft + paddingRight;
    ArrayList<FormatItem> formatItems = buildFormatItems(painter, zoomPercentage, availableWidth);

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

  public ArrayList<FormatItem> buildFormatItems(Painter painter, int zoomPercentage, int availableWidth) {
    ArrayList<FormatItem> formatItems = new ArrayList<>();

    FormatItem formatItem0 = null;

    for (int i = 0; i < textBlock.getInnerBlocks().size(); i++) {
      Block block = textBlock.getInnerBlock(i);
      if (!(block instanceof LettersBlock)) {
        continue;
      }

      LettersBlock lettersBlock = (LettersBlock) block;
      FormatItem formatItem1 = new FormatItem(lettersBlock);
      formatItems.add(formatItem1);

      formatItem1.fontName = lettersBlock.flavouredStyleJsonObject.getStringValue("font-name");

      String fontWeight = lettersBlock.styleJsonObject.getStringValue("font-weight");
      formatItem1.bold = (fontWeight != null) && (fontWeight.equals("700"));

      String fontStyle = lettersBlock.styleJsonObject.getStringValue("font-style");
      formatItem1.italic = (fontStyle != null) && (fontStyle.equals("italic"));

      String textDecoration = lettersBlock.styleJsonObject.getStringValue("text-decoration");
      formatItem1.underline = (textDecoration != null) && (textDecoration.equals("underline"));

      Integer color = lettersBlock.styleJsonObject.getIntegerValue("color");
      if (color != null) {
        formatItem1.color = color;
      }

      formatItem1.width = painter.calculateTextWidth(lettersBlock.letters, formatItem1.fontName, formatItem1.bold, formatItem1.italic, zoomPercentage);
      formatItem1.fontHeight = painter.calculateFontHeight(formatItem1.fontName, formatItem1.bold, formatItem1.italic, zoomPercentage);

      if (formatItem0 == null) {
        formatItem0 = formatItem1;
        continue;
      }

      if ((formatItem1.fontName != null) && (formatItem0.fontName != null)) {
        if (!formatItem1.fontName.equals(formatItem0.fontName)) {
          formatItem1.breaksFormat = true;
        }
      } else if ((formatItem1.fontName != null) || (formatItem0.fontName != null)) {
        formatItem1.breaksFormat = true;
      }

      if ((formatItem1.bold != null) && (formatItem0.bold != null)) {
        if (formatItem1.bold != formatItem0.bold) {
          formatItem1.breaksFormat = true;
        }
      } else if ((formatItem1.bold != null) || (formatItem0.bold != null)) {
        formatItem1.breaksFormat = true;
      }

      if ((formatItem1.italic != null) && (formatItem0.italic != null)) {
        if (formatItem1.italic != formatItem0.italic) {
          formatItem1.breaksFormat = true;
        }
      } else if ((formatItem1.italic != null) || (formatItem0.italic != null)) {
        formatItem1.breaksFormat = true;
      }

      if ((formatItem1.underline != null) && (formatItem0.underline != null)) {
        if (formatItem1.underline != formatItem0.underline) {
          formatItem1.breaksFormat = true;
        }
      } else if ((formatItem1.underline != null) || (formatItem0.underline != null)) {
        formatItem1.breaksFormat = true;
      }

      if (formatItem1.color != formatItem0.color) {
        formatItem1.breaksFormat = true;
      }

      formatItem0 = formatItem1;
    }

    int accumulatedWidth = 0;
    int i0 = 0;
    while (i0 < formatItems.size()) {
      FormatItem formatItem = formatItems.get(i0);

      if (accumulatedWidth + formatItem.width > availableWidth) {
        if (formatItem.lettersBlock.type.equals(LettersBlock.TYPE_LINE_BREAK)) {
          // split it
          formatItem.breaksLine = true;
          availableWidth = 0;
          i0++;
          continue;
        }
        if (formatItem.lettersBlock.type.equals(LettersBlock.TYPE_SPACE)) {
          // split it
          formatItem.breaksLine = true;
          availableWidth = 0;
          i0++;
          continue;
        }
        int i1 = splitFormatItems(formatItems, i0);
        if (i1 < 0) {
          // long word
          accumulatedWidth += formatItem.width;
          i0++;
          continue;
        }
        i0 = i1;
        accumulatedWidth = 0;
        continue;
      }
      if (formatItem.lettersBlock.type.equals(LettersBlock.TYPE_LINE_BREAK)) {
        formatItem.breaksLine = true;
        availableWidth = 0;
        i0++;
        continue;
      }

      availableWidth += formatItem.width;
      i0++;
    }
    if (accumulatedWidth > availableWidth) {
      splitFormatItems(formatItems, i0);
    }

    return formatItems;
  }

  public int splitFormatItems(ArrayList<FormatItem> formatItems, int i) {
    i--;
    while (i >= 0) {
      FormatItem formatItem = formatItems.get(i);
      if (formatItem.breaksLine) {
        // long word
        return -1;
      }
      if (formatItem.lettersBlock.type.equals(LettersBlock.TYPE_SPACE)) {
        formatItem.breaksLine = true;
        return i + 1;
      }
      i--;
    }
    return -1;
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
  boolean breaksFormat = false;
  boolean breaksLine = false;

  FormatItem(LettersBlock lettersBlock) {
    this.lettersBlock = lettersBlock;
  }
}
