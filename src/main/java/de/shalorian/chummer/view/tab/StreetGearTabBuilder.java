package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Baut die Ausrüstungsbereiche Rüstung, Waffen und Ausrüstung (ursprünglich der Tab {@code tabStreetGearTabs} aus
 * {@code frmCreate.Designer.cs}; die Rüstung baut {@link ArmorTabBuilder}, die Waffen {@link WeaponTabBuilder}, die
 * Ausrüstung {@link GearTabBuilder}; der Lebensstil hat mit {@link LifestyleTabBuilder} eine eigene Seite).
 * Rüstung und Ausrüstung werden bei jeder Änderung komplett neu aufgebaut; die Waffen-Seite behält ihre Karte für
 * denselben Charakter (Auswahl und zugeklappte Kategorien bleiben, ADR-096) und zieht nur Liste und Einzelheiten
 * nach. Die Rüstungs-Kopfzeile (Konstitution) und die
 * Waffenwerte (Stärke, Fertigkeiten) hängen zusätzlich am Charakter und werden deshalb über {@link #refresh()} beim
 * Refresh des {@code CharacterViewController} nachgezogen.
 */
public final class StreetGearTabBuilder {

  private final @NonNull WeaponTabBuilder weaponTab;
  private final @NonNull GearTabBuilder gearTab;
  private final @NonNull ArmorTabBuilder armorTab;

  public StreetGearTabBuilder(@NonNull VBox armorContainer, @NonNull VBox weaponContainer,
      @NonNull VBox gearContainer, @NonNull CharacterTabHost host) {
    this.armorTab = new ArmorTabBuilder(armorContainer, host);
    this.weaponTab = new WeaponTabBuilder(weaponContainer, host);
    this.gearTab = new GearTabBuilder(gearContainer, host);
  }

  /** Baut nur die Waffen neu (Waffen aus Rüstung kommen und gehen mit angelegten Schilden, GRW S. 373). */
  public void rebuildWeapons(@NonNull Character character) {
    weaponTab.build(character);
  }

  /** Baut alle Bereiche für {@code character} neu auf. */
  public void build(@NonNull Character character) {
    armorTab.build(character);
    weaponTab.build(character);
    gearTab.build(character);
  }

  /**
   * Zieht die von Attributen und Fertigkeiten abhängigen Anzeigen nach: Schutz/Behinderung der Rüstung
   * sowie der Detailbereich der gewählten Waffe (Schaden, Reichweiten, Fertigkeitswert).
   */
  public void refresh() {
    armorTab.refresh();
    weaponTab.refresh();
  }
}
