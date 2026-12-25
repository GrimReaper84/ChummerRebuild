package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.grid.GridSupport.addHeaderRow;
import static de.shalorian.chummer.view.grid.GridSupport.addRowCells;
import static de.shalorian.chummer.view.grid.GridSupport.detailHint;
import static de.shalorian.chummer.view.grid.GridSupport.detailKey;
import static de.shalorian.chummer.view.grid.GridSupport.detailValue;
import static de.shalorian.chummer.view.grid.GridSupport.iconTextButton;
import static de.shalorian.chummer.view.grid.GridSupport.installButton;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_GRID;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_SCROLL;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_BP_LABEL;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_DETAIL_KEY;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_SECTION_TITLE;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearCombatStats;
import de.shalorian.chummer.model.character.gear.GearDataLoader;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.character.vehicle.VehicleCategory;
import de.shalorian.chummer.model.character.vehicle.VehicleModification;
import de.shalorian.chummer.model.character.vehicle.WeaponMount;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.GearSelectDialogController;
import de.shalorian.chummer.view.dialog.VehicleSelectDialogController;
import de.shalorian.chummer.view.dialog.WeaponSelectDialogController;
import de.shalorian.chummer.view.grid.GridSupport;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.tbee.javafx.scene.layout.MigPane;

/**
 * Baut den Tab "Fahrzeuge &amp; Drohnen" nach dem Vorbild von {@code tabVehicles} aus {@code
 * frmCreate.Designer.cs}: Kopfzeile mit Kosten, Werkzeugleiste, links ein Baum der Fahrzeuge
 * (gruppiert nach den Kategorien der GRW-Fahrzeugtabelle S. 397) mit Riggeradapter, Halterungen samt
 * Waffen und Ausrüstung samt Einbauten als Kindknoten, rechts ein Detailbereich. Mitgelieferte Teile
 * stehen zuerst und lassen sich nicht entfernen. Abweichend vom Original fehlen Slots, Matrixattribute,
 * Zubehör an Fahrzeugwaffen, Eigenname, Notizen und Orte ({@code docs/plaene/archiv/fahrzeuge_plan.md}).
 *
 * <p>Regeln werden im Klick-Handler geprüft und als Hinweis gemeldet; Buttons sind nur an die
 * Baumauswahl gebunden (Projektregeln §8). Nach jeder Änderung wird der Tab neu aufgebaut und die
 * Auswahl erhalten. Im Karrieremodus wird jeder Kauf über das Nuyen-Log abgebucht.
 */
public final class VehicleTabBuilder {

  /** Spaltenköpfe des Reichweitenblocks mit den Modifikatoren laut GRW S. 179. */
  private static final String[] RANGE_HEADERS =
      {"Kurz (±0)", "Mittel (−1)", "Weit (−3)", "Extrem (−6)"};

  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  private @Nullable Runnable detailRefresher;

  public VehicleTabBuilder(@NonNull VBox container, @NonNull CharacterTabHost host) {
    this.container = container;
    this.host = host;
  }

  public void build(@NonNull Character character) {
    build(character, null);
  }

  /**
   * Baut nur den Detailbereich der Auswahl neu: Fahrzeugpools hängen an Fertigkeiten, Verletzung, Implantaten und am
   * aktiven Kommlink des Charakters.
   */
  public void refresh() {
    if (detailRefresher != null) {
      detailRefresher.run();
    }
  }

  /** Baut den Tab neu auf und wählt den Knoten von {@code selected} aus, falls angegeben. */
  private void build(@NonNull Character character, @Nullable Object selected) {
    container.getChildren().clear();
    TreeView<VehicleTreeEntry> tree = new TreeView<>();
    tree.setShowRoot(false);
    tree.setMinWidth(240);

    VBox details = new VBox(12);
    details.setPadding(new Insets(0, 0, 0, 16));
    Runnable showSelected = () -> showDetails(details, selectedEntry(tree), character);
    tree.getSelectionModel().selectedItemProperty().addListener((_, _, _) -> showSelected.run());
    detailRefresher = showSelected;

    TreeItem<VehicleTreeEntry> toSelect = fillTree(tree, character, selected);
    if (toSelect != null) {
      tree.getSelectionModel().select(toSelect); // Listener füllt den Detailbereich
      tree.scrollTo(tree.getRow(toSelect));
    } else {
      showSelected.run();
    }

    ScrollPane detailScroll = new ScrollPane(details);
    detailScroll.setFitToWidth(true);
    detailScroll.getStyleClass().add(STYLE_ATTR_SCROLL);
    SplitPane split = new SplitPane(tree, detailScroll);
    split.setDividerPositions(0.35);
    VBox.setVgrow(split, Priority.ALWAYS);

    container.getChildren().addAll(buildHeader(character), buildToolbar(character, tree), split);
  }

