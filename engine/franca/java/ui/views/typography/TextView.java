package franca.java.ui.views.typography;

import franca.java.data.markdown.MarkdownParser;
import franca.java.data.blocks.Block;
import franca.java.data.blocks.typography.LettersBlock;
import franca.java.data.blocks.typography.TextBlock;
import franca.java.expected.BufferedString;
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
    painter.setCurrentTextStyle(textStyle);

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

    int viewsLeft = paddingLeft;
    int viewsTop = paddingTop;
    int i0 = 0;
    int i1 = 0;
    for (; i1 < formatItems.size(); i1++) {
      FormatItem formatItem = formatItems.get(i1);
      if (formatItem.startsFormat) {
        viewsLeft += buildLettersView(formatItems, i0, i1 - 1, viewsLeft, viewsTop);
        i0 = i1;
      }
      if (formatItem.breaksLine) {
        buildLettersView(formatItems, i0, i1, viewsLeft, viewsTop);
        i0 = i1 + 1;
        viewsLeft = paddingLeft;
        viewsTop = height + lineSpacing;
      }
    }
    if (i0 <= i1 - 1) {
      buildLettersView(formatItems, i0, i1 - 1, viewsLeft, viewsTop);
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
          formatItem1.startsFormat = true;
        }
      } else if ((formatItem1.fontName != null) || (formatItem0.fontName != null)) {
        formatItem1.startsFormat = true;
      }

      if ((formatItem1.bold != null) && (formatItem0.bold != null)) {
        if (formatItem1.bold != formatItem0.bold) {
          formatItem1.startsFormat = true;
        }
      } else if ((formatItem1.bold != null) || (formatItem0.bold != null)) {
        formatItem1.startsFormat = true;
      }

      if ((formatItem1.italic != null) && (formatItem0.italic != null)) {
        if (formatItem1.italic != formatItem0.italic) {
          formatItem1.startsFormat = true;
        }
      } else if ((formatItem1.italic != null) || (formatItem0.italic != null)) {
        formatItem1.startsFormat = true;
      }

      if ((formatItem1.underline != null) && (formatItem0.underline != null)) {
        if (formatItem1.underline != formatItem0.underline) {
          formatItem1.startsFormat = true;
        }
      } else if ((formatItem1.underline != null) || (formatItem0.underline != null)) {
        formatItem1.startsFormat = true;
      }

      if (formatItem1.color != formatItem0.color) {
        formatItem1.startsFormat = true;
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
          accumulatedWidth = 0;
          i0++;
          continue;
        }
        if (formatItem.lettersBlock.type.equals(LettersBlock.TYPE_SPACE)) {
          // split it
          formatItem.breaksLine = true;
          accumulatedWidth = 0;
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
        accumulatedWidth = 0;
        i0++;
        continue;
      }

      accumulatedWidth += formatItem.width;
      i0++;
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

  public int buildLettersView(ArrayList<FormatItem> formatItems, int i0, int i1, int viewsLeft, int viewsTop) {
    FormatItem formatItem = formatItems.get(i0);
    LettersView lettersView = createLettersView(formatItems, i0, i1, viewsLeft, viewsTop);

    if (formatItem.fontName != null) {
      lettersView.textStyle = new TextStyle();
      lettersView.textStyle.fontName = formatItem.fontName;
    }

    if (formatItem.bold) {
      if (lettersView.textStyle == null) {
        lettersView.textStyle = new TextStyle();
      }
      lettersView.textStyle.bold = true;
    }

    if (formatItem.italic) {
      if (lettersView.textStyle == null) {
        lettersView.textStyle = new TextStyle();
      }
      lettersView.textStyle.italic = true;
    }

    if (formatItem.underline) {
      if (lettersView.textStyle == null) {
        lettersView.textStyle = new TextStyle();
      }
      lettersView.textStyle.underline = true;
    }

    if (formatItem.color != 0) {
      if (lettersView.textStyle == null) {
        lettersView.textStyle = new TextStyle();
      }
      lettersView.textStyle.color = formatItem.color;
    }

    BufferedString bufferedString = new BufferedString();

    for (int i2 = i0; i2 <= i1; i2++) {
      formatItem = formatItems.get(i2);
      bufferedString.appendString(formatItem.lettersBlock.letters);
      lettersView.width += formatItem.width;
      lettersView.height = Math.max(lettersView.height, formatItem.fontHeight);

      width = Math.max(width, lettersView.left + lettersView.width);
      height = Math.max(height, lettersView.top + lettersView.height);
    }

    lettersView.letters = bufferedString.getString();
    return lettersView.width;
  }

  public LettersView createLettersView(ArrayList<FormatItem> formatItems, int i0, int i1, int viewsLeft, int viewsTop) {
    LettersView lettersView = new LettersView();
    lettersViews.add(lettersView);
    lettersView.left = viewsLeft;
    lettersView.top = viewsTop;
    return lettersView;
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
  boolean startsFormat = false;
  boolean breaksLine = false;

  FormatItem(LettersBlock lettersBlock) {
    this.lettersBlock = lettersBlock;
  }
}
