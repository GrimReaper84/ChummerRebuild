package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Bereich Kontakte &amp; Ruf: Karten Kontakte, Feinde und Ruf. Feinde, Art und Modifikatoren gibt es nur mit dem
 * Runner-Kompendium (RK S. 132, 140); geladene Feinde erscheinen auch ohne, dann ohne Art (ADR-076).
 */
public final class ContactTabBuilder {

  /** Kürzel des Runner-Kompendiums: Art, Modifikatoren und Feinde gibt es nur mit ihm. */
  private static final String RUNNER_COMPENDIUM = "RC";
  private static final int CARD_GAP = 16;

  private final @NonNull VBox contactsContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> contactRefreshers = new ArrayList<>();
  private @Nullable Character character;

  public ContactTabBuilder(@NonNull VBox contactsContainer, @NonNull CharacterTabHost host,
      @NonNull IncrementWiring wiring) {
    this.contactsContainer = contactsContainer;
    this.host = host;
    this.wiring = wiring;
  }

  /** Charakter, den dieser Bereich anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Bewertet Stepper, Kosten, Ruf und Sperren neu. */
  public void refresh() {
    contactRefreshers.forEach(Runnable::run);
  }

  public void build() {
    if (character == null) {
      return;
    }
    contactRefreshers.clear();
    boolean rk = character.getRuleOptions().isBookEnabled(RUNNER_COMPENDIUM);
    ContactActions actions = new ContactActions(character, host, this::build, rk);
    contactsContainer.setSpacing(CARD_GAP);
    contactsContainer.getChildren().setAll(new ContactCard(character, actions, wiring, contactRefreshers, rk));
    if (rk || !character.getEnemies().isEmpty()) {
      contactsContainer.getChildren().add(new EnemyCard(character, actions, wiring, contactRefreshers, rk));
    }
    contactsContainer.getChildren().add(new ReputationCard(character, host, wiring, contactRefreshers));
  }
}