  /**
   * Füllt den Baum: je belegter Kategorie ein aufgeklappter Knoten in GRW-Reihenfolge, darunter die
   * Fahrzeuge in Kaufreihenfolge mit Riggeradapter, Halterungen (Waffe als Kind), mitgelieferter und
   * gekaufter Ausrüstung (Einbauten als Kinder).
   *
   * @return der Knoten von {@code selected} (Fahrzeug, Halterung, Waffe oder Gegenstand), oder
   *     {@code null}
   */
  @SuppressWarnings("ReferenceEquality") // Identität gewollt: dieselbe Instanz wie die Auswahl
  private static @Nullable TreeItem<VehicleTreeEntry> fillTree(
      @NonNull TreeView<VehicleTreeEntry> tree, @NonNull Character character,
      @Nullable Object selected) {
    Map<VehicleCategory, TreeItem<VehicleTreeEntry>> groups = new EnumMap<>(VehicleCategory.class);
    TreeItem<VehicleTreeEntry> selectedItem = null;
    for (Vehicle vehicle : character.getEquipment().getVehicles()) {
      TreeItem<VehicleTreeEntry> group = groups.computeIfAbsent(vehicle.getData().category(),
          category -> expanded(VehicleTreeEntry.ofCategory(category)));
      TreeItem<VehicleTreeEntry> item = expanded(VehicleTreeEntry.ofVehicle(vehicle));
      group.getChildren().add(item);
      if (vehicle == selected) {
        selectedItem = item;
      }
      if (vehicle.hasRiggerAdapter()) {
        item.getChildren().add(new TreeItem<>(VehicleTreeEntry.ofRiggerAdapter(vehicle)));
      }
      for (WeaponMount mount : vehicle.getMounts()) {
        TreeItem<VehicleTreeEntry> mountItem = expanded(VehicleTreeEntry.ofMount(vehicle, mount));
        item.getChildren().add(mountItem);
        if (mount == selected) {
          selectedItem = mountItem;
        }
        Weapon weapon = mount.getWeapon();
        if (weapon != null) {
          TreeItem<VehicleTreeEntry> weaponItem =
              new TreeItem<>(VehicleTreeEntry.ofWeapon(vehicle, mount, weapon));
          mountItem.getChildren().add(weaponItem);
          if (weapon == selected) {
            selectedItem = weaponItem;
          }
        }
      }
      for (Gear gear : vehicle.getIncludedGear()) {
        selectedItem = addGearItem(item, vehicle, gear, selected, selectedItem);
      }
      for (Gear gear : vehicle.getGear()) {
        selectedItem = addGearItem(item, vehicle, gear, selected, selectedItem);
      }
      for (Gear upgrade : vehicle.getMatrixUpgrades()) {
        selectedItem = addGearItem(item, vehicle, upgrade, selected, selectedItem);
      }
    }
    TreeItem<VehicleTreeEntry> root = new TreeItem<>();
    root.getChildren().addAll(groups.values());
    tree.setRoot(root);
    return selectedItem;
  }

  /** Hängt einen Gegenstand samt Einbauten an und liefert den Knoten der Auswahl. */
  @SuppressWarnings("ReferenceEquality") // Identität gewollt: dieselbe Instanz wie die Auswahl
  private static @Nullable TreeItem<VehicleTreeEntry> addGearItem(
      @NonNull TreeItem<VehicleTreeEntry> parent, @NonNull Vehicle vehicle, @NonNull Gear gear,
      @Nullable Object selected, @Nullable TreeItem<VehicleTreeEntry> selectedItem) {
    TreeItem<VehicleTreeEntry> item = expanded(VehicleTreeEntry.ofGear(vehicle, gear));
    parent.getChildren().add(item);
    TreeItem<VehicleTreeEntry> result = gear == selected ? item : selectedItem;
    for (Gear child : gear.getInstalled()) {
      TreeItem<VehicleTreeEntry> childItem = new TreeItem<>(VehicleTreeEntry.ofGear(vehicle, child));
      item.getChildren().add(childItem);
      if (child == selected) {
        result = childItem;
      }
    }
    return result;
  }

