package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.grid.GridSupport.addRowCells;
import static de.shalorian.chummer.view.grid.GridSupport.iconTextButton;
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
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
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

  private final @NonNull VBox lifestyleContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull WeaponTabBuilder weaponTab;
  private final @NonNull GearTabBuilder gearTab;
  private final @NonNull ArmorTabBuilder armorTab;
  /** Der im Lebensstil-Bereich gewählte Lebensstil; fehlt er im Charakter, gilt der Hauptlebensstil. */
  private @Nullable Lifestyle selectedLifestyle;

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
   * Lebensstil-Unter-Tab: oben die Leiste der Lebensstile (mehrere nur mit RK, S. 167), darunter der gewählte mit Stufe
   * und im Voraus bezahlten Monaten (GRW S. 111), permanentem Kauf (S. 312), Kosten und — bei der Erschaffung, nur am
   * Hauptlebensstil — dem Startkapital-Wurf (S. 114). Im Karrieremodus Monat bezahlen und Stufe wechseln (S. 310).
   */
  private void buildLifestyleTab(@NonNull Character character) {
    lifestyleContainer.getChildren().clear();
    List<Lifestyle> lifestyles = character.getEquipment().getLifestyles();
    Lifestyle lifestyle = lifestyles.stream().filter(l -> l.equals(selectedLifestyle)).findFirst()
        .orElse(lifestyles.getFirst());
    selectedLifestyle = lifestyle;
    lifestyleContainer.getChildren().add(buildLifestyleBar(character, lifestyle));

    MigPane grid = new MigPane(MIGPANE_HIDEMODE_3, "[][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    VBox.setMargin(grid, new Insets(12, 0, 0, 0));
    lifestyleContainer.getChildren().add(withRightFiller(grid));

    if (character.isCreated()) {
      fillLifestyleInCareerMode(grid, character, lifestyle);
    } else {
      fillLifestyleInCreationMode(grid, character, lifestyle);
    }
  }

  /**
   * Leiste der Lebensstile (RK S. 167): je Lebensstil ein Umschalter, der Hauptlebensstil gekennzeichnet; dazu Anlegen
   * (nur mit RK), Umbenennen, „Zum Hauptlebensstil“ und Entfernen (nicht der Hauptlebensstil), gesperrt jeweils mit Grund.
   */
  private @NonNull Node buildLifestyleBar(@NonNull Character character, @NonNull Lifestyle selected) {
    List<Lifestyle> lifestyles = character.getEquipment().getLifestyles();
    HBox bar = new HBox(8);
    bar.setAlignment(Pos.CENTER_LEFT);
    ToggleGroup group = new ToggleGroup();
    for (Lifestyle lifestyle : lifestyles) {
      ToggleButton toggle = new ToggleButton(lifestyle.getName()
          + (lifestyle.equals(lifestyles.getFirst()) ? " (Hauptlebensstil)" : ""));
      toggle.setToggleGroup(group);
      toggle.setSelected(lifestyle.equals(selected));
      toggle.setOnAction(_ -> {
        selectedLifestyle = lifestyle;
        buildLifestyleTab(character);
      });
      bar.getChildren().add(toggle);
    }

    Button add = iconTextButton("Lebensstil", FontAwesomeSolid.PLUS,
        "Weiteren Lebensstil anlegen, z.B. einen Unterschlupf (RK S. 167)");
    String addProblem = character.getAddLifestyleProblem();
    if (addProblem != null) {
      block(add, addProblem);
    } else {
      add.setOnAction(_ -> askLifestyleName("Lebensstil anlegen", "Unterschlupf").ifPresent(name -> {
        bookCareerNote(character, "Lebensstil „%s“ angelegt".formatted(name));
        selectedLifestyle = character.addLifestyle(name);
        onLifestyleChanged(character);
      }));
    }

    Button rename = iconTextButton("Umbenennen", FontAwesomeSolid.PEN, "Gewählten Lebensstil umbenennen");
    rename.setOnAction(_ -> askLifestyleName("Lebensstil umbenennen", selected.getName()).ifPresent(name -> {
      bookCareerNote(character, "Lebensstil „%s“ umbenannt in „%s“".formatted(selected.getName(), name));
      selected.setName(name);
      buildLifestyleTab(character);
    }));

    Button main = iconTextButton("Zum Hauptlebensstil", FontAwesomeSolid.STAR,
        "Der Hauptlebensstil bestimmt Startkapital (GRW S. 114) und Treuhandfonds (RK S. 107)");
    String mainProblem = character.getMainLifestyleProblem(selected);
    if (mainProblem != null) {
      block(main, mainProblem);
    } else {
      main.setOnAction(_ -> {
        bookCareerNote(character, "Lebensstil „%s“ ist jetzt der Hauptlebensstil".formatted(selected.getName()));
        character.setMainLifestyle(selected);
        onLifestyleChanged(character);
      });
    }

    Button remove = iconTextButton("Entfernen", FontAwesomeSolid.TRASH, "Gewählten Lebensstil aufgeben");
    String removeProblem = character.getRemoveLifestyleProblem(selected);
    if (removeProblem != null) {
      block(remove, removeProblem);
    } else {
      remove.setOnAction(_ -> removeLifestyle(character, selected));
    }
    bar.getChildren().addAll(add, rename, main, remove);
    return bar;
  }

  /**
   * Gibt einen weiteren Lebensstil auf. Bei der Erschaffung fließt sein Preis ins Ressourcengeld zurück; in der Karriere
   * verfallen bezahlte Monate, und ein permanent gekaufter geht ohne Erlös verloren, deshalb nennt die Rückfrage das.
   * In der Karriere hält ein Eintrag ohne Betrag das fest (Rückgängig, ADR-058).
   */
  private void removeLifestyle(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    boolean owned = lifestyle.isPermanent() || !lifestyle.getPermanentCategories().isEmpty();
    String detail;
    if (!character.isCreated()) {
      detail = "Seine Kosten fließen ins Ressourcengeld zurück.";
    } else if (owned) {
      detail = "Er ist permanent gekauft und geht ohne Erlös verloren; „Verkaufen“ bringt Geld.";
    } else {
      detail = "Bezahlte Monate verfallen.";
    }
    if (!host.services().confirmYesNo("Lebensstil", "Lebensstil „%s“ entfernen?".formatted(lifestyle.getName()),
        detail)) {
      return;
    }
    bookCareerNote(character, "Lebensstil „%s“ aufgegeben".formatted(lifestyle.getName()));
    character.removeLifestyle(lifestyle);
    onLifestyleChanged(character);
  }

  /**
   * In der Karriere ein Log-Eintrag ohne Betrag vor einer Änderung der Lebensstile, damit Rückgängig greift (ADR-058);
   * bei der Erschaffung nichts.
   */
  private void bookCareerNote(@NonNull Character character, @NonNull String label) {
    if (character.isCreated()) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
    }
  }

  private @NonNull Optional<String> askLifestyleName(@NonNull String title, @NonNull String suggestion) {
    TextInputDialog dialog = new TextInputDialog(suggestion);
    dialog.getDialogPane().getButtonTypes().setAll(DialogButtons.OK, DialogButtons.CANCEL);
    TabServices.applyDialogStyle(dialog);
    dialog.setTitle(title);
    dialog.setHeaderText(null);
    dialog.setContentText("Name:");
    return dialog.showAndWait().map(String::strip).filter(name -> !name.isEmpty());
  }

  private void fillLifestyleInCreationMode(@NonNull MigPane grid, @NonNull Character character,
      @NonNull Lifestyle lifestyle) {
    LifestyleLevel level = lifestyle.getLevel();
    LifestylePermanentSection permanent = permanent(character, lifestyle);
    LifestyleAdvancedSection section = advanced(character, lifestyle, permanent);
    int row = section.addModeRow(grid, 0, character);
    if (lifestyle.isAdvanced()) {
      row = section.addAdvancedRows(grid, row, character);
    } else {
      addLifestyleRow(grid, row++, "Stufe:", LifestyleAdvancedSection.locked(buildLifestyleLevelBox(character,
          lifestyle), character.getLifestyleLockReason(lifestyle)));
    }
    addLifestyleRow(grid, row++, "Monate im Voraus:", buildLifestyleMonthsStepper(character, lifestyle));
    row = section.addRoommatesRow(grid, row, character);
    row = section.addAvailabilityRows(grid, row, character);
    row = permanent.addPermanentRow(grid, row, character);
    addLifestyleCostRows(grid, row, character, lifestyle);
    row += 2;
    boolean main = lifestyle.equals(character.getEquipment().getMainLifestyle());
    if (main) {
      addLifestyleRow(grid, row++, "Startkapital-Wurf:", new Label((lifestyle.isAdvanced()
          ? level.getDisplayName() + ": " : "") + level.getDice() + "W6 × "
          + SpendCurrency.NUYEN.formatAmount(level.getMultiplier())));
    }
    if (character.getDebtStartingNuyen() > 0) {
      addLifestyleRow(grid, row, "Verschuldet:", new Label("+%s Startgeld, Schulden ab Abschluss %s".formatted(
          Numbers.nuyen(character.getDebtStartingNuyen()), Numbers.nuyen(character.getQualityDebt()))));
    }
    addLifestyleHint(main ? "Die Stufe bestimmt beim Abschluss den Startkapital-Wurf; nicht ausgegebene "
        + "Ressourcen verfallen (GRW S. 114)." : "Den Startkapital-Wurf bestimmt der Hauptlebensstil (GRW S. 114).");
    if (main) {
      addTrustFundHint(character);
    }
  }

  /** Der erweiterte Teil (RK S. 160–172) samt Mitbewohnern, je Aufbau neu für genau diesen Lebensstil. */
  private @NonNull LifestyleAdvancedSection advanced(@NonNull Character character, @NonNull Lifestyle lifestyle,
      @NonNull LifestylePermanentSection permanent) {
    return new LifestyleAdvancedSection(host, lifestyle, permanent, () -> onLifestyleChanged(character));
  }

  /** Der permanente Kauf (GRW S. 312, RK S. 167), je Aufbau neu für genau diesen Lebensstil. */
  private @NonNull LifestylePermanentSection permanent(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    return new LifestylePermanentSection(host, lifestyle, () -> onLifestyleChanged(character));
  }

  /** Hinweis auf den Treuhandfonds (RK S. 107), der den Lebensstil bezahlt; nichts ohne die Gabe. */
  private void addTrustFundHint(@NonNull Character character) {
    LifestyleLevel funded = character.getTrustFundLevel();
    if (funded != null) {
      addLifestyleHint("Ein Treuhandfonds bezahlt den Lebensstil %s dauerhaft, dazu %s Taschengeld im Monat (RK S. 107)."
          .formatted(funded.getDisplayName(), Numbers.nuyen(character.getTrustFundAllowance())));
    }
  }

  private void block(@NonNull Button button, @NonNull String reason) {
    host.services().block(button, "Lebensstil", reason);
  }

  /**
   * Karrieremodus (GRW S. 310): „Monat bezahlen“ bucht die Monatskosten und zählt einen Monat dazu; eine neue Stufe
   * bucht ihren ersten Monat. Gebucht wird vor der Änderung (Rückgängig, ADR-058). Mit der Regel-Einstellung für
   * versäumte Zahlungen kommen „Monat aussetzen“, Rückstand und Schulden dazu (S. 312, ADR-061).
   */
  private void fillLifestyleInCareerMode(@NonNull MigPane grid, @NonNull Character character,
      @NonNull Lifestyle lifestyle) {
    LifestyleLevel current = lifestyle.getLevel();
    LifestylePermanentSection permanent = permanent(character, lifestyle);
    LifestyleAdvancedSection section = advanced(character, lifestyle, permanent);
    String monthsLock = lifestyle.getMonthsProblem();
    int row = 0;
    if (lifestyle.isAdvanced()) {
      row = section.addAdvancedRows(grid, row, character);
    } else {
      addLifestyleRow(grid, row++, "Stufe:", buildCareerLevelRow(character, lifestyle));
    }

    Button pay = new Button("Monat bezahlen");
    pay.getStyleClass().add(STYLE_BTN_SECONDARY);
    pay.setDisable(lifestyle.getMonthlyCost() == 0 && monthsLock == null);
    pay.setOnAction(_ -> {
      String label = "Lebensstil " + lifestyleLabel(character, lifestyle)
          + (lifestyle.isAdvanced() ? lifestyle.getPoints() + " LP" : current.getDisplayName())
          + " (Monat " + (lifestyle.getMonths() + 1) + ")"
          + interestText(character);
      if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, lifestyle.getMonthlyCost())) {
        character.payLifestyleMonth(lifestyle);
        onLifestyleChanged(character);
      }
    });
    if (monthsLock != null) {
      block(pay, monthsLock);
    }
    HBox monthsRow = new HBox(8, new Label(lifestyle.isPermanent() ? Numbers.NO_VALUE
        : String.valueOf(lifestyle.getMonths())), pay);
    monthsRow.setAlignment(Pos.CENTER_LEFT);
    addLifestyleRow(grid, row++, "Bezahlte Monate:", monthsRow);
    row = section.addRoommatesRow(grid, row, character);
    row = section.addAvailabilityRows(grid, row, character);
    row = permanent.addPermanentRow(grid, row, character);
    addLifestyleCostRows(grid, row, character, lifestyle);
    row += 2;
    if (character.getQualityDebt() > 0) {
      addQualityDebtRow(grid, row++, character);
    }
    if (lifestyle.equals(character.getEquipment().getMainLifestyle())) {
      addTrustFundHint(character);
    }
    if (!character.getRuleOptions().isMissedLifestylePayments()) {
      addLifestyleHint("Versäumte Zahlungen regelt der Spielleiter (GRW S. 312).");
      return;
    }
    Button skip = new Button(lifestyle.isAdvanced() ? "Nicht voll bezahlt" : "Monat aussetzen");
    skip.getStyleClass().add(STYLE_BTN_SECONDARY);
    skip.setDisable(lifestyle.getMonthlyCost() == 0 && monthsLock == null);
    skip.setOnAction(_ -> {
      if (lifestyle.isAdvanced()) {
        section.openArrearsDialog(character, interestText(character));
      } else {
        skipLifestyleMonth(character, lifestyle);
      }
    });
    if (monthsLock != null) {
      block(skip, monthsLock);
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
        if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, "Schulden aus Lebensstil "
            + lifestyleLabel(character, lifestyle) + "getilgt", lifestyle.getDebt())) {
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

  /** „„Unterschlupf“ “ für Buchungstexte, wenn der Charakter mehrere Lebensstile hat; sonst leer. */
  private static @NonNull String lifestyleLabel(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    return character.getEquipment().getLifestyles().size() > 1 ? "„" + lifestyle.getName() + "“ " : "";
  }

  /** Stufenauswahl mit „Stufe wechseln“ (einfacher Lebensstil, Karriere): bucht den ersten Monat der neuen Stufe. */
  private @NonNull HBox buildCareerLevelRow(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    LifestyleLevel current = lifestyle.getLevel();
    ComboBox<LifestyleLevel> levelBox = new ComboBox<>();
    levelBox.getItems().setAll(LifestyleLevel.values());
    levelBox.setConverter(new LifestyleLevelStringConverter());
    levelBox.setValue(current);
    Button change = new Button("Stufe wechseln");
    change.getStyleClass().add(STYLE_BTN_SECONDARY);
    change.disableProperty().bind(levelBox.valueProperty().isEqualTo(current));
    String lock = character.getLifestyleLockReason(lifestyle);
    levelBox.setDisable(lock != null);
    change.setOnAction(_ -> {
      LifestyleLevel target = levelBox.getValue();
      // kostenlose Stufe (Straße): wechseln ohne Buchung, wie „Monat bezahlen“ bei 0 ¥ gesperrt ist
      String label = "Lebensstil " + lifestyleLabel(character, lifestyle)
          + (target == null ? "" : target.getDisplayName()) + " (1. Monat)" + interestText(character);
      if (target != null && (lifestyle.monthlyCostOf(target) == 0 || !host.services().nuyenChargeFailed(character,
          LogCategory.LIFESTYLE, label, lifestyle.monthlyCostOf(target)))) {
        if (lifestyle.monthlyCostOf(target) == 0 && character.getQualityDebtInterest() > 0) {
          host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
        }
        character.changeLifestyleLevel(lifestyle, target);
        onLifestyleChanged(character);
      }
    });
    if (lock != null) {
      change.disableProperty().unbind();
      block(change, lock);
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
  private void skipLifestyleMonth(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    int roll = ThreadLocalRandom.current().nextInt(1, 7);
    LifestyleLevel before = lifestyle.getLevel();
    MissedPaymentResult result = lifestyle.skipOutcome(roll);
    String outcome = result.downgraded()
        ? "Abstieg auf %s, Schulden +%s".formatted(result.level().getDisplayName(), Numbers.nuyen(result.debtAdded()))
        : "kein Problem";
    String text = "Monat ausgesetzt (%d. in Folge), Wurf %d: %s".formatted(result.missedMonths(), roll, outcome);
    host.services().bookNuyen(character, LogCategory.LIFESTYLE, "Lebensstil " + lifestyleLabel(character, lifestyle)
        + before.getDisplayName() + ": " + text + interestText(character), 0);
    character.skipLifestyleMonth(lifestyle, roll);
    host.services().warn("Lebensstil", text);
    onLifestyleChanged(character);
  }

  private void addLifestyleCostRows(@NonNull MigPane grid, int row, @NonNull Character character,
      @NonNull Lifestyle lifestyle) {
    Label monthly = new Label(SpendCurrency.NUYEN.formatAmount(lifestyle.getMonthlyCost()));
    // Gaben wie Ogermagen ändern die Kosten (RK S. 121); der Tab wird bei Gabenwechsel neu gebaut
    if (!character.getLifestyleCostNote().isEmpty()) {
      monthly.setTooltip(new Tooltip("Gaben: " + character.getLifestyleCostNote()));
    }
    addLifestyleRow(grid, row, "Monatskosten:", monthly);
    Label total = new Label(SpendCurrency.NUYEN.formatAmount(lifestyle.getNuyenCost()));
    List<Lifestyle> all = character.getEquipment().getLifestyles();
    if (all.size() > 1) {
      // mehrere Lebensstile: Kosten je Lebensstil, Summe in ¥ (RK S. 167)
      total.setTooltip(new Tooltip("Alle Lebensstile zusammen: " + Numbers.nuyen(all.stream()
          .mapToInt(Lifestyle::getNuyenCost).sum())));
    }
    addLifestyleRow(grid, row + 1, "Gesamtkosten:", total);
  }

  private @NonNull ComboBox<LifestyleLevel> buildLifestyleLevelBox(@NonNull Character character,
      @NonNull Lifestyle lifestyle) {
    ComboBox<LifestyleLevel> levelBox = new ComboBox<>();
    levelBox.getItems().setAll(LifestyleLevel.values());
    levelBox.setConverter(new LifestyleLevelStringConverter());
    levelBox.setValue(lifestyle.getLevel());
    levelBox.valueProperty().addListener((_, _, val) -> {
      if (val != null) {
        lifestyle.setLevel(val);
        onLifestyleChanged(character);
      }
    });
    return levelBox;
  }

  private @NonNull HBox buildLifestyleMonthsStepper(@NonNull Character character, @NonNull Lifestyle lifestyle) {
    Button minus = RowControls.minusButton();
    Label value = new Label(lifestyle.isPermanent() ? Numbers.NO_VALUE : String.valueOf(lifestyle.getMonths()));
    Button plus = RowControls.plusButton();
    value.getStyleClass().add(STYLE_ATTR_VALUE);
    String lock = lifestyle.getMonthsProblem();
    if (lock != null) {
      block(minus, lock);
      block(plus, lock);
      HBox box = new HBox(6, minus, value, plus);
      box.setAlignment(Pos.CENTER_LEFT);
      return box;
    }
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
