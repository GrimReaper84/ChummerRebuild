package de.shalorian.chummer.view;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.view.shell.StatusPinSetting;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Startwert des Pins: eigener Wert, sonst die frühere Einstellung „Status statisch anzeigen“. Liegt in {@code view},
 * weil nur hier ein {@link ViewPreferences} auf einem Test-Knoten entstehen kann (Konstruktor paketintern).
 */
class StatusPinSettingTest {

  private Preferences node;
  private ViewPreferences preferences;

  @BeforeEach
  void setUp() {
    node = Preferences.userRoot().node("chummer-rebuild-test-" + System.nanoTime());
    preferences = new ViewPreferences(node);
  }

  @AfterEach
  void tearDown() throws BackingStoreException {
    node.removeNode();
  }

  @Test
  void notPinnedByDefault() {
    assertFalse(new StatusPinSetting(preferences).pinned().get());
  }

  @Test
  void formerStaticStatusStartsPinned() {
    preferences.putBoolean(StatusPinSetting.LEGACY_STATIC_KEY, true);
    assertTrue(new StatusPinSetting(preferences).pinned().get());
  }

  @Test
  void ownValueWinsOverFormerSetting() {
    preferences.putBoolean(StatusPinSetting.LEGACY_STATIC_KEY, true);
    preferences.putBoolean(StatusPinSetting.PINNED_KEY, false);
    assertFalse(new StatusPinSetting(preferences).pinned().get());
  }

  @Test
  void changedValueIsRemembered() {
    new StatusPinSetting(preferences).set(true);
    assertTrue(new StatusPinSetting(preferences).pinned().get());
  }
}
