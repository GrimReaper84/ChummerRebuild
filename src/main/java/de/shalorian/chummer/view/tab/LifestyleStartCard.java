package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import org.jspecify.annotations.NonNull;

/**
 * Karte „Startkapital“ (Erschaffung): Startkapital-Wurf des Hauptlebensstils (GRW S. 114) bzw. der Hinweis darauf und
 * das Startgeld aus Verschuldet (RK S. 116).
 */
final class LifestyleStartCard extends Card {

  LifestyleStartCard(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    setKind(CardKind.SECTION);
    setTitle("Startkapital");
    if (lifestyle.equals(character.getEquipment().getMainLifestyle())) {
      LifestyleLevel level = lifestyle.getLevel();
      getContent().add(AppText.body("Wurf: %s%dW6 × %s".formatted(lifestyle.isAdvanced()
          ? level.getDisplayName() + ", " : "", level.getDice(), SpendCurrency.NUYEN.formatAmount(level.getMultiplier()))));
      getContent().add(AppText.small(
          "Die Stufe bestimmt beim Abschluss den Startkapital-Wurf; nicht ausgegebene Ressourcen verfallen (GRW S. 114)."));
    } else {
      getContent().add(AppText.small("Den Startkapital-Wurf bestimmt der Hauptlebensstil (GRW S. 114)."));
    }
    if (character.getDebtStartingNuyen() > 0) {
      getContent().add(AppText.body("Verschuldet: +%s Startgeld, Schulden ab Abschluss %s (RK S. 116)".formatted(
          Numbers.nuyen(character.getDebtStartingNuyen()), Numbers.nuyen(character.getQualityDebt()))));
    }
  }
}
