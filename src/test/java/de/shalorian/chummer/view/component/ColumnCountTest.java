package de.shalorian.chummer.view.component;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ColumnCountTest {

  /** Spalten ab 100 px mit 16 px Abstand, höchstens vier: zwei Spalten brauchen 216 px, vier 448 px. */
  @ParameterizedTest
  @CsvSource({"0, 1", "99, 1", "215, 1", "216, 2", "447, 3", "448, 4", "2000, 4"})
  void asManyColumnsAsFit(double width, int expected) {
    assertEquals(expected, ColumnCount.fitting(width, 100, 16, 4));
  }

  /** Höchstens sechs Spalten in Dreierschritten: fünf passende werden drei, zwei bleiben zwei. */
  @ParameterizedTest
  @CsvSource({"99, 1", "216, 2", "332, 3", "564, 3", "680, 6", "2000, 6"})
  void columnsInSteps(double width, int expected) {
    assertEquals(expected, ColumnCount.fitting(width, 100, 16, 6, 3));
  }
}