  private static @NonNull TreeItem<VehicleTreeEntry> expanded(@NonNull VehicleTreeEntry entry) {
    TreeItem<VehicleTreeEntry> item = new TreeItem<>(entry);
    item.setExpanded(true);
    return item;
  }

  private static @Nullable VehicleTreeEntry selectedEntry(@NonNull TreeView<VehicleTreeEntry> tree) {
    TreeItem<VehicleTreeEntry> item = tree.getSelectionModel().getSelectedItem();
    return item == null ? null : item.getValue();
  }

  /** Das Fahrzeug des gewählten Knotens, oder {@code null} (nichts bzw. ein Kategorieknoten). */
  private static @Nullable Vehicle selectedVehicle(@NonNull TreeView<VehicleTreeEntry> tree) {
    VehicleTreeEntry entry = selectedEntry(tree);
    return entry == null ? null : entry.vehicle();
  }

  private @NonNull HBox buildHeader(@NonNull Character character) {
    Label costLabel = new Label("Kosten: " + Numbers.nuyen(character.getEquipment().getVehicleNuyenCost()));
    costLabel.getStyleClass().add(STYLE_BP_LABEL);

    HBox header = new HBox(12);
    header.setAlignment(Pos.CENTER_LEFT);
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    header.getChildren().addAll(spacer, costLabel);
    VBox.setMargin(header, new Insets(0, 0, 12, 0));
    return header;
  }

  private @NonNull FlowPane buildToolbar(@NonNull Character character,
      @NonNull TreeView<VehicleTreeEntry> tree) {
    Button addBtn = iconTextButton("Hinzufügen", FontAwesomeSolid.PLUS, "Fahrzeug hinzufügen");
    addBtn.setOnAction(_ -> onAddVehicle(character));

    // Bindungen nur an die Baumauswahl (UI-Zustand); Regeln prüfen die Handler.
    Button riggerBtn = vehicleButton("Riggeradapter", "Riggeradapter einbauen", FontAwesomeSolid.GAMEPAD, tree);
    riggerBtn.setOnAction(_ -> withVehicle(tree, v -> onAddRiggerAdapter(character, v)));

    Button mountBtn = vehicleButton("Halterung", "Waffenhalterung einbauen", FontAwesomeSolid.CROSSHAIRS, tree);
    mountBtn.setOnAction(_ -> withVehicle(tree, v -> onAddMount(character, v)));

    Button weaponBtn = vehicleButton("Waffe", "Waffe in Halterung einsetzen", FontAwesomeSolid.BULLSEYE, tree);
    weaponBtn.setOnAction(_ -> {
      VehicleTreeEntry entry = selectedEntry(tree);
      Vehicle vehicle = entry == null ? null : entry.vehicle();
      if (entry != null && vehicle != null) {
        onMountWeapon(character, vehicle, entry.mount());
      }
    });

    Button matrixBtn = vehicleButton("Matrix-Upgrade", "Matrix-Upgrade einbauen", FontAwesomeSolid.MICROCHIP, tree);
    matrixBtn.setOnAction(_ -> withVehicle(tree, v -> onAddMatrixUpgrade(character, v)));

    Button gearBtn = vehicleButton("Ausrüstung", "Ausrüstung ins Fahrzeug legen", FontAwesomeSolid.BOX_OPEN, tree);
    gearBtn.setOnAction(_ -> withVehicle(tree, v -> onAddGear(character, v)));

    Button installBtn = installButton("In ausgewählten Gegenstand einbauen");
    installBtn.disableProperty().bind(Bindings.createBooleanBinding(() -> {
      VehicleTreeEntry entry = selectedEntry(tree);
      Gear gear = entry == null ? null : entry.gear();
      return gear == null || gear.getData().accepts().isEmpty();
    }, tree.getSelectionModel().selectedItemProperty()));
    installBtn.setOnAction(_ -> {
      VehicleTreeEntry entry = selectedEntry(tree);
      Gear gear = entry == null ? null : entry.gear();
      Vehicle vehicle = entry == null ? null : entry.vehicle();
      if (gear != null && vehicle != null) {
        onInstall(character, vehicle, gear);
      }
    });

    Button removeBtn = iconTextButton("Entfernen", FontAwesomeSolid.TRASH, "Auswahl entfernen");
    removeBtn.disableProperty().bind(Bindings.createBooleanBinding(
        () -> selectedVehicle(tree) == null, tree.getSelectionModel().selectedItemProperty()));
    removeBtn.setOnAction(_ -> {
      VehicleTreeEntry entry = selectedEntry(tree);
      if (entry != null) {
        onRemove(character, entry);
      }
    });

    // Verkaufen (Karriere): nur das ganze Fahrzeug samt Ausstattung
    Button sellBtn = host.services().sellButton(character, "Ausgewähltes Fahrzeug verkaufen",
        tree.getSelectionModel().selectedItemProperty(), () -> {
          VehicleTreeEntry entry = selectedEntry(tree);
          return entry == null || !entry.isVehicle() ? null : entry.vehicle();
        }, Vehicle::getName, Vehicle::getNuyenCost, vehicle -> {
          character.getEquipment().removeVehicle(vehicle);
          onChanged(character, null);
        });

    // Umbrechen statt kürzen: mit Text passen die neun Knöpfe nicht immer in eine Zeile (ADR-071).
    FlowPane toolbar = new FlowPane(8, 8, sellBtn, removeBtn, installBtn, gearBtn, matrixBtn, weaponBtn, mountBtn,
        riggerBtn, addBtn);
    toolbar.setAlignment(Pos.CENTER_RIGHT);
    VBox.setMargin(toolbar, new Insets(0, 0, 8, 0));
    return toolbar;
  }

