package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.grid.GridSupport.addRowCells;
import static de.shalorian.chummer.view.grid.GridSupport.withRightFiller;
import static de.shalorian.chummer.view.grid.StyleClasses.MIGPANE_HIDEMODE_3;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_BP;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_GRID;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_NAME;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_RANGE;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_VALUE;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_BTN_SECONDARY;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.model.character.lifestyle.MissedPaymentResult;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.converter.LifestyleLevelStringConverter;
import de.shalorian.chummer.view.dialog.DialogButtons;
import de.shalorian.chummer.view.grid.RowControls;
import java.util.concurrent.ThreadLocalRandom;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.tbee.javafx.scene.layout.MigPane;

/**
 * Baut die Ausrüstungsbereiche Lebensstil, Rüstung, Waffen und Ausrüstung (ursprünglich der Tab
 * {@code tabStreetGearTabs} aus {@code frmCreate.Designer.cs}; die Rüstung baut {@link ArmorTabBuilder}, die Waffen
 * {@link WeaponTabBuilder}, die Ausrüstung {@link GearTabBuilder}).
 * Die Unter-Tabs werden bei jeder Änderung komplett neu aufgebaut; die Rüstungs-Kopfzeile
 * (Konstitution) und die Waffenwerte (Stärke, Fertigkeiten) hängen zusätzlich am Charakter und werden
 * deshalb über {@link #refresh()} beim Refresh des {@code CharacterViewController} nachgezogen. Alles
 * außerhalb dieses Tabs erreicht der Builder ausschließlich über den {@link CharacterTabHost}.
 */
public final class StreetGearTabBuilder {

  private static final PseudoClass BLOCKED = PseudoClass.getPseudoClass("blocked");
  private static final String TRUST_FUND_REASON = "Bezahlt der Treuhandfonds (RK S. 107)";


  private final @NonNull VBox lifestyleContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull WeaponTabBuilder weaponTab;
  private final @NonNull GearTabBuilder gearTab;
  private final @NonNull ArmorTabBuilder armorTab;

  public StreetGearTabBuilder(@NonNull VBox lifestyleContainer, @NonNull VBox armorContainer,
      @NonNull VBox weaponContainer, @NonNull VBox gearContainer, @NonNull CharacterTabHost host) {
    this.lifestyleContainer = lifestyleContainer;
    this.armorTab = new ArmorTabBuilder(armorContainer, host);
    this.host = host;
    this.weaponTab = new WeaponTabBuilder(weaponContainer, host);
    this.gearTab = new GearTabBuilder(gearContainer, host);
  }

  /** Baut nur die Waffen neu (Waffen aus Rüstung kommen und gehen mit angelegten Schilden, GRW S. 373). */
  public void rebuildWeapons(@NonNull Character character) {
    weaponTab.build(character);
  }

  /** Baut alle Unter-Tabs für {@code character} neu auf. */
  public void build(@NonNull Character character) {
    buildLifestyleTab(character);
    armorTab.build(character);
    weaponTab.build(character);
    gearTab.build(character);
  }

  /**
   * Zieht die von Attributen und Fertigkeiten abhängigen Anzeigen nach: Schutz/Behinderung der Rüstung
   * sowie der Detailbereich der gewählten Waffe (Schaden, Reichweiten, Fertigkeitswert).
   */
  public void refresh() {
    armorTab.refresh();
    weaponTab.refresh();
  }

  // ── Lebensstil ────────────────────────────────────────────

