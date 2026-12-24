package de.shalorian.chummer.view.component;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Wann linker und rechter Teil einer Kopfleiste in eine Zeile passen. */
class HeaderRowLayoutTest {

  @Test
  void fitsExactly() {
    assertTrue(HeaderRowLayout.oneLine(324, 200, 100, 24));
  }

  @Test
  void onePixelTooNarrowWraps() {
    assertFalse(HeaderRowLayout.oneLine(323, 200, 100, 24));
  }

  @Test
  void singlePartAlwaysOneLine() {
    assertTrue(HeaderRowLayout.oneLine(50, 0, 400, 24));
    assertTrue(HeaderRowLayout.oneLine(50, 400, 0, 24));
  }

  @Test
  void zeroWidthWrapsBothParts() {
    assertFalse(HeaderRowLayout.oneLine(0, 10, 10, 24));
  }
}
