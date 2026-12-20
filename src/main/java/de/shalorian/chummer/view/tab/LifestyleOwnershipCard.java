package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.tab.LifestyleParts.blocked;
import static de.shalorian.chummer.view.tab.LifestyleParts.field;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.equipment.Availability;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.SegmentedControl;
import de.shalorian.chummer.view.component.Tone;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Besitz & Legalität“: permanenter Kauf des ganzen Lebensstils (GRW S. 312, ADR-078), bei der Erschaffung mit
 * Rücknahme, in der Karriere mit Verkauf; dazu Legalität, Verfügbarkeit (RK S. 167, Intervall GRW S. 358) und enthaltene
 * Fahrzeuge (RK S. 168), nur mit Runner-Kompendium oder schon illegalem Lebensstil.
 */
final class LifestyleOwnershipCard extends Card {

  private static final double FIELD_WIDTH = 220;
  private static final int COLUMNS = 2;

  private final @NonNull Character character;
  private final @NonNull Lifestyle lifestyle;
  private final @NonNull LifestyleActions actions;

  LifestyleOwnershipCard(@NonNull Character character, @NonNull Lifestyle lifestyle, @NonNull LifestyleActions actions,
      boolean rk) {
    this.character = character;
    this.lifestyle = lifestyle;
    this.actions = actions;
    setKind(CardKind.SECTION);
    setTitle("Besitz & Legalität");
    List<FormField> fields = new ArrayList<>();
    fields.add(permanent());
    if (rk || lifestyle.isIllegal()) {
      fields.add(legality());
      fields.add(availability());
      String vehicles = lifestyle.getVehicleNote();
      if (!vehicles.isEmpty()) {
        fields.add(field("Fahrzeuge", AppText.body(vehicles), ""));
      }
    }
    getContent().add(new AdaptiveGrid(FIELD_WIDTH, COLUMNS, fields.toArray(FormField[]::new)));
  }

  private @NonNull FormField permanent() {
    if (lifestyle.isPermanent()) {
      int price = lifestyle.getPurchasePrice();
      AppButton action = character.isCreated()
          ? blocked(AppButton.secondary("Verkaufen", () -> actions.sell("Lebensstil „%s“".formatted(
              lifestyle.getName()), price, lifestyle::sell)).withIcon(FontAwesomeSolid.HAND_HOLDING_USD),
              lifestyle.getSaleProblem())
          : AppButton.secondary("Kauf zurücknehmen", () -> actions.cancel(lifestyle::cancelPermanent))
              .withIcon(FontAwesomeSolid.UNDO);
      int free = lifestyle.getFreePurchaseNuyen();
      String freeText = free > 0 ? "; davon gratis " + Numbers.nuyen(free) : "";
      return field("Permanent", LifestyleParts.row(AppText.body("gekauft für " + Numbers.nuyen(price)), action),
          (character.isCreated() ? "Verkaufen: Würfelsumme × 10 % des Preises (GRW S. 312)"
              : "Ausbau kostet 100 × die Differenz der Monatskosten (Hausregel)") + freeText);
    }
    int price = lifestyle.getPermanentPrice();
    AppButton buy = blocked(AppButton.secondary("Permanent kaufen", () -> actions.buy(lifestyle,
        "Lebensstil „%s“ permanent gekauft".formatted(lifestyle.getName()), price, lifestyle::buyPermanent))
        .withIcon(FontAwesomeSolid.KEY), lifestyle.getPermanentProblem());
    return field("Permanent", LifestyleParts.row(AppText.body(Numbers.nuyen(price)), buy),
        "100 Monatskosten, danach keine Monatskosten mehr (GRW S. 312)");
  }

  /** Legal oder ohne SIN (RK S. 167); nur ein illegaler Lebensstil hat eine Verfügbarkeit. */
  private @NonNull FormField legality() {
    SegmentedControl<Boolean> legality = new SegmentedControl<>(List.of(false, true),
        illegal -> illegal ? "Ohne SIN" : "Legal");
    legality.select(lifestyle.isIllegal());
    String lock = character.getLifestyleLockReason(lifestyle);
    if (lock != null) {
      legality.setDisable(true);
      return field("Legalität", legality, lock);
    }
    legality.valueProperty().addListener((_, _, illegal) -> {
      if (illegal != null) {
        actions.setIllegal(lifestyle, illegal);
      }
    });
    return field("Legalität", legality, "");
  }

  /** Wert und Intervall, darunter der Rechenweg; bei der Erschaffung über 12 als Warnung (GRW S. 358). */
  private @NonNull FormField availability() {
    int availability = lifestyle.getAvailability();
    AppText value = AppText.body(availability == 0 ? "jederzeit"
        : "%s (%s)".formatted(Numbers.integer(availability), lifestyle.getAvailabilityInterval().getDisplayName()));
    if (!character.isCreated() && availability > Availability.MAX_AVAILABILITY_AT_CREATION) {
      value.setTone(Tone.WARNING);
    }
    String base = lifestyle.isIllegal()
        ? "Kategorien %s LP ÷ 2 = %s".formatted(Numbers.integer(lifestyle.getCategoryPoints()),
            Numbers.integer(lifestyle.getAvailabilityBase()))
        : "Legal: ohne Gaben jederzeit";
    return field("Verfügbarkeit", value, "%s, Gaben/Handicaps %s → %s (RK S. 167); Intervall nach dem Monatspreis aller"
        .formatted(base, Numbers.signed(lifestyle.getQualityPoints()), Numbers.integer(availability))
        + " LP (GRW S. 358)");
  }
}