  /**
   * Lebensstil-Unter-Tab: Stufe und im Voraus bezahlte Monate (GRW S. 111), Kosten und — bei der
   * Erschaffung — der Startkapital-Wurf, den die Stufe beim Abschluss festlegt (GRW S. 114). Im
   * Karrieremodus Monat bezahlen und Stufe wechseln (S. 310).
   */
  private void buildLifestyleTab(@NonNull Character character) {
    lifestyleContainer.getChildren().clear();


    MigPane grid = new MigPane(MIGPANE_HIDEMODE_3, "[][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    VBox.setMargin(grid, new Insets(12, 0, 0, 0));
    lifestyleContainer.getChildren().add(withRightFiller(grid));

    if (character.isCreated()) {
      fillLifestyleInCareerMode(grid, character);
    } else {
      fillLifestyleInCreationMode(grid, character);
    }
  }

  /** Der erweiterte Teil (RK S. 160–172) samt Mitbewohnern, je Aufbau neu für genau diesen Charakter. */
  private @NonNull LifestyleAdvancedSection advanced(@NonNull Character character) {
    return new LifestyleAdvancedSection(host, () -> onLifestyleChanged(character));
  }

  private void fillLifestyleInCreationMode(@NonNull MigPane grid, @NonNull Character character) {
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    LifestyleLevel level = lifestyle.getLevel();
    LifestyleAdvancedSection section = advanced(character);
    int row = section.addModeRow(grid, 0, character);
    if (lifestyle.isAdvanced()) {
      row = section.addAdvancedRows(grid, row, character);
    } else {
      addLifestyleRow(grid, row++, "Stufe:", buildLifestyleLevelBox(character));
    }
    addLifestyleRow(grid, row++, "Monate im Voraus:", buildLifestyleMonthsStepper(character));
    row = section.addRoommatesRow(grid, row, character);
    addLifestyleCostRows(grid, row, character);
    row += 2;
    addLifestyleRow(grid, row++, "Startkapital-Wurf:", new Label((lifestyle.isAdvanced()
        ? level.getDisplayName() + ": " : "") + level.getDice() + "W6 × "
        + SpendCurrency.NUYEN.formatAmount(level.getMultiplier())));
    if (character.getDebtStartingNuyen() > 0) {
      addLifestyleRow(grid, row, "Verschuldet:", new Label("+%s Startgeld, Schulden ab Abschluss %s".formatted(
          Numbers.nuyen(character.getDebtStartingNuyen()), Numbers.nuyen(character.getQualityDebt()))));
    }
    addLifestyleHint("Die Stufe bestimmt beim Abschluss den Startkapital-Wurf; nicht ausgegebene "
        + "Ressourcen verfallen (GRW S. 114).");
    addTrustFundHint(character);
  }

  /** Hinweis auf den Treuhandfonds (RK S. 107), der den Lebensstil bezahlt; nichts ohne die Gabe. */
  private void addTrustFundHint(@NonNull Character character) {
    LifestyleLevel funded = character.getTrustFundLevel();
    if (funded != null) {
      addLifestyleHint("Ein Treuhandfonds bezahlt den Lebensstil %s dauerhaft, dazu %s Taschengeld im Monat (RK S. 107)."
          .formatted(funded.getDisplayName(), Numbers.nuyen(character.getTrustFundAllowance())));
    }
  }

  /**
   * Sperrt einen Lebensstil-Knopf, weil der Treuhandfonds zahlt (RK S. 107): sichtbar gesperrt ({@code :blocked}) mit
   * dem Grund als Tooltip, ein Klick nennt ihn ebenfalls (Projektregel „Gesperrt immer mit Grund“).
   */
  private void blockForTrustFund(@NonNull Button button) {
    button.pseudoClassStateChanged(BLOCKED, true);
    button.setTooltip(new Tooltip(TRUST_FUND_REASON));
    button.setOnAction(_ -> host.services().warn("Lebensstil", TRUST_FUND_REASON + "."));
  }

  /**
   * Karrieremodus (GRW S. 310): „Monat bezahlen“ bucht die Monatskosten und zählt einen Monat dazu; eine neue Stufe
   * bucht ihren ersten Monat. Gebucht wird vor der Änderung (Rückgängig, ADR-058). Mit der Regel-Einstellung für
   * versäumte Zahlungen kommen „Monat aussetzen“, Rückstand und Schulden dazu (S. 312, ADR-061).
   */
  private void fillLifestyleInCareerMode(@NonNull MigPane grid, @NonNull Character character) {
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    LifestyleLevel current = lifestyle.getLevel();
    LifestyleAdvancedSection section = advanced(character);
    boolean funded = lifestyle.isFunded();
    int row = 0;
    if (lifestyle.isAdvanced()) {
      row = section.addAdvancedRows(grid, row, character);
    } else {
      addLifestyleRow(grid, row++, "Stufe:", buildCareerLevelRow(character));
    }

    Button pay = new Button("Monat bezahlen");
    pay.getStyleClass().add(STYLE_BTN_SECONDARY);
    pay.setDisable(lifestyle.getMonthlyCost() == 0 && !funded);
    pay.setOnAction(_ -> {
      String label = "Lebensstil " + (lifestyle.isAdvanced() ? lifestyle.getPoints() + " LP" : current.getDisplayName())
          + " (Monat " + (lifestyle.getMonths() + 1) + ")"
          + interestText(character);
      if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, lifestyle.getMonthlyCost())) {
        character.payLifestyleMonth();
        onLifestyleChanged(character);
      }
    });
    if (funded) {
      blockForTrustFund(pay);
    }
    HBox monthsRow = new HBox(8, new Label(String.valueOf(lifestyle.getMonths())), pay);
    monthsRow.setAlignment(Pos.CENTER_LEFT);
    addLifestyleRow(grid, row++, "Bezahlte Monate:", monthsRow);
    row = section.addRoommatesRow(grid, row, character);
    addLifestyleCostRows(grid, row, character);
    row += 2;
    if (character.getQualityDebt() > 0) {
      addQualityDebtRow(grid, row++, character);
    }
    addTrustFundHint(character);
    if (!character.getRuleOptions().isMissedLifestylePayments()) {
      addLifestyleHint("Versäumte Zahlungen regelt der Spielleiter (GRW S. 312).");
      return;
    }
    Button skip = new Button(lifestyle.isAdvanced() ? "Nicht voll bezahlt" : "Monat aussetzen");
    skip.getStyleClass().add(STYLE_BTN_SECONDARY);
    skip.setDisable(lifestyle.getMonthlyCost() == 0 && !funded);
    skip.setOnAction(_ -> {
      if (lifestyle.isAdvanced()) {
        section.openArrearsDialog(character, interestText(character));
      } else {
        skipLifestyleMonth(character);
      }
    });
    if (funded) {
      blockForTrustFund(skip);
    }
    monthsRow.getChildren().add(skip);
    if (lifestyle.getMissedMonths() > 0) {
      addLifestyleRow(grid, row++, "Rückstand:", new Label(lifestyle.getMissedMonths() + " Monat"
          + (lifestyle.getMissedMonths() == 1 ? "" : "e") + " in Folge"));
    }
    if (lifestyle.getDebt() > 0) {
      Button payDebt = new Button("Schulden tilgen");
      payDebt.getStyleClass().add(STYLE_BTN_SECONDARY);
      if (lifestyle.getGradesBeforeArrears() != null) {
        payDebt.setTooltip(new Tooltip("Stellt den Lebensstil von vor dem Verzug wieder her (RK S. 168)"));
      }
      payDebt.setOnAction(_ -> {
        if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, "Schulden aus Lebensstil getilgt",
            lifestyle.getDebt())) {
          lifestyle.payDebt();
          onLifestyleChanged(character);
        }
      });
      HBox debtRow = new HBox(8, new Label(Numbers.nuyen(lifestyle.getDebt())), payDebt);
      debtRow.setAlignment(Pos.CENTER_LEFT);
      addLifestyleRow(grid, row, "Schulden:", debtRow);
    }
    addLifestyleHint(lifestyle.isAdvanced()
        ? "„Nicht voll bezahlt“ folgt RK S. 168: unbezahlte LP × 2 Würfel, jeder Erfolg senkt den Lebensstil um 1 LP."
        : "„Monat aussetzen“ würfelt nach GRW S. 312: Ein Wurf bis zur Zahl der ausgesetzten Monate in "
        + "Folge senkt den Lebensstil um eine Stufe, ein Monat der alten Stufe wird Schuld.");
  }

  /** Stufenauswahl mit „Stufe wechseln“ (einfacher Lebensstil, Karriere): bucht den ersten Monat der neuen Stufe. */
  private @NonNull HBox buildCareerLevelRow(@NonNull Character character) {
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    LifestyleLevel current = lifestyle.getLevel();
    ComboBox<LifestyleLevel> levelBox = new ComboBox<>();
    levelBox.getItems().setAll(LifestyleLevel.values());
    levelBox.setConverter(new LifestyleLevelStringConverter());
    levelBox.setValue(current);
    Button change = new Button("Stufe wechseln");
    change.getStyleClass().add(STYLE_BTN_SECONDARY);
    change.disableProperty().bind(levelBox.valueProperty().isEqualTo(current));
    boolean funded = lifestyle.isFunded();
    levelBox.setDisable(funded);
    change.setOnAction(_ -> {
      LifestyleLevel target = levelBox.getValue();
      // kostenlose Stufe (Straße): wechseln ohne Buchung, wie „Monat bezahlen“ bei 0 ¥ gesperrt ist
      String label = "Lebensstil " + (target == null ? "" : target.getDisplayName()) + " (1. Monat)"
          + interestText(character);
      if (target != null && (lifestyle.monthlyCostOf(target) == 0 || !host.services().nuyenChargeFailed(character,
          LogCategory.LIFESTYLE, label, lifestyle.monthlyCostOf(target)))) {
        if (lifestyle.monthlyCostOf(target) == 0 && character.getQualityDebtInterest() > 0) {
          host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
        }
        character.changeLifestyleLevel(target);
        onLifestyleChanged(character);
      }
    });
    if (funded) {
      change.disableProperty().unbind();
      blockForTrustFund(change);
    }
    HBox levelRow = new HBox(8, levelBox, change);
    levelRow.setAlignment(Pos.CENTER_LEFT);
    return levelRow;
  }

  /** „; Zinsen Verschuldet +2.250 ¥“ für die Buchung eines Lebensstil-Ereignisses, leer ohne Restschuld. */
  private static @NonNull String interestText(@NonNull Character character) {
    int interest = character.getQualityDebtInterest();
    return interest == 0 ? "" : "; Zinsen Verschuldet +" + Numbers.nuyen(interest);
  }

  /**
   * Restschuld aus Verschuldet (RK S. 116) mit Tilgung eines frei wählbaren Betrags; der Zins kommt mit jedem
   * Lebensstil-Ereignis dazu (Monat bezahlen, aussetzen, Stufe wechseln; Nutzerentscheidung 2026-11-29).
   */
  private void addQualityDebtRow(@NonNull MigPane grid, int gridRow, @NonNull Character character) {
    Button payDebt = new Button("Tilgen");
    payDebt.getStyleClass().add(STYLE_BTN_SECONDARY);
    payDebt.setTooltip(new Tooltip("Je Lebensstil-Monat kommen 10 % Zinsen dazu (RK S. 116)"));
    payDebt.setOnAction(_ -> askDebtPayment(character));
    HBox row = new HBox(8, new Label(Numbers.nuyen(character.getQualityDebt())), payDebt);
    row.setAlignment(Pos.CENTER_LEFT);
    addLifestyleRow(grid, gridRow, "Schulden (Verschuldet):", row);
  }

  private void askDebtPayment(@NonNull Character character) {
    int debt = character.getQualityDebt();
    TextInputDialog dialog = new TextInputDialog(String.valueOf(debt));
    dialog.getDialogPane().getButtonTypes().setAll(DialogButtons.OK, DialogButtons.CANCEL);
    TabServices.applyDialogStyle(dialog);
    dialog.setTitle("Schulden tilgen");
    dialog.setHeaderText("Restschuld aus Verschuldet: " + Numbers.nuyen(debt));
    dialog.setContentText("Betrag in ¥:");
    dialog.showAndWait().map(String::trim).ifPresent(text -> {
      int amount;
      try {
        amount = Integer.parseInt(text);
      } catch (NumberFormatException _) {
        amount = 0;
      }
      if (amount < 1 || amount > debt) {
        host.services().warn("Schulden tilgen", "Bitte einen Betrag zwischen 1 und %s angeben."
            .formatted(Numbers.nuyen(debt)));
        return;
      }
      if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, "Schulden aus Verschuldet getilgt",
          amount)) {
        character.payQualityDebt(amount);
        onLifestyleChanged(character);
      }
    });
  }

  /**
   * Setzt einen Monat aus: würfelt einen W6, bucht einen Log-Eintrag ohne Betrag (damit Rückgängig greift, vor der
   * Änderung wie jede Buchung) und meldet das Ergebnis.
   */
  private void skipLifestyleMonth(@NonNull Character character) {
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    int roll = ThreadLocalRandom.current().nextInt(1, 7);
    LifestyleLevel before = lifestyle.getLevel();
    MissedPaymentResult result = lifestyle.skipOutcome(roll);
    String outcome = result.downgraded()
        ? "Abstieg auf %s, Schulden +%s".formatted(result.level().getDisplayName(), Numbers.nuyen(result.debtAdded()))
        : "kein Problem";
    String text = "Monat ausgesetzt (%d. in Folge), Wurf %d: %s".formatted(result.missedMonths(), roll, outcome);
    host.services().bookNuyen(character, LogCategory.LIFESTYLE, "Lebensstil " + before.getDisplayName() + ": " + text
        + interestText(character), 0);
    character.skipLifestyleMonth(roll);
    host.services().warn("Lebensstil", text);
    onLifestyleChanged(character);
  }

  private void addLifestyleCostRows(@NonNull MigPane grid, int row, @NonNull Character character) {
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    Label monthly = new Label(SpendCurrency.NUYEN.formatAmount(lifestyle.getMonthlyCost()));
    // Gaben wie Ogermagen ändern die Kosten (RK S. 121); der Tab wird bei Gabenwechsel neu gebaut
    if (!character.getLifestyleCostNote().isEmpty()) {
      monthly.setTooltip(new Tooltip("Gaben: " + character.getLifestyleCostNote()));
    }
    addLifestyleRow(grid, row, "Monatskosten:", monthly);
    Label total = new Label(SpendCurrency.NUYEN.formatAmount(lifestyle.getNuyenCost()));
    addLifestyleRow(grid, row + 1, "Gesamtkosten:", total);
  }

  private @NonNull ComboBox<LifestyleLevel> buildLifestyleLevelBox(@NonNull Character character) {
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    ComboBox<LifestyleLevel> levelBox = new ComboBox<>();
    levelBox.getItems().setAll(LifestyleLevel.values());
    levelBox.setConverter(new LifestyleLevelStringConverter());
    levelBox.setValue(lifestyle.getLevel());
    // Der Tab wird bei Änderungen der Gaben neu gebaut; der Treuhandfonds nennt seinen Grund im Hinweis darunter.
    levelBox.setDisable(lifestyle.isFunded());
    levelBox.valueProperty().addListener((_, _, val) -> {
      if (val != null) {
        lifestyle.setLevel(val);
        onLifestyleChanged(character);
      }
    });
    return levelBox;
  }

  private @NonNull HBox buildLifestyleMonthsStepper(@NonNull Character character) {
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    Button minus = RowControls.minusButton();
    Label value = new Label(String.valueOf(lifestyle.getMonths()));
    Button plus = RowControls.plusButton();
    value.getStyleClass().add(STYLE_ATTR_VALUE);
    // Der Tab wird nach jeder Änderung neu aufgebaut, daher bleibt dieser Zustand aktuell.
    minus.setDisable(lifestyle.getMonths() <= Lifestyle.MIN_MONTHS);
    minus.setOnAction(_ -> {
      if (lifestyle.getMonths() > Lifestyle.MIN_MONTHS) {
        lifestyle.setMonths(lifestyle.getMonths() - 1);
        onLifestyleChanged(character);
      }
    });
    plus.setOnAction(_ -> {
      lifestyle.setMonths(lifestyle.getMonths() + 1);
      onLifestyleChanged(character);
    });
    HBox box = new HBox(6, minus, value, plus);
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  /** Zeile „Beschriftung: Inhalt“ des Lebensstil-Bereichs (auch für {@link LifestyleAdvancedSection}). */
  static void addLifestyleRow(@NonNull MigPane grid, int row, @NonNull String caption,
      @NonNull Node control) {
    Label captionLabel = new Label(caption);
    captionLabel.getStyleClass().add(STYLE_ATTR_NAME);
    if (control instanceof Label label) {
      label.getStyleClass().add(STYLE_ATTR_BP);
    }
    addRowCells(grid, row, captionLabel, control);
  }

  private void addLifestyleHint(@NonNull String text) {
    Label hint = new Label(text);
    hint.getStyleClass().add(STYLE_ATTR_RANGE);
    VBox.setMargin(hint, new Insets(12, 0, 0, 0));
    lifestyleContainer.getChildren().add(hint);
  }

  private void onLifestyleChanged(@NonNull Character character) {
    buildLifestyleTab(character);
    host.onNuyenSpentChanged();
  }
}
