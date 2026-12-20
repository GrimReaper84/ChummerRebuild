package de.shalorian.chummer.view.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class MasterDetailSelectionTest {

  @Test
  void selectionStaysWhileVisible() {
    assertEquals("Blitz", MasterDetailSelection.resolve("Blitz", List.of("Heilen", "Blitz")));
  }

  @Test
  void hiddenSelectionFallsBackToFirstVisible() {
    assertEquals("Heilen", MasterDetailSelection.resolve("Blitz", List.of("Heilen", "Unsichtbarkeit")));
  }

  @Test
  void noSelectionPicksFirstVisible() {
    assertEquals("Heilen", MasterDetailSelection.resolve(null, List.of("Heilen")));
  }

  @Test
  void nothingVisibleMeansNoSelection() {
    assertNull(MasterDetailSelection.resolve("Blitz", List.of()));
  }

  @Test
  void neighbourStopsAtTheEdges() {
    List<String> rows = List.of("A", "B", "C");
    assertEquals("C", MasterDetailSelection.neighbour("B", rows, 1));
    assertEquals("C", MasterDetailSelection.neighbour("C", rows, 1));
    assertEquals("A", MasterDetailSelection.neighbour("A", rows, -1));
    assertEquals("A", MasterDetailSelection.neighbour(null, rows, 1));
    assertNull(MasterDetailSelection.neighbour("A", List.<String>of(), 1));
  }
}
