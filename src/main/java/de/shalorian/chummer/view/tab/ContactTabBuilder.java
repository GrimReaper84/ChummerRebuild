package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.grid.GridSupport.addHeaderRow;
import static de.shalorian.chummer.view.grid.GridSupport.addRowCells;
import static de.shalorian.chummer.view.grid.GridSupport.iconTextButton;
import static de.shalorian.chummer.view.grid.GridSupport.useIcon;
import static de.shalorian.chummer.view.grid.GridSupport.withRightFiller;
import static de.shalorian.chummer.view.grid.StyleClasses.MIGPANE_HIDEMODE_3;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_GRID;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_NAME;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_VALUE;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_BP_LABEL;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_BTN_SECONDARY;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_DETAIL_HINT;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_SECTION_TITLE;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.model.character.contact.Enemy;
import de.shalorian.chummer.model.character.contact.GroupModifier;
import de.shalorian.chummer.model.character.contact.NetworkType;
import de.shalorian.chummer.view.converter.ContactKindStringConverter;
import de.shalorian.chummer.view.dialog.ContactModifierDialogController;
import de.shalorian.chummer.model.character.reputation.Reputation;
import de.shalorian.chummer.model.character.reputation.ReputationScore;
import de.shalorian.chummer.view.dialog.ContactEditDialogController;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.grid.RowControls;
import de.shalorian.chummer.view.grid.RowModel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.tbee.javafx.scene.layout.MigPane;

/**
 * Kontakte-Tab: Kontakte mit Connection- und Loyalitätsstufe, Anlegen und Bearbeiten. Bei der Erschaffung kosten
 * die Stufen BP, im Karrieremodus sind sie frei änderbar (SR4-Grundregelwerk kennt keinen Karma-Kauf für Connections).
 * Mit dem Runner-Kompendium Art und Modifikatoren (Gruppen, virtuell) und der Abschnitt Feinde (ADR-076).
 */
public final class ContactTabBuilder {

  /** Obergrenze der Spielleiter-Eingaben je Wert; eine reine Bediengrenze, das GRW nennt keine. */
  private static final int ADJUSTMENT_LIMIT = 30;
  /** Kürzel des Runner-Kompendiums: Art, Modifikatoren und Feinde gibt es nur mit ihm (RK S. 132, 140). */
  private static final String RUNNER_COMPENDIUM = "RC";
  private static final PseudoClass BLOCKED = PseudoClass.getPseudoClass("blocked");

  private final @NonNull VBox contactsContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> contactRefreshers = new ArrayList<>();
  private @Nullable Character character;

  public ContactTabBuilder(@NonNull VBox contactsContainer, @NonNull CharacterTabHost host,
      @NonNull IncrementWiring wiring) {
    this.contactsContainer = contactsContainer;
    this.host = host;
    this.wiring = wiring;
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Bewertet die +/−-Zeilen dieses Tabs neu (Restpunkte, Karma, Caps). */
  public void refresh() {
    contactRefreshers.forEach(Runnable::run);
  }

  public void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    contactsContainer.getChildren().clear();
    contactRefreshers.clear();


    Button addBtn = iconTextButton("Hinzufügen", FontAwesomeSolid.PLUS, "Kontakt hinzufügen");
    addBtn.setOnAction(_ -> onAddContact());

    HBox header = new HBox(8);
    header.setAlignment(Pos.CENTER_LEFT);
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    header.getChildren().add(spacer);
    header.getChildren().add(addBtn);
    contactsContainer.getChildren().add(header);

    boolean rk = ch.getRuleOptions().isBookEnabled(RUNNER_COMPENDIUM);
    MigPane grid = buildContactGrid(rk, "Loyalität");
    contactsContainer.getChildren().add(withRightFiller(grid));

    int row = 1;
    for (Contact contact : ch.getContacts()) {
      addContactRow(grid, row++, contact, ch, rk);
    }
    if (rk || !ch.getEnemies().isEmpty()) {
      buildEnemySection(ch);
    }

    Label reputationTitle = new Label("Ruf");
    reputationTitle.getStyleClass().add(STYLE_SECTION_TITLE);
    VBox.setMargin(reputationTitle, new Insets(16, 0, 6, 0));
    contactsContainer.getChildren().addAll(reputationTitle, withRightFiller(buildReputationGrid(ch)));
    Label hint = new Label();
    hint.getStyleClass().add(STYLE_DETAIL_HINT);
    // Als Refresher, weil sich Charisma ändern kann, ohne dass dieser Tab neu gebaut wird.
    Runnable hintRefresh = () -> hint.setText(("Straßenruf zählt als Würfelbonus höchstens bis Charisma (%d). Der"
        + " Schlechte Ruf wird bei Vertrauensproben abgezogen, beim Einschüchtern addiert (GRW S. 308/309).")
        .formatted(ch.getAugmentedAttributeValue(AttributeType.CHA)));
    contactRefreshers.add(hintRefresh);
    hintRefresh.run();
    hint.setWrapText(true);
    contactsContainer.getChildren().add(hint);
  }

