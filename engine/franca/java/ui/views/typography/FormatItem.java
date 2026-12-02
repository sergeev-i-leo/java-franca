package franca.java.ui.views.typography;

import franca.java.data.blocks.typography.LettersBlock;

public class FormatItem extends TextStyle {

  LettersBlock lettersBlock;
  int width = 0;
  int fontHeight = 0;
  boolean startsFormat = false;
  boolean breaksLine = false;

  FormatItem(LettersBlock lettersBlock) {
    this.lettersBlock = lettersBlock;
  }
}

