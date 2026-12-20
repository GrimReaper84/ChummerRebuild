package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.tab.LifestyleParts.field;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.FormField;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;

/**
 * Karte „Schulden“ (Karriere): Rückstand und Schulden des Lebensstils (GRW S. 312, RK S. 168) sowie die Restschuld aus
 * Verschuldet (RK S. 116), je mit Tilgung. Nur sichtbar, wenn es etwas davon gibt ({@link #isNeeded}).
 */
final class LifestyleDebtCard extends Card {

  private static final double FIELD_WIDTH = 220;
  private static final int COLUMNS = 2;

  LifestyleDebtCard(@NonNull Character character, @NonNull Lifestyle lifestyle, @NonNull LifestyleActions actions) {
    setKind(CardKind.SECTION);
    setTitle("Schulden");
    List<FormField> fields = new ArrayList<>();
    int missed = lifestyle.getMissedMonths();
    if (missed > 0) {
      fields.add(field("Rückstand", AppText.body("%s %s in Folge".formatted(Numbers.integer(missed),
          missed == 1 ? "Monat" : "Monate")), ""));
    }
    if (lifestyle.getDebt() > 0) {
      fields.add(field("Lebensstil", LifestyleParts.row(AppText.body(Numbers.nuyen(lifestyle.getDebt())),
          AppButton.secondary("Schulden tilgen", () -> actions.payDebt(lifestyle))),
          lifestyle.getGradesBeforeArrears() != null ? "Stellt den Lebensstil von vor dem Verzug wieder her (RK S. 168)"
              : ""));
    }
    if (character.getQualityDebt() > 0) {
      fields.add(field("Verschuldet", LifestyleParts.row(AppText.body(Numbers.nuyen(character.getQualityDebt())),
          AppButton.secondary("Tilgen", actions::payQualityDebt)),
          "Je Lebensstil-Monat kommen 10 % Zinsen dazu (RK S. 116)"));
    }
    getContent().add(new AdaptiveGrid(FIELD_WIDTH, COLUMNS, fields.toArray(FormField[]::new)));
  }

  /** Ob es in der Karriere Rückstand oder Schulden gibt. */
  static boolean isNeeded(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    return character.isCreated()
        && (lifestyle.getMissedMonths() > 0 || lifestyle.getDebt() > 0 || character.getQualityDebt() > 0);
  }
}
