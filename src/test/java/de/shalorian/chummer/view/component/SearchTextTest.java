package de.shalorian.chummer.view.component;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SearchTextTest {

  @ParameterizedTest
  @CsvSource({
      "Ares Predator, '', true",
      "Ares Predator, '  ', true",
      "Ares Predator, PRED, true",
      "Ares Predator, predator ares, true",
      "Ares Predator, ares colt, false",
      "Überredung, über, true"})
  void everyWordMustOccur(String text, String query, boolean expected) {
    assertEquals(expected, SearchText.matches(text, query));
  }
}
