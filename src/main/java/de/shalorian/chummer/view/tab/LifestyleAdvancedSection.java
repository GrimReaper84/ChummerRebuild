package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.grid.GridSupport.useIcon;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_RANGE;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_VALUE;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_BTN_SECONDARY;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.equipment.Availability;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import de.shalorian.chummer.model.character.lifestyle.LifestyleHotel;
import de.shalorian.chummer.model.character.lifestyle.LifestylePoints;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityData;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityDataLoader;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.converter.LifestyleGradeStringConverter;
import de.shalorian.chummer.view.converter.LifestyleHotelStringConverter;
import de.shalorian.chummer.view.converter.LifestyleQualityListCell;
import de.shalorian.chummer.view.converter.LifestyleQualityStringConverter;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.LifestyleArrearsDialogController;
import de.shalorian.chummer.view.grid.GridSupport;
import de.shalorian.chummer.view.grid.RowControls;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.tbee.javafx.scene.layout.MigPane;

/**
 * Der erweiterte Teil des Lebensstil-Bereichs (RK S. 160–172, ADR-077): Auswahl einfach/erweitert, die fünf Kategorien,
 * Lebensstilgaben und -handicaps, die LP-Summe, Mitbewohner (auch einfach, GRW S. 312) und der Dialog für einen nicht
 * voll bezahlten Monat (S. 168). Bei der Erschaffung wirken Änderungen sofort; im Karrieremodus sammelt der Bereich sie
 * und bucht sie mit „Lebensstil ändern“ wie einen Stufenwechsel (erster Monat).
 */
final class LifestyleAdvancedSection {

  private static final PseudoClass BLOCKED = PseudoClass.getPseudoClass("blocked");
  private static final String SIMPLE = "Einfach (GRW)";
  private static final String ADVANCED = "Erweitert (RK)";
  private static final String RUNNER_COMPENDIUM = "RC";
  private static final String NO_CHANGE = "Noch nichts geändert";

  private final @NonNull CharacterTabHost host;
  private final @NonNull Lifestyle lifestyle;
  private final @NonNull LifestylePermanentSection permanent;
  private final @NonNull Runnable onChanged;

  /**
   * @param host      Dienste für Dialoge und Buchungen
   * @param lifestyle der angezeigte Lebensstil
   * @param permanent Kauf einzelner Kategorien (RK S. 167)
   * @param onChanged baut den Lebensstil-Bereich neu und meldet geänderte Kosten
   */
  LifestyleAdvancedSection(@NonNull CharacterTabHost host, @NonNull Lifestyle lifestyle,
      @NonNull LifestylePermanentSection permanent, @NonNull Runnable onChanged) {
    this.host = host;
    this.lifestyle = lifestyle;
    this.permanent = permanent;
    this.onChanged = onChanged;
  }

  /**
   * Auswahl einfach/erweitert, nur bei der Erschaffung (in der Karriere ändert „Lebensstil ändern“ mit Buchung) und nur
   * mit Runner-Kompendium oder schon erweitertem Lebensstil; nächste freie Zeile.
   */
  int addModeRow(@NonNull MigPane grid, int row, @NonNull Character character) {
    String problem = character.getLifestyleLockReason(lifestyle);
    if (character.isCreated()
        || (!lifestyle.isAdvanced() && !character.getRuleOptions().isBookEnabled(RUNNER_COMPENDIUM))) {
      return row;
    }
    ComboBox<String> box = new ComboBox<>();
    box.getItems().setAll(SIMPLE, ADVANCED);
    box.setValue(lifestyle.isAdvanced() ? ADVANCED : SIMPLE);
    box.valueProperty().addListener((_, _, value) -> {
      boolean advanced = ADVANCED.equals(value);
      if (advanced == lifestyle.isAdvanced()) {
        return;
      }
      if (!advanced && !lifestyle.getQualities().isEmpty() && !host.services().confirmYesNo("Lebensstil",
          "Zurück zum einfachen Lebensstil?", "Die Lebensstilgaben und -handicaps entfallen.")) {
        box.setValue(ADVANCED);
        return;
      }
      lifestyle.setAdvanced(advanced);
      onChanged.run();
    });
    Node control = box;
    if (problem != null) {
      box.setDisable(true);
      HBox wrapper = new HBox(box);
      Tooltip.install(wrapper, new Tooltip(problem));
      control = wrapper;
    }
    StreetGearTabBuilder.addLifestyleRow(grid, row, "Lebensstil:", control);
    return row + 1;
  }

