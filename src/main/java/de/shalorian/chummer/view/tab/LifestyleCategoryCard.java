package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.tab.LifestyleParts.blocked;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import de.shalorian.chummer.model.character.lifestyle.LifestyleHotel;
import de.shalorian.chummer.model.character.lifestyle.LifestylePoints;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.LockedValue;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.converter.DisplayStringConverter;
import de.shalorian.chummer.view.converter.LifestyleHotelStringConverter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Kategorien“ des erweiterten Lebensstils (RK S. 160–166): je Kategorie Stufe, LP und permanenter Kauf (S. 167),
 * im Kopf die Hotel-Vorlage (S. 166). Bei der Erschaffung wirkt jede Wahl sofort; in der Karriere ändert sie den
 * {@link LifestyleDraft}, unten stehen dessen Summe und „Lebensstil ändern“, das den ersten Monat bucht.
 */
final class LifestyleCategoryCard extends Card {

  private static final String NO_CHANGE = "Noch nichts geändert";
  private static final double GRADE_WIDTH = 160;

  private final @NonNull Character character;
  private final @NonNull Lifestyle lifestyle;
  private final @NonNull LifestyleActions actions;
  private final @Nullable LifestyleDraft draft;
  private final @NonNull List<Runnable> refreshers;
  private final @Nullable String lock;
  private final @NonNull Map<LifestyleCategory, ComboBox<LifestyleGrade>> boxes = new EnumMap<>(LifestyleCategory.class);

  /**
   * @param draft      Entwurf der Karriere, {@code null} bei der Erschaffung
   * @param refreshers ziehen Summe und LP nach, wenn sich der Entwurf ändert (auch durch die Lebensstilgaben)
   */
  LifestyleCategoryCard(@NonNull Character character, @NonNull Lifestyle lifestyle, @NonNull LifestyleActions actions,
      @Nullable LifestyleDraft draft, @NonNull List<Runnable> refreshers) {
    this.character = character;
    this.lifestyle = lifestyle;
    this.actions = actions;
    this.draft = draft;
    this.refreshers = refreshers;
    this.lock = character.getLifestyleLockReason(lifestyle);
    setKind(CardKind.SECTION);
    setTitle("Kategorien");
    setTrailing(hotel());
    DataGrid<LifestyleCategory> grid = new DataGrid<>(List.of(
        GridColumn.<LifestyleCategory>text("Kategorie", LifestyleCategory::getDisplayName).growing(),
        GridColumn.node("Stufe", this::grade),
        new GridColumn<>("LP", this::points, HPos.RIGHT, false),
        GridColumn.node("Permanent", this::permanent)));
    grid.show(List.of(LifestyleCategory.values()));
    getContent().add(grid);
    if (draft != null) {
      addChange(draft);
    }
  }

  private @NonNull LifestyleGrade gradeOf(@NonNull LifestyleCategory category) {
    return draft != null ? draft.grade(category) : lifestyle.getGrade(category);
  }

  /** Hotel-Vorlage (RK S. 166): setzt Sicherheit, Komfort, Grundversorgung und Wohngegend, Unterhaltung bleibt. */
  private @NonNull Node hotel() {
    ComboBox<LifestyleHotel> box = new ComboBox<>();
    box.getItems().setAll(LifestyleHotel.values());
    box.setPromptText("Hotel-Vorlage …");
    box.setConverter(new LifestyleHotelStringConverter());
    String problem = lock != null ? lock : lifestyle.getHotelProblem();
    if (problem != null) {
      // Deaktivierte Felder zeigen keinen Tooltip; der Grund hängt deshalb am Rahmen.
      box.setDisable(true);
      HBox wrapper = new HBox(box);
      Tooltip.install(wrapper, new Tooltip(problem));
      return wrapper;
    }
    box.setTooltip(new Tooltip("Kategorien nach RK S. 166; Unterhaltung kommt dazu"));
    box.valueProperty().addListener((_, _, hotel) -> {
      if (hotel == null) {
        return;
      }
      if (draft == null) {
        actions.applyHotel(lifestyle, hotel);
        return;
      }
      // Die Auswahllisten übernehmen die Stufen in den Entwurf und ziehen die Anzeigen nach.
      hotel.grades().forEach((category, grade) -> Objects.requireNonNull(boxes.get(category)).setValue(grade));
      // Zurück auf „Hotel-Vorlage …“, damit dieselbe Vorlage nach Handänderungen erneut greift.
      Platform.runLater(() -> box.setValue(null));
    });
    return box;
  }

