package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.tab.LifestyleParts.blocked;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.SegmentedControl;
import java.util.List;
import java.util.function.Consumer;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Lebensstile“: je Lebensstil ein Chip, der Hauptlebensstil gekennzeichnet (mehrere nur mit RK, S. 167), dazu
 * Anlegen, Umbenennen, „Zum Hauptlebensstil“ und Entfernen, gesperrt jeweils mit Grund.
 */
final class LifestyleSwitcherCard extends Card {

  LifestyleSwitcherCard(@NonNull Character character, @NonNull Lifestyle selected, @NonNull LifestyleActions actions,
      @NonNull Consumer<Lifestyle> select) {
    setKind(CardKind.SECTION);
    setTitle("Lebensstile");
    List<Lifestyle> lifestyles = character.getEquipment().getLifestyles();
    Lifestyle main = character.getEquipment().getMainLifestyle();
    SegmentedControl<Lifestyle> chips = new SegmentedControl<>(lifestyles,
        lifestyle -> lifestyle.getName() + (lifestyle.equals(main) ? " · Haupt" : "")).asChips();
    chips.select(selected);
    chips.valueProperty().addListener((_, _, lifestyle) -> {
      if (lifestyle != null && !lifestyle.equals(selected)) {
        select.accept(lifestyle);
      }
    });
    getContent().addAll(chips, LifestyleParts.row(
        blocked(AppButton.secondary("Lebensstil", actions::add).withIcon(FontAwesomeSolid.PLUS),
            character.getAddLifestyleProblem()),
        AppButton.secondary("Umbenennen", () -> actions.rename(selected)).withIcon(FontAwesomeSolid.PEN),
        blocked(AppButton.secondary("Zum Hauptlebensstil", () -> actions.makeMain(selected))
            .withIcon(FontAwesomeSolid.STAR), character.getMainLifestyleProblem(selected)),
        blocked(AppButton.secondary("Entfernen", () -> actions.remove(selected)).withIcon(FontAwesomeSolid.TRASH),
            character.getRemoveLifestyleProblem(selected))),
        AppText.small("Der Hauptlebensstil bestimmt Startkapital (GRW S. 114) und Treuhandfonds (RK S. 107); weitere"
            + " Lebensstile, z.B. einen Unterschlupf, gibt es mit dem Runner-Kompendium (RK S. 167)."));
  }
}