  /**
   * Straßenruf, Schlechter Ruf und Prominenz (GRW S. 308/309) mit Rechenweg; im Karrieremodus dazu die Punkte des
   * Spielleiters und das Opfern von Straßenruf. Die Werte laufen über die Refresh-Liste, weil sie an Karma-Log,
   * Gaben und Handicaps hängen.
   */
  private @NonNull MigPane buildReputationGrid(@NonNull Character ch) {
    MigPane grid = new MigPane(MIGPANE_HIDEMODE_3, "[][center]16[][center][][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    boolean career = ch.isCreated();
    addHeaderRow(grid, "", "Wert", "", career ? "Spielleiter" : "", "", "");
    Reputation reputation = ch.getReputation();
    addReputationRow(grid, 1, "Straßenruf", ch::getStreetCred, career
        ? adjustmentModel(reputation::getStreetCredBonus, reputation::setStreetCredBonus, 0) : null);
    addReputationRow(grid, 2, "Schlechter Ruf", ch::getNotoriety, career
        ? adjustmentModel(reputation::getNotorietyBonus, reputation::setNotorietyBonus, 0) : null);
    addReputationRow(grid, 3, "Prominenz", ch::getPublicAwareness, career
        ? adjustmentModel(reputation::getAwarenessAdjustment, reputation::setAwarenessAdjustment, -ADJUSTMENT_LIMIT) : null);
    if (career) {
      Button burn = iconTextButton("Opfern", FontAwesomeSolid.FIRE, "2 Straßenruf opfern");
      burn.setOnAction(_ -> {
        if (ch.canBurnStreetCred() && host.services().confirmYesNo("Straßenruf opfern",
            "2 Punkte Straßenruf dauerhaft opfern?", "Der Schlechte Ruf sinkt dafür um 1 (GRW S. 308).")) {
          ch.burnStreetCred();
          host.refreshRows();
        }
      });
      Runnable burnRefresh = () -> burn.setDisable(!ch.canBurnStreetCred());
      contactRefreshers.add(burnRefresh);
      burnRefresh.run();
      grid.add(burn, "cell 0 4, span, gaptop 6");
    }
    return grid;
  }

  private void addReputationRow(@NonNull MigPane grid, int row, @NonNull String name,
      @NonNull Supplier<ReputationScore> score, @Nullable RowModel gm) {
    Label nameLabel = new Label(name);
    nameLabel.getStyleClass().add(STYLE_ATTR_NAME);
    Label value = new Label();
    value.getStyleClass().add(STYLE_ATTR_VALUE);
    Label breakdown = new Label();
    breakdown.getStyleClass().add(STYLE_DETAIL_HINT);
    Runnable refresh = () -> {
      ReputationScore current = score.get();
      value.setText(String.valueOf(current.value()));
      breakdown.setText(current.breakdown());
    };
    contactRefreshers.add(refresh);
    refresh.run();
    if (gm == null) {
      addRowCells(grid, row, nameLabel, value, new Label(), new Label(), new Label(), breakdown);
      return;
    }
    Button minus = RowControls.minusButton();
    Label gmValue = new Label();
    Button plus = RowControls.plusButton();
    gmValue.getStyleClass().add(STYLE_ATTR_VALUE);
    wiring.wireFree(contactRefreshers, new RowControls(gmValue, new Label(), minus, plus), gm);
    addRowCells(grid, row, nameLabel, value, minus, gmValue, plus, breakdown);
  }

  /** +/−-Modell für die Ruf-Eingaben des Spielleiters; keine Buchung, kein Log (Plan-Annahme A1, ADR-059). */
  private static @NonNull RowModel adjustmentModel(@NonNull IntSupplier getter, @NonNull IntConsumer setter, int min) {
    return new RowModel() {
      @Override
      public int value() {
        return getter.getAsInt();
      }

      @Override
      public int min() {
        return min;
      }

      @Override
      public int max() {
        return ADJUSTMENT_LIMIT;
      }

      @Override
      public int bpStepCost() {
        return 0;
      }

      @Override
      public @NonNull String bpDisplayText() {
        return "";
      }

      @Override
      public int karmaStepCost() {
        return 0;
      }

      @Override
      public void increment() {
        setter.accept(getter.getAsInt() + 1);
      }

      @Override
      public void decrement() {
        setter.accept(getter.getAsInt() - 1);
      }

      @Override
      public @NonNull String actionLabel(int from, int to) {
        return "Spielleiter " + from + " → " + to;
      }
    };
  }

  /**
   * Baut das Kontakte-Grid inkl. Kopfzeile (Zeile 0) mit "Verbindung"/"Loyalität"-Spaltenüberschriften über den jeweiligen Wert-Spalten — ersetzt die
   * im alten WinForms-UI pro Zeile wiederholten "Connection:"/"Loyalty:"-Inline-Labels durch eine gemeinsame Kopfzeile. Mit dem Runner-Kompendium
   * kommen Art und Modifikatoren dazu (RK S. 132, 137), ohne sind die beiden Spalten leer.
   */
  private @NonNull MigPane buildContactGrid(boolean rk, @NonNull String secondHeader) {
    MigPane grid = new MigPane(MIGPANE_HIDEMODE_3,
        "[][][][][center][center][center][][center][center][center][][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    addHeaderRow(grid, "", "", rk ? "Art" : "", "", "", "Verbindung", "", "", "", secondHeader, "", "", "");
    return grid;
  }

  private void addContactRow(@NonNull MigPane grid, int row, @NonNull Contact contact,
      @NonNull Character character, boolean rk) {
    Label nameLabel = nameLabel(contact);
    Button editBtn = editButton(() -> onEditContact(contact));
    RowControls connectionControls = RowControls.create();
    RowControls loyaltyControls = RowControls.create();
    Button removeBtn = removeButton();
    String lock = character.getContactLockReason(contact);
    boolean career = character.isCreated();

    IntFunction<@Nullable String> validator = delta -> character.getContactModifierProblem(contact, delta);
    RowModel connectionModel = connectionModel(contact, lock, validator);
    RowModel loyaltyModel = new RatingModel(contact.getName() + " Loyalität", contact::getLoyalty, contact::setLoyalty,
        Contact.MIN_RATING, Contact.MAX_RATING, lock);

    if (career) {
      wiring.wireFree(contactRefreshers, connectionControls, connectionModel);
      wiring.wireFree(contactRefreshers, loyaltyControls, loyaltyModel);
    } else {
      wiring.wire(contactRefreshers, connectionControls, false, connectionModel, character, LogCategory.CONTACT);
      wiring.wire(contactRefreshers, loyaltyControls, false, loyaltyModel, character, LogCategory.CONTACT);
    }

    if (lock != null) {
      blockButton(removeBtn, lock);
    } else {
      removeBtn.setOnAction(_ -> {
        character.removeContact(contact);
        build();
        host.onBpChanged();
        host.refreshRows();
      });
    }

    addRowCells(grid, row, nameLabel, editBtn, kindBox(contact, rk, lock),
        modifierButton(contact, rk, lock, validator),
        connectionControls.minus(), connectionValue(connectionControls, contact), connectionControls.plus(),
        connectionControls.costLabel(), loyaltyControls.minus(), loyaltyControls.valueLabel(), loyaltyControls.plus(),
        loyaltyControls.costLabel(), removeBtn);
  }

  /**
   * Connection-Zeile: die Grundstufe 1–6 über +/−, angezeigt mit modifizierter Stufe in Klammern, z.B. „2 (7)“;
   * gesperrt mit {@code lock} (Gabe, Feinde in der Karriere), sonst prüft {@code validator} den Schritt um 1 (Grenze 14,
   * RK S. 132, bei Feinden die Handicap-Grenze).
   */
  private static @NonNull RowModel connectionModel(@NonNull Contact contact, @Nullable String lock,
      @NonNull IntFunction<@Nullable String> validator) {
    return new RatingModel(contact.getName() + " Connection", contact::getConnection, contact::setConnection,
        Contact.MIN_RATING, Contact.MAX_RATING, lock) {
      @Override
      public @NonNull String valueDisplayText() {
        return connectionText(contact);
      }

      @Override
      public @Nullable String incrementProblem() {
        String problem = super.incrementProblem();
        return problem != null ? problem : validator.apply(1);
      }
    };
  }

  /** Wert-Label der Connection mit den Modifikatoren als Tooltip, wenn es welche gibt. */
  private static @NonNull Label connectionValue(@NonNull RowControls controls, @NonNull Contact contact) {
    Label value = controls.valueLabel();
    String text = contact.getModifiersText();
    value.setTooltip(text.isEmpty() ? null : new Tooltip(text));
    return value;
  }

  private static @NonNull String connectionText(@NonNull Contact contact) {
    return contact.getModifiers().isEmpty() ? String.valueOf(contact.getConnection())
        : "%d (%d)".formatted(contact.getConnection(), contact.getModifiedConnection());
  }

  private @NonNull Label nameLabel(@NonNull Contact contact) {
    Label label = new Label(contact.getName());
    label.getStyleClass().add(STYLE_ATTR_NAME);
    Runnable tooltipRefresh = () -> {
      String description = contact.getDescription();
      label.setTooltip(description != null ? new Tooltip(description) : null);
    };
    contactRefreshers.add(tooltipRefresh);
    tooltipRefresh.run();
    return label;
  }

  private static @NonNull Button editButton(@NonNull Runnable action) {
    Button button = new Button("Bearbeiten");
    button.getStyleClass().add(STYLE_BTN_SECONDARY);
    button.setOnAction(_ -> action.run());
    return button;
  }

  private static @NonNull Button removeButton() {
    Button button = new Button("Entfernen");
    button.getStyleClass().add(STYLE_BTN_SECONDARY);
    useIcon(button, FontAwesomeSolid.TRASH);
    return button;
  }

  /** Sperrt einen Knopf mit Grund (Pseudoklasse und Tooltip); ein Klick nennt den Grund. */
  private void blockButton(@NonNull Button button, @NonNull String reason) {
    button.pseudoClassStateChanged(BLOCKED, true);
    button.setTooltip(new Tooltip(reason));
    button.setOnAction(_ -> host.services().warn(button.getText(), reason));
  }

  /**
   * Auswahl der Art (Person, Gruppe, virtuell); nur mit Runner-Kompendium sichtbar, gesperrt mit {@code lock}. Der
   * Wechsel entfernt Modifikatoren, die die neue Art nicht kennt, und wird deshalb nie teurer.
   */
  private @NonNull Node kindBox(@NonNull Contact contact, boolean rk, @Nullable String lock) {
    if (!rk) {
      return new Label();
    }
    ComboBox<ContactKind> box = new ComboBox<>();
    box.getItems().addAll(ContactKind.values());
    box.setConverter(new ContactKindStringConverter());
    box.setValue(contact.getKind());
    if (lock != null) {
      // Deaktivierte Knoten zeigen keinen Tooltip; der Grund hängt deshalb an einer Hülle.
      box.setDisable(true);
      HBox wrapper = new HBox(box);
      Tooltip.install(wrapper, new Tooltip(lock));
      return wrapper;
    }
    box.valueProperty().addListener((_, _, kind) -> {
      if (kind != null && kind != contact.getKind()) {
        contact.setKind(kind);
        build();
        host.onBpChanged();
        host.refreshRows();
      }
    });
    return box;
  }

  /** Knopf für den Modifikatoren-Dialog; nur bei Gruppe und virtuell, Tooltip mit den gewählten Modifikatoren. */
  private @NonNull Node modifierButton(@NonNull Contact contact, boolean rk, @Nullable String lock,
      @NonNull IntFunction<@Nullable String> validator) {
    if (!rk || contact.getKind() == ContactKind.PERSON) {
      return new Label();
    }
    Button button = new Button("Modifikatoren");
    button.getStyleClass().add(STYLE_BTN_SECONDARY);
    useIcon(button, FontAwesomeSolid.SLIDERS_H);
    String text = contact.getModifiersText();
    button.setTooltip(new Tooltip(text.isEmpty() ? "Keine Modifikatoren (RK S. 132)" : text));
    if (lock != null) {
      blockButton(button, lock);
      return button;
    }
    button.setOnAction(_ -> onEditModifiers(contact, validator));
    return button;
  }

  private void onEditModifiers(@NonNull Contact contact, @NonNull IntFunction<@Nullable String> validator) {
    try {
      DialogHandle dialog = host.services().openDialog("ContactModifierDialog.fxml",
          "Modifikatoren: " + contact.getName());
      ContactModifierDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.prefill(contact, validator);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(r -> {
        for (GroupModifier modifier : GroupModifier.values()) {
          if (modifier.isAllowedFor(contact.getKind())) {
            contact.setModifier(modifier, r.modifiers().getOrDefault(modifier, 0));
          }
        }
        NetworkType network = r.networkType();
        if (network != null) {
          contact.setNetworkType(network);
        }
        build();
        host.onBpChanged();
        host.refreshRows();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  // --- Feinde (RK S. 140) ---

  /**
   * Abschnitt Feinde: Art und Modifikatoren wie bei Kontakten, statt Loyalität die Feindschaftsstufe, je Zeile der
   * GP-Bonus und oben die Summe (höchstens 25, RK S. 110). In der Karriere nur im Spielleiter-Modus änderbar.
   */
  private void buildEnemySection(@NonNull Character ch) {
    Label title = new Label("Feinde");
    title.getStyleClass().add(STYLE_SECTION_TITLE);
    Label sum = new Label();
    sum.getStyleClass().add(STYLE_BP_LABEL);
    Runnable sumRefresh = () -> sum.setText("%d / %s".formatted(ch.getQualityCreationCost(ch.getEnemyBonus()),
        ch.qualityPointsText(Character.MAX_ENEMY_BONUS)));
    contactRefreshers.add(sumRefresh);
    sumRefresh.run();
    Button addBtn = iconTextButton("Hinzufügen", FontAwesomeSolid.PLUS, "Feind hinzufügen (Handicap Feind, RK S. 110)");
    String addProblem = ch.getEnemyChangeProblem(2);
    if (addProblem != null) {
      blockButton(addBtn, addProblem);
    } else {
      addBtn.setOnAction(_ -> onAddEnemy(ch));
    }
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    HBox header = new HBox(8, title, spacer, sum, addBtn);
    header.setAlignment(Pos.CENTER_LEFT);
    VBox.setMargin(header, new Insets(16, 0, 6, 0));
    contactsContainer.getChildren().add(header);

    if (ch.getEnemies().isEmpty()) {
      Label empty = new Label(("Keine Feinde. Jeder Feind bringt %s in Höhe von Connection plus Feindschaftsstufe"
          + "%s und +1 Schlechten Ruf (RK S. 110).").formatted(ch.getCreationMethod().getUnit(),
          ch.isKarmaCreation() ? " (× 2)" : ""));
      empty.getStyleClass().add(STYLE_DETAIL_HINT);
      empty.setWrapText(true);
      contactsContainer.getChildren().add(empty);
      return;
    }
    boolean rk = ch.getRuleOptions().isBookEnabled(RUNNER_COMPENDIUM);
    MigPane grid = buildContactGrid(rk, "Feindschaft");
    int row = 1;
    for (Enemy enemy : ch.getEnemies()) {
      addEnemyRow(grid, row++, enemy, ch, rk);
    }
    contactsContainer.getChildren().add(withRightFiller(grid));
  }

  private void addEnemyRow(@NonNull MigPane grid, int row, @NonNull Enemy enemy, @NonNull Character ch, boolean rk) {
    Contact connection = enemy.getConnection();
    String lock = ch.getEnemyChangeProblem(0);
    RowControls connectionControls = RowControls.create();
    RowControls enmityControls = RowControls.create();
    IntFunction<@Nullable String> validator = delta -> ch.getEnemyModifierProblem(enemy, delta);
    RowModel connectionModel = connectionModel(connection, lock, validator);
    RowModel enmityModel = new RatingModel(connection.getName() + " Feindschaft", enemy::getEnmity, enemy::setEnmity,
        Enemy.MIN_ENMITY, Enemy.MAX_ENMITY, lock) {
      @Override
      public @Nullable String incrementProblem() {
        String problem = super.incrementProblem();
        return problem != null ? problem : ch.getEnemyChangeProblem(1);
      }
    };
    wiring.wireFree(contactRefreshers, connectionControls, connectionModel);
    wiring.wireFree(contactRefreshers, enmityControls, enmityModel);
    Label enmityValue = enmityControls.valueLabel();
    Runnable enmityTooltip = () -> enmityValue.setTooltip(new Tooltip(Enemy.enmityDescription(enemy.getEnmity())));
    contactRefreshers.add(enmityTooltip);
    enmityTooltip.run();
    // Eigenes Label: die Kostenspalte der Zeile blendet die Einstellung „Kosten zeigen“ aus.
    Label bonus = new Label();
    bonus.getStyleClass().add(STYLE_ATTR_VALUE);
    Runnable bonusRefresh = () -> bonus.setText(ch.qualityPointsText(enemy.getBonus()));
    contactRefreshers.add(bonusRefresh);
    bonusRefresh.run();

    Button removeBtn = removeButton();
    if (lock != null) {
      blockButton(removeBtn, lock);
    } else {
      removeBtn.setOnAction(_ -> {
        ch.removeEnemy(enemy);
        host.onQualitiesChanged();
        host.onBpChanged();
      });
    }
    addRowCells(grid, row, nameLabel(connection), editButton(() -> onEditContact(connection)),
        kindBox(connection, rk, lock), modifierButton(connection, rk, lock, validator),
        connectionControls.minus(), connectionValue(connectionControls, connection), connectionControls.plus(),
        new Label(),
        enmityControls.minus(), enmityValue, enmityControls.plus(), bonus, removeBtn);
  }

  private void onAddEnemy(@NonNull Character ch) {
    try {
      DialogHandle dialog = host.services().openDialog("ContactEditDialog.fxml", "Feind hinzufügen");
      ContactEditDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(r -> {
        ch.addEnemy(r.name(), r.description());
        host.onQualitiesChanged();
        host.onBpChanged();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void onAddContact() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    // eine neue Connection beginnt mit Connection und Loyalität auf dem Minimum
    String bpProblem = ch.getCreationShortfallProblem(2 * Contact.MIN_RATING * ch.getContactPointCreationCost());
    if (bpProblem != null) {
      host.services().warn("Kontakt hinzufügen", bpProblem);
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("ContactEditDialog.fxml", "Kontakt hinzufügen");
      ContactEditDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(r -> {
        ch.addContact(r.name(), r.description());
        build();
        host.onBpChanged();
        host.refreshRows();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void onEditContact(@NonNull Contact contact) {
    try {
      DialogHandle dialog = host.services().openDialog("ContactEditDialog.fxml", "Kontakt bearbeiten");
      ContactEditDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.prefill(contact);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(r -> {
        contact.setName(r.name());
        contact.setDescription(r.description());
        build();
        host.refreshRows();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }
}
