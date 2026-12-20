package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.tab.LifestyleParts.blocked;
import static de.shalorian.chummer.view.tab.LifestyleParts.field;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.LockedValue;
import de.shalorian.chummer.view.component.SegmentedControl;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import de.shalorian.chummer.view.converter.DisplayStringConverter;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Unterkunft & Zahlung“: Art einfach/erweitert (Erschaffung, mit RK; in der Karriere nur „Auf erweitert
 * umstellen“, ADR-089), Stufe (GRW S. 111), Monate im Voraus
 * (Erschaffung) und Mitbewohner (+10 % je Person, GRW S. 312, RK S. 167). In der Karriere „Monat bezahlen“ und „Stufe
 * wechseln“ (GRW S. 310), mit der Regel-Einstellung für versäumte Zahlungen „Monat aussetzen“ (GRW S. 312) bzw. „Nicht
 * voll bezahlt“ (RK S. 168, ADR-061). Beim erweiterten Lebensstil übernimmt die Karte „Kategorien“ die Stufe.
 */
final class LifestyleHousingCard extends Card {

  private static final double FIELD_WIDTH = 200;
  private static final int COLUMNS = 2;
  /** Weder Monate im Voraus noch Mitbewohner haben eine Obergrenze. */
  private static final int UNLIMITED = Integer.MAX_VALUE;

  private final @NonNull Character character;
  private final @NonNull Lifestyle lifestyle;
  private final @NonNull LifestyleActions actions;

  LifestyleHousingCard(@NonNull Character character, @NonNull Lifestyle lifestyle, @NonNull LifestyleActions actions,
      boolean rk) {
    this.character = character;
    this.lifestyle = lifestyle;
    this.actions = actions;
    setKind(CardKind.SECTION);
    setTitle("Unterkunft & Zahlung");
    boolean career = character.isCreated();
    List<FormField> fields = new ArrayList<>();
    if (!career && (rk || lifestyle.isAdvanced())) {
      fields.add(mode());
    } else if (career && rk && !lifestyle.isAdvanced()) {
      fields.add(switchToAdvanced());
    }
    if (!lifestyle.isAdvanced()) {
      fields.add(level(career));
    }
    if (!career) {
      fields.add(months());
    }
    fields.add(roommates());
    getContent().add(new AdaptiveGrid(FIELD_WIDTH, COLUMNS, fields.toArray(FormField[]::new)));
    String note = character.getLifestyleCostNote();
    if (!note.isEmpty()) {
      // Gaben wie Ogermagen ändern die Kosten (RK S. 121); die Seite wird bei Gabenwechsel neu gebaut
      getContent().add(AppText.small("Monatskosten mit Gaben: " + note));
    }
    if (career) {
      addPayment();
    }
  }

  /** Einfach (GRW) oder erweitert (RK S. 160); in der Karriere ändert „Lebensstil ändern“ mit Buchung. */
  private @NonNull FormField mode() {
    SegmentedControl<Boolean> mode = new SegmentedControl<>(List.of(false, true),
        advanced -> advanced ? "Erweitert (RK)" : "Einfach (GRW)");
    mode.select(lifestyle.isAdvanced());
    String lock = character.getLifestyleLockReason(lifestyle);
    if (lock != null) {
      mode.setDisable(true);
      return field("Art", mode, lock);
    }
    mode.valueProperty().addListener((_, _, advanced) -> {
      if (advanced != null) {
        actions.setAdvanced(lifestyle, advanced);
      }
    });
    return field("Art", mode, "");
  }

  /** Karriere: einfacher Lebensstil wird ohne Kosten erweitert; zurück geht nicht (Hausregel ADR-089). */
  private @NonNull FormField switchToAdvanced() {
    AppButton button = blocked(AppButton.secondary("Auf erweitert umstellen",
        () -> actions.switchToAdvanced(lifestyle)), character.getLifestyleAdvancedSwitchProblem(lifestyle));
    return field("Art", button, "Einfach (GRW); erweitert übernehmen die Kategorien die Stufe (RK S. 160)");
  }