  /**
   * Kategorien, Lebensstilgaben und Summe des erweiterten Lebensstils; im Karrieremodus mit „Lebensstil ändern“.
   * Ein Treuhandfonds sperrt alles mit Grund (RK S. 107). Gibt die nächste freie Zeile zurück.
   */
  int addAdvancedRows(@NonNull MigPane grid, int row, @NonNull Character character) {
    boolean career = character.isCreated();
    String lock = character.getLifestyleLockReason(lifestyle);
    Map<LifestyleCategory, LifestyleGrade> currentGrades = lifestyle.getGrades();
    Map<LifestyleCategory, LifestyleGrade> draftGrades = lifestyle.getGrades();
    List<LifestyleQualityData> draftQualities = new ArrayList<>(lifestyle.getQualities());
    Label sum = new Label();
    sum.getStyleClass().add(STYLE_ATTR_VALUE);
    Button change = new Button("Lebensstil ändern");
    change.getStyleClass().add(STYLE_BTN_SECONDARY);
    Runnable updateSum = () -> {
      int points = Lifestyle.pointsOf(draftGrades, draftQualities);
      int monthly = lifestyle.monthlyCostOf(draftGrades, draftQualities);
      sum.setText("%s LP = %s im Monat, %s am Tag (%s)".formatted(Numbers.integer(points), Numbers.nuyen(monthly),
          Numbers.nuyen(Lifestyle.dailyCostOf(monthly)), LifestylePoints.levelFor(points).getDisplayName()));
      boolean unchanged = draftGrades.equals(currentGrades) && draftQualities.equals(lifestyle.getQualities());
      change.pseudoClassStateChanged(BLOCKED, unchanged);
      change.setTooltip(unchanged ? new Tooltip(NO_CHANGE) : null);
    };

    Map<LifestyleCategory, ComboBox<LifestyleGrade>> boxes = new EnumMap<>(LifestyleCategory.class);
    String hotelLock = lock != null ? lock : lifestyle.getHotelProblem();
    StreetGearTabBuilder.addLifestyleRow(grid, row++, "Hotel:", locked(hotelBox(career, boxes), hotelLock));
    for (LifestyleCategory category : LifestyleCategory.values()) {
      ComboBox<LifestyleGrade> box = new ComboBox<>();
      boxes.put(category, box);
      box.getItems().setAll(LifestyleGrade.forCategory(category));
      box.setConverter(new LifestyleGradeStringConverter());
      box.setValue(lifestyle.getGrade(category));
      box.valueProperty().addListener((_, _, grade) -> {
        if (grade == null) {
          return;
        }
        if (career) {
          draftGrades.put(category, grade);
          updateSum.run();
        } else {
          lifestyle.setGrade(category, grade);
          onChanged.run();
        }
      });
      String categoryLock = lock != null ? lock : lifestyle.getCategoryChangeProblem(category);
      HBox line = new HBox(8, locked(box, categoryLock), permanent.categoryControl(character, category));
      line.setAlignment(Pos.CENTER_LEFT);
      StreetGearTabBuilder.addLifestyleRow(grid, row++, category.getDisplayName() + ":", line);
    }

    VBox qualityList = new VBox(4);
    renderQualities(qualityList, draftQualities, lock, career, updateSum);
    StreetGearTabBuilder.addLifestyleRow(grid, row++, "Gaben/Handicaps:", qualityList);
    Node picker = qualityPicker(draftQualities, career, () -> {
      renderQualities(qualityList, draftQualities, null, career, updateSum);
      updateSum.run();
    });
    if (lock != null) {
      picker.setDisable(true);
      HBox wrapper = new HBox(picker);
      Tooltip.install(wrapper, new Tooltip(lock));
      picker = wrapper;
    }
    StreetGearTabBuilder.addLifestyleRow(grid, row++, "", picker);
    if (career) {
      change.setOnAction(_ -> {
        if (draftGrades.equals(currentGrades) && draftQualities.equals(lifestyle.getQualities())) {
          host.services().warn("Lebensstil", NO_CHANGE + ".");
        } else {
          changeInCareer(character, draftGrades, draftQualities);
        }
      });
      HBox sumRow = new HBox(8, sum, change);
      sumRow.setAlignment(Pos.CENTER_LEFT);
      StreetGearTabBuilder.addLifestyleRow(grid, row++, "Summe:", sumRow);
    } else {
      StreetGearTabBuilder.addLifestyleRow(grid, row++, "Summe:", sum);
    }
    updateSum.run();
    return row;
  }

