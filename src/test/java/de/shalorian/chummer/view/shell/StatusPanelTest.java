package de.shalorian.chummer.view.shell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Breite und Andocken des Status-Panels (ohne JavaFX-Laufzeit). */
class StatusPanelTest {

  @Test
  void panelHasFixedWidth() {
    assertEquals(340, StatusPanel.width(1600), 1e-9);
  }

  @Test
  void panelNeverExceedsTheHost() {
    assertEquals(300, StatusPanel.width(300), 1e-9);
  }

  @Test
  void pinnedPanelDocksOnWideHost() {
    assertTrue(StatusPanel.docks(true, 1100));
    assertTrue(StatusPanel.docks(true, 1600));
  }

  @Test
  void pinnedPanelFloatsOnNarrowHost() {
    assertFalse(StatusPanel.docks(true, 1099));
  }

  @Test
  void unpinnedPanelNeverDocks() {
    assertFalse(StatusPanel.docks(false, 1600));
  }
}
