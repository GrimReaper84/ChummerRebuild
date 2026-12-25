package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Baut die Seite „Rüstung“ aus den Bausteinen nach der Vorlage (ADR-098): Kopfleiste mit „Alle anlegen/ablegen“ sowie
 * Schutz, Behinderung und Kosten ({@link ArmorHeader}), darunter die Karte mit Liste und Einzelheiten
 * ({@link ArmorCard}). Früher ein Baum mit Detailbereich; Inhalte und Bedienung sind gleich geblieben, siehe
 * {@code docs/plaene/archiv/ruestung_seite_plan.md}.
 *
 * <p>Die Karte bleibt für denselben Charakter bestehen, damit Auswahl und zugeklappte Kategorien einen Neuaufbau
 * überstehen. Behinderung und Sonderschutz hängen an der Konstitution und an Gaben; {@link #refresh()} baut deshalb die
 * Kopfleiste neu und zieht die Einzelheiten nach. Nach jeder Änderung erfährt der Rest des Bogens davon über
 * {@link CharacterTabHost#onArmorChanged()} (Attribute, Waffen aus Rüstung, Restgeld).
 */
final class ArmorTabBuilder {

  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  private @Nullable Character character;
  private @Nullable ArmorActions actions;
  private @Nullable ArmorCard card;

  ArmorTabBuilder(@NonNull VBox container, @NonNull CharacterTabHost host) {
    this.container = container;
    this.host = host;
  }

  /** Baut die Seite für {@code newCharacter} neu; bei einem anderen Charakter auch die Karte. */
  @SuppressWarnings("ReferenceEquality") // Identität gewollt: derselbe Charakter behält seine Karte
  void build(@NonNull Character newCharacter) {
    if (card == null || actions == null || newCharacter != character) {
      character = newCharacter;
      actions = new ArmorActions(host, newCharacter, this::changed);
      card = new ArmorCard(newCharacter, actions);
    } else {
      card.refresh();
    }
    container.getChildren().setAll(new ArmorHeader(newCharacter, actions), card);
  }

  /** Zieht Kopfleiste und Einzelheiten nach (Konstitution oder Gaben geändert). */
  void refresh() {
    if (character == null) {
      return;
    }
    build(character);
  }

  private void changed() {
    if (character == null) {
      return;
    }
    build(character);
    host.onArmorChanged();
  }
}
