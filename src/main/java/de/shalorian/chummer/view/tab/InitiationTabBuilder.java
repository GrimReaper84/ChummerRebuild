package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.initiation.TechniqueKind;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Seite Initiation (Magie, GRW S. 232/233) bzw. Wandlung (Resonanz, S. 284) wie in den Vorlagen (ADR-093): eine Seite
 * für beide Arten, alle Begriffe aus {@link TechniqueKind}. Oben die Kopfleiste ({@link InitiationHeader}), darunter
 * der Grad ({@link InitiationGradeCard}) und die gelernten Techniken ({@link TechniqueCard}). Änderungen meldet sie
 * über {@link CharacterTabHost#onInitiationChanged()}, weil das Maximum von Magie bzw. Resonanz am Grad hängt; der
 * Controller baut die Seite dann neu.
 */
public final class InitiationTabBuilder {

  private static final double CARD_GAP = 16;

  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  private @Nullable Character character;

  public InitiationTabBuilder(@NonNull VBox container, @NonNull CharacterTabHost host) {
    this.container = container;
    this.host = host;
  }

  /** Charakter, den dieser Bereich anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Baut die Seite komplett neu; ohne Magie oder Resonanz bleibt sie leer (die Seitenleiste blendet sie aus). */
  public void build() {
    container.getChildren().clear();
    if (character == null) {
      return;
    }
    TechniqueKind kind = character.getInitiation().getKind();
    if (kind == null) {
      return;
    }
    container.setSpacing(CARD_GAP);
    container.getChildren().setAll(new InitiationHeader(character, kind),
        new InitiationGradeCard(host, character, kind), new TechniqueCard(host, character, kind));
  }
}