  /** Stufe: bei der Erschaffung wirkt die Wahl sofort, in der Karriere erst „Stufe wechseln“ (bucht den ersten Monat). */
  private @NonNull FormField level(boolean career) {
    String lock = character.getLifestyleLockReason(lifestyle);
    if (lock != null) {
      LockedValue locked = new LockedValue(lock);
      locked.show(lifestyle.getLevel().getDisplayName());
      return field("Stufe", locked, "");
    }
    ComboBox<LifestyleLevel> box = new ComboBox<>();
    box.getItems().setAll(LifestyleLevel.values());
    box.setConverter(new DisplayStringConverter<>(level -> "%s (%s)".formatted(level.getDisplayName(),
        Numbers.nuyen(lifestyle.monthlyCostOf(level)))));
    box.setValue(lifestyle.getLevel());
    if (!career) {
      box.valueProperty().addListener((_, _, level) -> {
        if (level != null) {
          actions.setLevel(lifestyle, level);
        }
      });
      return field("Stufe", box, "");
    }
    AppButton change = AppButton.secondary("Stufe wechseln", () -> {
      LifestyleLevel target = box.getValue();
      if (target != null && target != lifestyle.getLevel()) {
        actions.changeLevel(lifestyle, target);
      }
    });
    change.block("Erst eine andere Stufe wählen");
    box.valueProperty().addListener((_, _, level) -> {
      if (level == null || level == lifestyle.getLevel()) {
        change.block("Erst eine andere Stufe wählen");
      } else {
        change.unblock();
      }
    });
    return field("Stufe", LifestyleParts.row(box, change), lifestyle.isPermanent()
        ? "Ausbau kostet 100 × die Differenz der Monatskosten, Senken erstattet nichts (Hausregel)"
        : "Bucht den ersten Monat der neuen Stufe");
  }

  /** Im Voraus bezahlte Monate (GRW S. 111), mindestens einer. */
  private @NonNull FormField months() {
    String lock = lifestyle.getMonthsProblem();
    if (lock != null) {
      return field("Monate im Voraus", lockedNumber(lock,
          lifestyle.isPermanent() ? Numbers.NO_VALUE : Numbers.integer(lifestyle.getMonths())), "");
    }
    Stepper stepper = new Stepper();
    stepper.show(StepperState.of(lifestyle.getMonths(), Lifestyle.MIN_MONTHS, UNLIMITED));
    stepper.setOnIncrease(() -> actions.changeMonths(lifestyle, 1));
    stepper.setOnDecrease(() -> actions.changeMonths(lifestyle, -1));
    return field("Monate im Voraus", stepper, "");
  }

  private @NonNull FormField roommates() {
    String hint = "Je Person +%d %% (GRW S. 312)".formatted(Lifestyle.PERCENT_PER_ROOMMATE)
        + (lifestyle.isOwned() ? "; auf Gekauftem mit Aufpreis" : "");
    Stepper stepper = new Stepper();
    stepper.show(StepperState.of(lifestyle.getRoommates(), 0, UNLIMITED));
    stepper.setOnIncrease(() -> actions.changeRoommates(lifestyle, 1));
    stepper.setOnDecrease(() -> actions.changeRoommates(lifestyle, -1));
    return field("Mitbewohner", stepper, hint);
  }

  private static @NonNull Region lockedNumber(@NonNull String lock, @NonNull String value) {
    LockedValue locked = new LockedValue(lock);
    locked.show(value);
    return locked;
  }

  /** „Monat bezahlen“ im Kopf; mit versäumten Zahlungen daneben „Monat aussetzen“ bzw. „Nicht voll bezahlt“. */
  private void addPayment() {
    String lock = lifestyle.getMonthsProblem();
    String free = lifestyle.getMonthlyCost() == 0 ? "Der Lebensstil kostet nichts im Monat" : null;
    String problem = lock != null ? lock : free;
    AppButton pay = blocked(AppButton.secondary("Monat bezahlen", () -> actions.payMonth(lifestyle))
        .withIcon(FontAwesomeSolid.MONEY_BILL), problem);
    if (!character.getRuleOptions().isMissedLifestylePayments()) {
      setTrailing(pay);
      getContent().add(AppText.small("Versäumte Zahlungen regelt der Spielleiter (GRW S. 312)."));
      return;
    }
    AppButton skip = blocked(lifestyle.isAdvanced()
        ? AppButton.secondary("Nicht voll bezahlt", () -> actions.payPartly(lifestyle))
        : AppButton.secondary("Monat aussetzen", () -> actions.skipMonth(lifestyle)), problem);
    getActions().addAll(skip, pay);
    getContent().add(AppText.small(lifestyle.isAdvanced()
        ? "„Nicht voll bezahlt“ folgt RK S. 168: unbezahlte LP × 2 Würfel, jeder Erfolg senkt den Lebensstil um 1 LP."
        : "„Monat aussetzen“ würfelt nach GRW S. 312: Ein Wurf bis zur Zahl der ausgesetzten Monate in Folge senkt den"
        + " Lebensstil um eine Stufe, ein Monat der alten Stufe wird Schuld."));
  }
}
