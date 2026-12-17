package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.view.tab.CharacterTabHost;
import de.shalorian.chummer.view.tab.TabServices;
import java.util.ArrayList;
import java.util.List;
import javafx.stage.Window;
import org.jspecify.annotations.NonNull;

/** Gastgeber ohne Charakterbogen: aktualisiert nur die Zeilen des Musters. */
final class SampleTabHost implements CharacterTabHost {

  private final @NonNull List<Runnable> rows = new ArrayList<>();
  private final @NonNull TabServices services = new TabServices(
      () -> Window.getWindows().stream().filter(Window::isFocused).findFirst().orElseThrow(), () -> { }, () -> null);

  @NonNull List<Runnable> rows() {
    return rows;
  }

  @Override
  public @NonNull TabServices services() {
    return services;
  }

  @Override
  public void refreshRows() {
    rows.forEach(Runnable::run);
  }

  @Override
  public void onNameChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onBpChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onLogChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onNuyenSpentChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onQualitiesChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onImplantsChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onArmorChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onAdeptPowersChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }

  @Override
  public void onInitiationChanged() {
    // auf der Musterseite gibt es nichts weiter zu aktualisieren
  }
}