  /**
   * Hotel-Vorlage (RK S. 166): setzt Sicherheit, Komfort, Grundversorgung und Wohngegend, Unterhaltung bleibt. Bei der
   * Erschaffung direkt, in der Karriere in die Kategorie-Auswahl wie eine Handänderung.
   */
  private @NonNull ComboBox<LifestyleHotel> hotelBox(boolean career,
      @NonNull Map<LifestyleCategory, ComboBox<LifestyleGrade>> boxes) {
    ComboBox<LifestyleHotel> box = new ComboBox<>();
    box.getItems().setAll(LifestyleHotel.values());
    box.setPromptText("Vorlage wählen …");
    box.setConverter(new LifestyleHotelStringConverter());
    box.setTooltip(new Tooltip("Kategorien nach RK S. 166; Unterhaltung kommt dazu"));
    box.valueProperty().addListener((_, _, hotel) -> {
      if (hotel == null) {
        return;
      }
      if (career) {
        hotel.grades().forEach((category, grade) -> Objects.requireNonNull(boxes.get(category)).setValue(grade));
        // Zurück auf „Vorlage wählen …“, damit dieselbe Vorlage nach Handänderungen erneut greift.
        Platform.runLater(() -> box.setValue(null));
      } else {
        lifestyle.applyHotel(hotel);
        onChanged.run();
      }
    });
    return box;
  }

  /**
   * Legalität, Verfügbarkeit (RK S. 167, Intervall GRW S. 358) und enthaltene Fahrzeuge (RK S. 168), in beiden Modi und
   * nur mit Runner-Kompendium (oder schon gesetztem Schalter); nächste freie Zeile.
   */
  int addAvailabilityRows(@NonNull MigPane grid, int row, @NonNull Character character) {
    if (!character.getRuleOptions().isBookEnabled(RUNNER_COMPENDIUM) && !lifestyle.isIllegal()) {
      return row;
    }
    CheckBox illegal = new CheckBox("nicht legal / ohne SIN");
    illegal.setSelected(lifestyle.isIllegal());
    illegal.setTooltip(new Tooltip("Verfügbarkeit: halbe Kategorie-LP plus Gaben minus Handicaps (RK S. 167)"));
    illegal.selectedProperty().addListener((_, _, value) -> {
      lifestyle.setIllegal(value);
      onChanged.run();
    });
    String lock = character.getLifestyleLockReason(lifestyle);
    Node control = illegal;
    if (lock != null) {
      illegal.setDisable(true);
      HBox wrapper = new HBox(illegal);
      Tooltip.install(wrapper, new Tooltip(lock));
      control = wrapper;
    }
    StreetGearTabBuilder.addLifestyleRow(grid, row++, "Legalität:", control);

    int availability = lifestyle.getAvailability();
    Label value = new Label(availability == 0 ? "jederzeit"
        : "%d (%s)".formatted(availability, lifestyle.getAvailabilityInterval().getDisplayName()));
    GridSupport.setWarnStyle(value, !character.isCreated()
        && availability > Availability.MAX_AVAILABILITY_AT_CREATION);
    value.setTooltip(new Tooltip(availabilityText(availability)));
    StreetGearTabBuilder.addLifestyleRow(grid, row++, "Verfügbarkeit:", value);

    String vehicles = lifestyle.getVehicleNote();
    if (!vehicles.isEmpty()) {
      Label note = new Label(vehicles);
      note.setWrapText(true);
      StreetGearTabBuilder.addLifestyleRow(grid, row++, "Fahrzeuge:", note);
    }
    return row;
  }

