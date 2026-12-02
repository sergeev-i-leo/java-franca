package franca.java.ui.views.typography;

import franca.java.data.blocks.typography.LettersBlock;

public class FormatItem extends TextStyle {

  public LettersBlock lettersBlock;
  public int width = 0;
  public int fontHeight = 0;
  public boolean startsFormat = false;
  public boolean breaksLine = false;

  FormatItem(LettersBlock lettersBlock) {
    this.lettersBlock = lettersBlock;
  }
}