  /** Button, der nur mit einem gewählten Fahrzeug (oder einem seiner Kindknoten) aktiv ist. */
  private static @NonNull Button vehicleButton(@NonNull String text, @NonNull String tooltip,
      @NonNull FontAwesomeSolid icon, @NonNull TreeView<VehicleTreeEntry> tree) {
    Button button = iconTextButton(text, icon, tooltip);
    button.disableProperty().bind(Bindings.createBooleanBinding(
        () -> selectedVehicle(tree) == null, tree.getSelectionModel().selectedItemProperty()));
    return button;
  }

  private static void withVehicle(@NonNull TreeView<VehicleTreeEntry> tree,
      @NonNull Consumer<Vehicle> action) {
    Vehicle vehicle = selectedVehicle(tree);
    if (vehicle != null) {
      action.accept(vehicle);
    }
  }

  // ── Detailbereich ─────────────────────────────────────────

  private void showDetails(@NonNull VBox details, @Nullable VehicleTreeEntry entry,
      @NonNull Character character) {
    details.getChildren().clear();
    Vehicle vehicle = entry == null ? null : entry.vehicle();
    if (entry == null || vehicle == null) {
      details.getChildren().add(detailHint(character.getEquipment().getVehicles().isEmpty()
          ? "Keine Fahrzeuge oder Drohnen gekauft"
          : "Fahrzeug auswählen, um seine Werte zu sehen"));
      return;
    }
    Weapon weapon = entry.weapon();
    WeaponMount mount = entry.mount();
    Gear gear = entry.gear();
    if (weapon != null) {
      showWeaponDetails(details, weapon);
    } else if (mount != null) {
      showTextDetails(details, VehicleModification.WEAPON_MOUNT.getDisplayName(),
          VehicleDetails.mountText(vehicle, mount)
              + ". Platz für eine Waffe bis LMG und 250 Schuss (GRW S. 395).");
    } else if (entry.riggerAdapter()) {
      showTextDetails(details, VehicleModification.RIGGER_ADAPTER.getDisplayName(),
          vehicle.isRiggerAdapterIncluded()
              ? "Bei Drohnen serienmäßig eingebaut (GRW S. 398)."
              : "Nachgerüstet (" + Numbers.nuyen(VehicleModification.RIGGER_ADAPTER.cost()) + "). Damit kann ein"
                  + " Charakter mit Riggerkontrolle das Fahrzeug riggen (GRW S. 395).");
    } else if (gear != null) {
      showGearDetails(details, gear, character, host, () -> onChanged(character, gear));
      if (vehicle.isIncluded(gear)) {
        details.getChildren().add(detailHint("Mit dem Fahrzeug geliefert, im Preis enthalten."));
      }
    } else {
      showVehicleDetails(details, VehicleDetails.of(vehicle));
      details.getChildren().add(VehicleCombatSection.build(character, vehicle, this::refresh));
    }
  }

