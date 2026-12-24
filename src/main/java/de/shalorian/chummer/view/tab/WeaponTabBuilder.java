package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Baut die Seite „Waffen“ aus den Bausteinen nach der Vorlage (ADR-096): Kopfleiste mit Zahl und Kosten der gekauften
 * Waffen ({@link WeaponHeader}), darunter die Karte mit Liste und Einzelheiten ({@link WeaponCard}). Früher ein Baum
 * mit Detailbereich nach {@code tabWeapons} aus {@code frmCreate.Designer.cs}; Inhalte und Bedienung sind gleich
 * geblieben, siehe {@code docs/plaene/archiv/waffen_seite_plan.md}.
 *
 * <p>Die Karte bleibt für denselben Charakter bestehen, damit Auswahl und zugeklappte Kategorien einen Neuaufbau
 * überstehen. Schaden, Reichweiten und Würfelpool hängen an Stärke und Fertigkeiten; {@link #refresh()} zieht deshalb
 * die Einzelheiten nach und läuft über {@link StreetGearTabBuilder#refresh()} bei jedem Attribut- und
 * Fertigkeits-Refresh.
 */
final class WeaponTabBuilder {

  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  private @Nullable Character character;
  private @Nullable WeaponCard card;

  WeaponTabBuilder(@NonNull VBox container, @NonNull CharacterTabHost host) {
    this.container = container;
    this.host = host;
  }

  /** Baut die Seite für {@code newCharacter} neu; bei einem anderen Charakter auch die Karte. */
  @SuppressWarnings("ReferenceEquality") // Identität gewollt: derselbe Charakter behält seine Karte
  void build(@NonNull Character newCharacter) {
    if (card == null || newCharacter != character) {
      character = newCharacter;
      card = new WeaponCard(host, newCharacter, this::changed);
    } else {
      card.refresh();
    }
    container.getChildren().setAll(new WeaponHeader(newCharacter), card);
  }

  /** Zieht die Einzelheiten der gewählten Waffe nach (Stärke oder Fertigkeiten geändert). */
  void refresh() {
    if (card == null) {
      return;
    }
    card.refresh();
  }

  private void changed() {
    if (character == null) {
      return;
    }
    build(character);
    host.onNuyenSpentChanged();
  }
}
