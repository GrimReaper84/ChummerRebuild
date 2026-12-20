package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.Banner;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Seite „Lebensstil“ (ADR-088): oben die Lebensstile (mehrere nur mit RK, S. 167), darunter Kennzahlen, „Unterkunft &
 * Zahlung“, beim erweiterten Lebensstil „Kategorien“ und „Lebensstilgaben“ (RK S. 160–172), „Besitz & Legalität“, in
 * der Karriere „Schulden“ und bei der Erschaffung „Startkapital“. Jede Änderung baut die Seite neu und meldet die
 * geänderten Kosten; nur der Entwurf des erweiterten Lebensstils in der Karriere zieht seine Anzeigen über Refresher
 * nach.
 */
public final class LifestyleTabBuilder {

  private static final String RUNNER_COMPENDIUM = "RC";
  private static final int CARD_GAP = 16;

  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  /** Der gewählte Lebensstil; fehlt er im Charakter, gilt der Hauptlebensstil. */
  private @Nullable Lifestyle selected;

  public LifestyleTabBuilder(@NonNull VBox container, @NonNull CharacterTabHost host) {
    this.container = container;
    this.host = host;
  }

  /** Baut die Seite für {@code character} neu auf. */
  public void build(@NonNull Character character) {
    List<Lifestyle> lifestyles = character.getEquipment().getLifestyles();
    Lifestyle lifestyle = lifestyles.stream().filter(l -> l.equals(selected)).findFirst()
        .orElse(character.getEquipment().getMainLifestyle());
    selected = lifestyle;
    boolean rk = character.getRuleOptions().isBookEnabled(RUNNER_COMPENDIUM);
    LifestyleActions actions = new LifestyleActions(character, host, l -> select(character, l), () -> {
      build(character);
      host.onNuyenSpentChanged();
    });
    container.setSpacing(CARD_GAP);
    container.getChildren().setAll(new LifestyleSwitcherCard(character, lifestyle, actions, l -> select(character, l)),
        new LifestyleSummary(character, lifestyle));
    LifestyleLevel funded = character.getTrustFundLevel();
    if (funded != null && lifestyle.equals(character.getEquipment().getMainLifestyle())) {
      container.getChildren().add(Banner.info(
          "Ein Treuhandfonds bezahlt den Lebensstil %s dauerhaft, dazu %s Taschengeld im Monat (RK S. 107).".formatted(
              funded.getDisplayName(), Numbers.nuyen(character.getTrustFundAllowance()))));
    }
    container.getChildren().add(new LifestyleHousingCard(character, lifestyle, actions, rk));
    if (lifestyle.isAdvanced()) {
      LifestyleDraft draft = character.isCreated() ? new LifestyleDraft(lifestyle) : null;
      List<Runnable> refreshers = new ArrayList<>();
      container.getChildren().addAll(new LifestyleCategoryCard(character, lifestyle, actions, draft, refreshers),
          new LifestyleQualityCard(character, lifestyle, actions, draft, refreshers));
    }
    container.getChildren().add(new LifestyleOwnershipCard(character, lifestyle, actions, rk));
    if (LifestyleDebtCard.isNeeded(character, lifestyle)) {
      container.getChildren().add(new LifestyleDebtCard(character, lifestyle, actions));
    }
    if (!character.isCreated()) {
      container.getChildren().add(new LifestyleStartCard(character, lifestyle));
    }
  }

  private void select(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    selected = lifestyle;
    build(character);
  }
}
