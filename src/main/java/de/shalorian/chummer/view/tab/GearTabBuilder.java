package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Baut die Seite „Allgemeine Ausrüstung“ aus den Bausteinen nach der Vorlage (ADR-099): Kopfleiste mit Zahl und Kosten
 * ({@link GearHeader}), darunter die Karte mit Liste und Einzelheiten ({@link GearCard}). Früher ein Baum mit
 * Detailbereich nach {@code tabGear} aus {@code frmCreate.Designer.cs}; Inhalte und Bedienung sind gleich geblieben,
 * siehe {@code docs/plaene/archiv/ausruestung_seite_plan.md}.
 *
 * <p>Die Karte bleibt für denselben Charakter bestehen, damit Auswahl und zugeklappte Bereiche einen Neuaufbau
 * überstehen. Nach jeder Änderung ziehen Restgeld, Foki und situative Pools im Magie- und Adepten-Tab sowie der
 * Status nach. Die Ausrüstung hängt nicht an Attributen, deshalb gibt es keinen eigenen Refresh.
 */
final class GearTabBuilder {

  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  private @Nullable Character character;
  private @Nullable GearCard card;

  GearTabBuilder(@NonNull VBox container, @NonNull CharacterTabHost host) {
    this.container = container;
    this.host = host;
  }

  /** Baut die Seite für {@code newCharacter} neu; bei einem anderen Charakter auch die Karte. */
  @SuppressWarnings("ReferenceEquality") // Identität gewollt: derselbe Charakter behält seine Karte
  void build(@NonNull Character newCharacter) {
    if (card == null || newCharacter != character) {
      character = newCharacter;
      card = new GearCard(newCharacter, new GearActions(host, newCharacter, this::changed));
    } else {
      card.refresh();
    }
    container.getChildren().setAll(new GearHeader(newCharacter), card);
  }

  private void changed() {
    if (character == null) {
      return;
    }
    build(character);
    host.onNuyenSpentChanged();
    host.refreshRows();
  }
}