  private static void showVehicleDetails(@NonNull VBox details, @NonNull VehicleDetails d) {
    Label title = new Label(d.name());
    title.getStyleClass().add(STYLE_SECTION_TITLE);
    MigPane grid = new MigPane("", "[][]24[][]24[][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    addRowCells(grid, 0, detailKey("Kategorie"), detailValue(d.category()),
        detailKey("Handling"), detailValue(d.handling()),
        detailKey("Beschl."), detailValue(d.accel()));
    addRowCells(grid, 1, detailKey("Geschw."), detailValue(d.speed()),
        detailKey("Pilot"), detailValue(d.pilot()),
        detailKey("Rumpf"), detailValue(d.body()));
    addRowCells(grid, 2, detailKey("Panzerung"), detailValue(d.armor()),
        detailKey("Sensor"), detailValue(d.sensor()),
        detailKey("Gerätestufe"), detailValue(d.deviceRating()));
    addRowCells(grid, 3, detailKey("Zustandsmonitor"), detailValue(d.conditionMonitor()),
        detailKey("Halterungen"), detailValue(d.mounts()),
        detailKey("Riggeradapter"), detailValue(d.riggerAdapter()));
    addRowCells(grid, 4, detailKey("Verf."), detailValue(d.availability()),
        detailKey("Preis"), detailValue(d.cost()),
        detailKey("Quelle"), detailValue(d.source()));
    addRowCells(grid, 5, detailKey("Matrix"), detailValue(d.matrix()));
    Label included = detailHint("Mitgeliefert: " + d.included());
    included.setWrapText(true);
    details.getChildren().addAll(title, grid, included);
    if (!d.note().isEmpty()) {
      Label note = detailHint(d.note());
      note.setWrapText(true);
      details.getChildren().add(note);
    }
  }

  private static void showWeaponDetails(@NonNull VBox details, @NonNull Weapon weapon) {
    WeaponDetails d = WeaponDetails.ofMounted(weapon);
    Label title = new Label(d.name());
    title.getStyleClass().add(STYLE_SECTION_TITLE);
    details.getChildren().addAll(title, buildValueGrid(d),
        buildRangeSection(d),
        detailHint("Fahrzeugwaffe: nur Tabellenwerte, Würfelpools für Rigger und Drohnen folgen später"
            + " (GRW S. 203, 287)."));
    if (!d.note().isEmpty()) {
      Label note = detailHint(d.note());
      note.setWrapText(true);
      details.getChildren().add(note);
    }
  }

  /**
   * Werte eines Gegenstands im Fahrzeug, mit Mengen-Stepper bei teilbaren Gegenständen. Früher teilte sich die Seite
   * Ausrüstung diese Ansicht; seit ADR-099 hat sie ihr eigenes Detail, diese alte Ansicht bleibt bis zum Plan der
   * Fahrzeugseite. Foki, Talentsofts und laufende Programme gibt es nur in der eigenen Ausrüstung, daher fehlen sie
   * hier.
   *
   * @param onChanged baut den Bereich nach einer Mengenänderung neu auf
   */
  private static void showGearDetails(@NonNull VBox details, @NonNull Gear gear,
      @NonNull Character character, @NonNull CharacterTabHost host, @NonNull Runnable onChanged) {
    GearDetails d = GearDetails.of(gear);
    Label title = new Label(d.name());
    title.getStyleClass().add(STYLE_SECTION_TITLE);

    MigPane grid = new MigPane("", "[][]24[][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    addRowCells(grid, 0, detailKey("Tabelle"), detailValue(d.category()),
        detailKey("Stufe"), detailValue(d.rating()));
    addRowCells(grid, 1, detailKey("Gerätestufe"), detailValue(d.deviceRating()),
        detailKey("Verf."), detailValue(d.availability()));
    addRowCells(grid, 2, detailKey("Menge"), gear.getData().isSingleItem()
            ? detailValue(d.quantity())
            : GearQuantityStepper.create(gear, character, host, onChanged),
        detailKey("Preis"), detailValue(d.packPrice()));
    addRowCells(grid, 3, detailKey(gear.getInstalled().isEmpty()
            ? "Gesamtpreis" : "Gesamtpreis (inkl. Einbauten)"), detailValue(d.totalCost()),
        detailKey("Quelle"), detailValue(d.source()));
    int row = 4;
    if (!d.extraLabel().isEmpty()) {
      addRowCells(grid, row++, detailKey(d.extraLabel()), detailValue(d.extra()));
    }
    GearCombatStats combat = d.combat();
    if (combat != null) {
      boolean ammo = d.ammunition();
      addRowCells(grid, row++, detailKey(ammo ? "Schadensmod." : "Schaden"),
          detailValue(combat.damage()), detailKey(ammo ? "PB-Mod." : "PB"),
          detailValue(combat.armorPiercing()));
      addRowCells(grid, row++, detailKey(ammo ? "Panzerung" : "Sprengwirkung"),
          detailValue(ammo ? combat.armorType() : combat.blast()));
    }
    if (!d.capacity().isEmpty()) {
      addRowCells(grid, row++, detailKey("Kapazität"), detailValue(d.capacity()));
    }
    if (d.commlink()) {
      addRowCells(grid, row++, detailKey("Prozessor"), detailValue(d.processor()),
          detailKey("Signal"), detailValue(d.signal()));
      addRowCells(grid, row++, detailKey("Firewall"), detailValue(d.firewall()),
          detailKey("System"), detailValue(d.system()));
      addRowCells(grid, row, detailKey("Programme"), detailValue(d.processorLimit()));
    }
    details.getChildren().addAll(title, grid);
    if (!d.note().isEmpty()) {
      Label note = detailHint(d.note());
      note.setWrapText(true);
      details.getChildren().add(note);
    }
  }

