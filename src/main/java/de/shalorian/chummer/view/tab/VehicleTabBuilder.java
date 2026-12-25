package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Baut die Seite „Fahrzeuge &amp; Drohnen“ aus den Bausteinen nach der Vorlage (ADR-100): Kopfleiste mit Zahl und
 * Kosten ({@link VehicleHeader}), darunter die Karte mit Liste und Einzelheiten ({@link VehicleCard}). Früher ein Baum
 * mit Werkzeugleiste nach {@code tabVehicles} aus {@code frmCreate.Designer.cs}; Inhalte und Bedienung sind gleich
 * geblieben, siehe {@code docs/plaene/archiv/fahrzeuge_seite_plan.md}. Weiterhin nicht umgesetzt: Slots, Zubehör an
 * Fahrzeugwaffen, Eigenname, Notizen und Orte ({@code docs/plaene/archiv/fahrzeuge_plan.md}).
 *
 * <p>Die Karte bleibt für denselben Charakter bestehen, damit Auswahl, zugeklappte Kategorien und aufgeklappte Zeilen
 * einen Neuaufbau überstehen. Nach jeder Änderung zieht das Restgeld nach; {@link #refresh()} baut die Einzelheiten
 * neu, weil die Würfelpools an Fertigkeiten, Verletzung, Implantaten und dem aktiven Kommlink des Charakters hängen.
 */
public final class VehicleTabBuilder {

  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  private @Nullable Character character;
  private @Nullable VehicleCard card;

  public VehicleTabBuilder(@NonNull VBox container, @NonNull CharacterTabHost host) {
    this.container = container;
    this.host = host;
  }

  /** Baut die Seite für {@code newCharacter} neu; bei einem anderen Charakter auch die Karte. */
  @SuppressWarnings("ReferenceEquality") // Identität gewollt: derselbe Charakter behält seine Karte
  public void build(@NonNull Character newCharacter) {
    if (card == null || newCharacter != character) {
      character = newCharacter;
      card = new VehicleCard(newCharacter, new VehicleActions(host, newCharacter, this::changed));
    } else {
      card.refresh();
    }
    container.getChildren().setAll(new VehicleHeader(newCharacter), card);
  }

  /** Zieht Liste und Einzelheiten nach, wenn sich am Charakter etwas geändert hat, das die Pools betrifft. */
  public void refresh() {
    if (card != null) {
      card.refresh();
    }
  }

  /** Wählt {@code vehicle} in der Liste, z.B. nach einem Sprung aus dem Status-Panel. */
  public void select(@NonNull Vehicle vehicle) {
    if (card != null) {
      card.select(vehicle);
    }
  }

  private void redraw() {
    if (character != null) {
      build(character);
    }
  }

  private void changed() {
    redraw();
    host.onNuyenSpentChanged();
  }
}