  private @NonNull Node grade(@NonNull LifestyleCategory category) {
    String problem = lock != null ? lock : lifestyle.getCategoryChangeProblem(category);
    if (problem != null) {
      LockedValue locked = new LockedValue(problem);
      locked.show(gradeOf(category).getDisplayName());
      return locked;
    }
    ComboBox<LifestyleGrade> box = new ComboBox<>();
    boxes.put(category, box);
    box.getItems().setAll(LifestyleGrade.forCategory(category));
    box.setConverter(new DisplayStringConverter<>(LifestyleGrade::getDisplayName));
    box.setValue(gradeOf(category));
    // gleich breit in allen Zeilen, auch wenn die Stufen je Kategorie verschieden lang heißen
    box.setPrefWidth(GRADE_WIDTH);
    box.valueProperty().addListener((_, _, grade) -> {
      if (grade == null) {
        return;
      }
      if (draft == null) {
        actions.setGrade(lifestyle, category, grade);
      } else {
        draft.setGrade(category, grade);
        refreshers.forEach(Runnable::run);
      }
    });
    return box;
  }

  private @NonNull Node points(@NonNull LifestyleCategory category) {
    AppText points = AppText.numberSmall("");
    Runnable refresh = () -> points.setText(Numbers.integer(gradeOf(category).getPoints()));
    refreshers.add(refresh);
    refresh.run();
    return points;
  }

  /**
   * Permanenter Kauf einer Kategorie (RK S. 167): Schlüssel zum Kaufen; gekauft ein Etikett und Rücknahme (Erschaffung)
   * bzw. Verkauf (Karriere, GRW S. 312).
   */
  private @NonNull Node permanent(@NonNull LifestyleCategory category) {
    Integer bought = lifestyle.getPermanentCategories().get(category);
    if (bought == null) {
      int price = lifestyle.getCategoryPrice(category);
      return blocked(AppButton.icon(FontAwesomeSolid.KEY, "Permanent kaufen: %s; danach zählen ihre LP nicht mehr zu"
          .formatted(Numbers.nuyen(price)) + " den Monatskosten (RK S. 167)", () -> actions.buy(
              "Lebensstil „%s“: %s permanent gekauft".formatted(lifestyle.getName(), category.getDisplayName()), price,
              () -> lifestyle.buyPermanentCategory(category))).compact(),
          lifestyle.getCategoryPermanentProblem(category));
    }
    AppButton action = character.isCreated()
        ? blocked(AppButton.icon(FontAwesomeSolid.HAND_HOLDING_USD, "Verkaufen: Würfelsumme × 10 %% von %s (GRW S. 312)"
            .formatted(Numbers.nuyen(bought)), () -> actions.sell("%s (%s)".formatted(category.getDisplayName(),
                lifestyle.getName()), bought, () -> lifestyle.sellCategory(category))).compact(),
            lifestyle.getCategorySaleProblem(category))
        : AppButton.icon(FontAwesomeSolid.UNDO, "Kauf zurücknehmen, gekauft für %s".formatted(Numbers.nuyen(bought)),
            () -> actions.cancel(() -> lifestyle.cancelPermanentCategory(category))).compact();
    HBox box = new HBox(6, new Badge("gekauft", Tone.NEUTRAL), action);
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  /** Summe des Entwurfs und „Lebensstil ändern“ (gesperrt, solange nichts geändert ist). */
  private void addChange(@NonNull LifestyleDraft changes) {
    AppText sum = AppText.small("");
    AppButton change = AppButton.secondary("Lebensstil ändern", () -> actions.changeAdvanced(lifestyle, changes));
    Runnable refresh = () -> {
      int points = changes.points();
      int monthly = changes.monthlyCost();
      sum.setText("Neu: %s LP = %s im Monat (%s)".formatted(Numbers.integer(points), Numbers.nuyen(monthly),
          LifestylePoints.levelFor(points).getDisplayName()));
      if (changes.isUnchanged()) {
        change.block(NO_CHANGE);
      } else {
        change.unblock();
      }
    };
    refreshers.add(refresh);
    refresh.run();
    getActions().addAll(sum, change);
  }
}