  private static void showTextDetails(@NonNull VBox details, @NonNull String title,
      @NonNull String text) {
    Label titleLabel = new Label(title);
    titleLabel.getStyleClass().add(STYLE_SECTION_TITLE);
    Label textLabel = detailHint(text);
    textLabel.setWrapText(true);
    details.getChildren().addAll(titleLabel, textLabel);
  }

  // ── Aktionen ──────────────────────────────────────────────

  private void onAddVehicle(@NonNull Character character) {
    try {
      DialogHandle dialog = host.services().openDialog("VehicleSelectDialog.fxml", "Fahrzeug hinzufügen");
      VehicleSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(vehicle -> {
        if (character.isCreated() && host.services().nuyenChargeFailed(character,
            "Kauf: " + vehicle.getName(), vehicle.getNuyenCost())) {
          return;
        }
        character.getEquipment().addVehicle(vehicle);
        onChanged(character, vehicle);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void onAddRiggerAdapter(@NonNull Character character, @NonNull Vehicle vehicle) {
    String problem = vehicle.riggerAdapterProblem();
    if (problem != null) {
      host.services().warn("Kein Riggeradapter möglich", problem);
      return;
    }
    if (!chargeModification(character, vehicle, VehicleModification.RIGGER_ADAPTER)) {
      return;
    }
    vehicle.installRiggerAdapter();
    onChanged(character, vehicle);
  }

  private void onAddMount(@NonNull Character character, @NonNull Vehicle vehicle) {
    String problem = vehicle.mountProblem();
    if (problem != null) {
      host.services().warn("Keine weitere Waffenhalterung", problem);
      return;
    }
    if (!chargeModification(character, vehicle, VehicleModification.WEAPON_MOUNT)) {
      return;
    }
    onChanged(character, vehicle.addMount());
  }

  /**
   * Prüft die Verfügbarkeit einer Modifikation und bucht sie im Karrieremodus ab. Die beiden
   * GRW-Modifikationen (Verf. 4 bzw. 8V, GRW S. 395) liegen unter der Erschaffungsgrenze, die Prüfung
   * schlägt derzeit also nie an; sie bleibt für künftige Modifikationen aus weiteren Tabellen.
   *
   * @return true, wenn eingebaut werden darf
   */
  private boolean chargeModification(@NonNull Character character, @NonNull Vehicle vehicle,
      @NonNull VehicleModification mod) {
    if (!character.getEquipment().isAvailableForInstall(mod.availability(), 0)) {
      host.services().warn("Nicht verfügbar",
          mod.getDisplayName() + " ist bei der Erschaffung nicht verfügbar");
      return false;
    }
    return !(character.isCreated() && host.services().nuyenChargeFailed(character,
        "Kauf: " + mod.getDisplayName() + " für " + vehicle.getName(), mod.cost()));
  }

  /**
   * Setzt eine Waffe in die gewählte Halterung bzw. – ist das Fahrzeug selbst gewählt – in die erste
   * freie Halterung.
   */
  private void onMountWeapon(@NonNull Character character, @NonNull Vehicle vehicle,
      @Nullable WeaponMount selectedMount) {
    WeaponMount mount = selectedMount != null ? selectedMount : vehicle.firstFreeMount();
    if (mount == null) {
      host.services().warn("Keine freie Waffenhalterung", vehicle.getName()
          + " hat keine freie Waffenhalterung; zuerst eine Waffenhalterung einbauen.");
      return;
    }
    if (mount.getWeapon() != null) {
      host.services().warn("Halterung belegt", "Die gewählte Waffenhalterung ist bereits belegt.");
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("WeaponSelectDialog.fxml",
          "Waffe für " + vehicle.getName());
      WeaponSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setMountTarget(character);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(weapon -> {
        String problem = vehicle.weaponProblem(mount, weapon.getData());
        if (problem != null) {
          host.services().warn("Waffe passt nicht", problem);
          return;
        }
        if (character.isCreated() && host.services().nuyenChargeFailed(character,
            "Kauf: " + weapon.getDisplayName() + " für " + vehicle.getName(),
            weapon.getTotalNuyenCost())) {
          return;
        }
        vehicle.mountWeapon(mount, weapon);
        onChanged(character, weapon);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void onAddGear(@NonNull Character character, @NonNull Vehicle vehicle) {
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml",
          "Ausrüstung für " + vehicle.getName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(gear -> {
        if (character.isCreated() && host.services().nuyenChargeFailed(character,
            "Kauf: " + gear.getDisplayName() + " für " + vehicle.getName(), gear.getNuyenCost())) {
          return;
        }
        onChanged(character, vehicle.addGear(gear));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /**
   * Kauft ein Hardware-Modul oder Softwarepaket für {@code vehicle} (GRW S. 260/261); im Karrieremodus wird der Preis
   * nach Bestätigung abgebucht.
   */
  private void onAddMatrixUpgrade(@NonNull Character character, @NonNull Vehicle vehicle) {
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml",
          "Matrix-Upgrade für " + vehicle.getName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setVehicleUpgradeTarget(character, vehicle);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(upgrade -> {
        if (character.isCreated() && host.services().nuyenChargeFailed(character,
            "Kauf: " + upgrade.getDisplayName() + " für " + vehicle.getName(), upgrade.getNuyenCost())) {
          return;
        }
        vehicle.addMatrixUpgrade(upgrade);
        onChanged(character, upgrade);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void onInstall(@NonNull Character character, @NonNull Vehicle vehicle,
      @NonNull Gear device) {
    // Prüfung im Handler statt Sperre aus Live-Zustand (Projektregeln §8)
    if (!device.canInstallAnyOf(GearDataLoader.getAllGear().values())) {
      String capacity = GearDetails.of(device).capacity();
      host.services().warn("Kein Einbau möglich", device.getName() + ": kein weiterer Einbau möglich"
          + (capacity.isEmpty() ? "" : " (Kapazität " + capacity + ")")
          + "; zuerst einen Einbau entfernen.");
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml",
          "Einbau in " + device.getDisplayName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setInstallTarget(character, device);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(child -> {
        if (character.isCreated() && host.services().nuyenChargeFailed(character,
            "Kauf: " + child.getDisplayName() + " für " + vehicle.getName(),
            child.getNuyenCost())) {
          return;
        }
        device.install(child);
        onChanged(character, child);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /**
   * Entfernt den gewählten Knoten: Fahrzeug (nach Rückfrage), nachgerüsteten Riggeradapter oder
   * Halterung, Waffe, gekauften Gegenstand oder Einbau. Mitgelieferte Teile bleiben mit Hinweis.
   * Im Karrieremodus wird nichts erstattet (wie bei Ausrüstung und Waffen).
   */
  private void onRemove(@NonNull Character character, @NonNull VehicleTreeEntry entry) {
    Vehicle vehicle = entry.vehicle();
    if (vehicle == null) {
      return;
    }
    WeaponMount mount = entry.mount();
    Gear gear = entry.gear();
    if (entry.isVehicle()) {
      if (host.services().confirmYesNo("Fahrzeug entfernen",
          "\"" + vehicle.getName() + "\" samt Ausstattung wirklich entfernen?", "")) {
        character.getEquipment().removeVehicle(vehicle);
        onChanged(character, null);
      }
    } else if (entry.weaponNode() && mount != null) {
      vehicle.unmountWeapon(mount);
      onChanged(character, mount);
    } else if (mount != null) {
      if (mount.isIncluded()) {
        warnIncluded(VehicleModification.WEAPON_MOUNT.getDisplayName());
        return;
      }
      vehicle.removeMount(mount);
      onChanged(character, vehicle);
    } else if (entry.riggerAdapter()) {
      if (vehicle.isRiggerAdapterIncluded()) {
        warnIncluded(VehicleModification.RIGGER_ADAPTER.getDisplayName());
        return;
      }
      vehicle.removeRiggerAdapter();
      onChanged(character, vehicle);
    } else if (gear != null && vehicle.getMatrixUpgrades().contains(gear)) {
      vehicle.removeMatrixUpgrade(gear);
      onChanged(character, vehicle);
    } else if (gear != null) {
      if (vehicle.isIncluded(gear)) {
        warnIncluded(gear.getName());
        return;
      }
      vehicle.removeGear(gear);
      onChanged(character, vehicle);
    }
  }

  private void warnIncluded(@NonNull String name) {
    host.services().warn("Mitgeliefert",
        name + " ist im Fahrzeug enthalten und kann nicht entfernt werden.");
  }

  private void onChanged(@NonNull Character character, @Nullable Object selected) {
    build(character, selected);
    host.onNuyenSpentChanged();
  }

  /**
   * Werte der Halterungswaffe in Label/Wert-Paaren, gruppiert wie die Detail-Labels in {@code tabWeapons} (bis
   * ADR-096 gemeinsam mit der Waffen-Seite; bleibt bis zur Umstellung der Fahrzeuge auf die Bausteine).
   */
  private static @NonNull MigPane buildValueGrid(@NonNull WeaponDetails d) {
    MigPane grid = new MigPane("", "[][]24[][]24[][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    Label pool = DicePoolLabel.create();
    DicePoolLabel.show(pool, Optional.ofNullable(d.dicePool()), d.skillRating(), d.specialization());
    addRowCells(grid, 0, detailKey("Kategorie"), detailValue(d.category()),
        detailKey("Fertigkeit"), detailValue(d.skill()),
        detailKey("Würfelpool"), pool);
    addRowCells(grid, 1, detailKey("Schaden"), damage(d),
        detailKey("RK"), detailValue(d.recoil()),
        detailKey("PB"), detailValue(d.armorPiercing()));
    addRowCells(grid, 2, detailKey("RW"), detailValue(d.reach()),
        detailKey("Modus"), detailValue(d.mode()),
        detailKey("Munition"), detailValue(d.ammo()));
    addRowCells(grid, 3, detailKey("Verf."), detailValue(d.availability()),
        detailKey("Preis"), detailValue(d.cost()),
        detailKey("Quelle"), detailValue(d.source()));
    if (!d.armorType().isEmpty()) {
      addRowCells(grid, 4, detailKey("Panzerung"), detailValue(d.armorType()));
    }
    return grid;
  }

  /** Berechneter Schaden, bei einer GRW-Formel mit dieser klein dahinter. */
  private static @NonNull Node damage(@NonNull WeaponDetails d) {
    if (d.damageFormula().isEmpty()) {
      return detailValue(d.damage());
    }
    HBox box = new HBox(6, detailValue(d.damage()), detailHint("(GRW: " + d.damageFormula() + ")"));
    box.setAlignment(Pos.BASELINE_LEFT);
    return box;
  }

  /** Reichweitenstufen mit den GRW-Modifikatoren als Spaltenköpfe (S. 179). */
  private static @NonNull VBox buildRangeSection(@NonNull WeaponDetails d) {
    Label title = new Label("Reichweiten");
    title.getStyleClass().add(STYLE_DETAIL_KEY);
    if (d.rangeBands().isEmpty()) {
      return new VBox(4, title, detailHint("Nahkampfwaffe, Reichweite siehe RW"));
    }
    MigPane grid = new MigPane("", "[center]24[center]24[center]24[center]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    addHeaderRow(grid, RANGE_HEADERS);
    addRowCells(grid, 1,
        d.rangeBands().stream().map(GridSupport::detailValue).toArray(Node[]::new));
    return new VBox(4, title, grid, detailHint(d.rangeNote()));
  }
}
