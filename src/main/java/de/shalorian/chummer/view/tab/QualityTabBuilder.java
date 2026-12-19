package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.quality.QualityType;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Bereich Gaben &amp; Handicaps: je eine {@link QualityCard} für Gaben und Handicaps. Hinzufügen und Entfernen übernimmt
 * {@link QualityActions}.
 */
public final class QualityTabBuilder {

  private static final int CARD_GAP = 16;

  private final @NonNull VBox qualitiesContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull List<QualityCard> cards = new ArrayList<>();
  private @Nullable Character character;

  public QualityTabBuilder(@NonNull VBox qualitiesContainer, @NonNull CharacterTabHost host) {
    this.qualitiesContainer = qualitiesContainer;
    this.host = host;
  }

  /** Charakter, den dieser Bereich anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Zieht Grenzen und die Kosten des Feinds nach. */
  public void refresh() {
    cards.forEach(QualityCard::refresh);
  }

  public void build() {
    if (character == null) {
      return;
    }
    QualityActions actions = new QualityActions(character, host);
    cards.clear();
    cards.add(new QualityCard(character, QualityType.POSITIVE, actions));
    cards.add(new QualityCard(character, QualityType.NEGATIVE, actions));
    qualitiesContainer.setSpacing(CARD_GAP);
    qualitiesContainer.getChildren().setAll(cards);
  }
}