  /** Rechenweg der Verfügbarkeit für den Tooltip. */
  private @NonNull String availabilityText(int availability) {
    String base = lifestyle.isIllegal()
        ? "Kategorien %d LP ÷ 2 = %d".formatted(lifestyle.getCategoryPoints(), lifestyle.getAvailabilityBase())
        : "Legal: ohne Gaben jederzeit";
    String text = "%s, Gaben/Handicaps %s → %d (RK S. 167)".formatted(base,
        Numbers.signed(lifestyle.getQualityPoints()), availability);
    return text + "\nIntervall %s nach dem Monatspreis aller LP (GRW S. 358)".formatted(
        lifestyle.getAvailabilityInterval().getDisplayName());
  }

  private void renderQualities(@NonNull VBox list, @NonNull List<LifestyleQualityData> qualities,
      @Nullable String lock, boolean career, @NonNull Runnable updateSum) {
    list.getChildren().clear();
    if (qualities.isEmpty()) {
      Label none = new Label("keine");
      none.getStyleClass().add(STYLE_ATTR_RANGE);
      list.getChildren().add(none);
    }
    for (LifestyleQualityData quality : List.copyOf(qualities)) {
      Label name = new Label(LifestyleQualityStringConverter.text(quality));
      name.setTooltip(new Tooltip("RK S. %d: %s".formatted(quality.page(), quality.note())));
      Button remove = new Button();
      remove.getStyleClass().add(STYLE_BTN_SECONDARY);
      useIcon(remove, FontAwesomeSolid.TRASH);
      if (lock != null) {
        block(remove, lock);
      } else {
        remove.setOnAction(_ -> {
          qualities.remove(quality);
          if (career) {
            renderQualities(list, qualities, null, true, updateSum);
            updateSum.run();
          } else {
            lifestyle.removeQuality(quality);
            onChanged.run();
          }
        });
      }
      HBox line = new HBox(8, name, remove);
      line.setAlignment(Pos.CENTER_LEFT);
      list.getChildren().add(line);
    }
  }

  /** Auswahl einer Lebensstilgabe (alphabetisch, mit LP) und „Hinzufügen“; Gründe aus {@link Lifestyle}. */
  private @NonNull Node qualityPicker(@NonNull List<LifestyleQualityData> draft,
      boolean career, @NonNull Runnable afterCareerAdd) {
    ComboBox<LifestyleQualityData> box = new ComboBox<>();
    box.getItems().setAll(LifestyleQualityDataLoader.getAll().values().stream()
        .sorted(Comparator.comparing(LifestyleQualityData::name)).toList());
    box.setConverter(new LifestyleQualityStringConverter());
    box.setCellFactory(_ -> new LifestyleQualityListCell());
    box.setPromptText("Gabe oder Handicap wählen");
    Button add = new Button("Hinzufügen");
    add.getStyleClass().add(STYLE_BTN_SECONDARY);
    useIcon(add, FontAwesomeSolid.PLUS);
    add.setOnAction(_ -> {
      LifestyleQualityData chosen = box.getValue();
      if (chosen == null) {
        return;
      }
      String problem = career ? Lifestyle.qualityProblem(draft, chosen) : lifestyle.getQualityProblem(chosen);
      if (problem != null) {
        host.services().warn("Lebensstilgabe", problem);
        return;
      }
      if (career) {
        draft.add(chosen);
        afterCareerAdd.run();
      } else {
        lifestyle.addQuality(chosen);
        onChanged.run();
      }
    });
    HBox row = new HBox(8, box, add);
    row.setAlignment(Pos.CENTER_LEFT);
    return row;
  }


  /** Bucht den ersten Monat des geänderten Lebensstils (wie ein Stufenwechsel, Plan 5a) und übernimmt die Änderung. */
  private void changeInCareer(@NonNull Character character, @NonNull Map<LifestyleCategory, LifestyleGrade> grades,
      @NonNull List<LifestyleQualityData> qualities) {
    int cost = lifestyle.monthlyCostOf(grades, qualities);
    String label = "Lebensstil geändert, %s LP (1. Monat)".formatted(
        Numbers.integer(Lifestyle.pointsOf(grades, qualities)));
    if (cost == 0) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
    } else if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, cost)) {
      return;
    }
    character.changeLifestyleAdvanced(lifestyle, grades, qualities);
    onChanged.run();
  }

  /** Mitbewohner bzw. Abhängige (+10 % je Person, GRW S. 312, RK S. 167), in beiden Modi; nächste freie Zeile. */
  int addRoommatesRow(@NonNull MigPane grid, int row, @NonNull Character character) {
    Button minus = RowControls.minusButton();
    Label value = new Label(String.valueOf(lifestyle.getRoommates()));
    value.getStyleClass().add(STYLE_ATTR_VALUE);
    Button plus = RowControls.plusButton();
    String lock = lifestyle.getChangeProblem();
    if (lock != null) {
      block(minus, lock);
      block(plus, lock);
    } else {
      if (lifestyle.getRoommates() == 0) {
        block(minus, "Keine Mitbewohner");
      } else {
        minus.setOnAction(_ -> changeRoommates(character, lifestyle.getRoommates() - 1));
      }
      plus.setOnAction(_ -> changeRoommates(character, lifestyle.getRoommates() + 1));
    }
    Label hint = new Label("je Person +%d %%".formatted(Lifestyle.PERCENT_PER_ROOMMATE));
    hint.getStyleClass().add(STYLE_ATTR_RANGE);
    HBox box = new HBox(6, minus, value, plus, hint);
    box.setAlignment(Pos.CENTER_LEFT);
    Tooltip.install(box, new Tooltip("Mitbewohner oder Abhängige: Grundkosten +10 % je Person (GRW S. 312, RK S. 167)"));
    StreetGearTabBuilder.addLifestyleRow(grid, row, "Mitbewohner:", box);
    return row + 1;
  }

  /**
   * Setzt die Mitbewohner. In der Karriere ändert das die Kosten ab dem nächsten Monat; ein Log-Eintrag ohne Betrag hält
   * die Änderung fest und macht sie rückgängig machbar (ADR-058).
   */
  private void changeRoommates(@NonNull Character character, int roommates) {
    if (character.isCreated()) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, "Lebensstil: Mitbewohner %d → %d"
          .formatted(lifestyle.getRoommates(), roommates), 0);
    }
    lifestyle.setRoommates(roommates);
    onChanged.run();
  }

  /**
   * Monat nicht voll bezahlt (RK S. 168): Dialog, dann Buchung des gezahlten Betrags samt Ergebnis (vor der Änderung,
   * Rückgängig) und Anwenden.
   */
  void openArrearsDialog(@NonNull Character character, @NonNull String interestText) {
    try {
      DialogHandle dialog = host.services().openDialog("LifestyleArrearsDialog.fxml", "Monat nicht voll bezahlt");
      LifestyleArrearsDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.prefill(character, lifestyle);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(r -> {
        String lowered = r.targets().isEmpty() ? "keine Kategorie gesenkt" : "gesenkt: " + String.join(", ",
            r.targets().entrySet().stream().map(e -> "%s %s → %s".formatted(e.getKey().getDisplayName(),
                lifestyle.getGrade(e.getKey()).getDisplayName(), e.getValue().getDisplayName())).toList());
        String label = "Lebensstil teilweise bezahlt (%d von %d LP), %d Erfolge, %s, Schuld +%s%s".formatted(
            r.arrears().paidPoints(), r.arrears().paidPoints() + r.arrears().unpaidPoints(), r.successes(), lowered,
            Numbers.nuyen(r.arrears().debtAdded()), interestText);
        if (r.arrears().paid() == 0) {
          host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
        } else if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, r.arrears().paid())) {
          return;
        }
        character.lapseLifestyleMonth(lifestyle, r.arrears(), r.targets());
        onChanged.run();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  static @NonNull Node locked(@NonNull ComboBox<?> box, @Nullable String lock) {
    if (lock == null) {
      return box;
    }
    box.setDisable(true);
    HBox wrapper = new HBox(box);
    Tooltip.install(wrapper, new Tooltip(lock));
    return wrapper;
  }

  private void block(@NonNull Button button, @NonNull String reason) {
    host.services().block(button, "Lebensstil", reason);
  }
}
