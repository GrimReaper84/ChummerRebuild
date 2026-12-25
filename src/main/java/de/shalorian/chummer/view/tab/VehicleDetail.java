package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.character.vehicle.VehicleModification;
import de.shalorian.chummer.model.character.vehicle.VehiclePools;
import de.shalorian.chummer.model.character.vehicle.WeaponMount;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.SectionHeader;
import de.shalorian.chummer.view.component.StatTile;
import de.shalorian.chummer.view.component.Tone;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Einzelheiten eines Fahrzeugs rechts neben der Liste (ADR-100), Texte aus {@link VehicleDetails}:
 * <ol>
 *   <li>Kategorie, Name, Quelle, Grundpreis und Verfügbarkeit, rechts die Fahrzeugprobe als Fahrer (GRW S. 198);</li>
 *   <li>Werte als Kacheln (GRW S. 397, Sensor mit Durchschnitt eingebauter Sensoren S. 380, Gerätestufe S. 261);</li>
 *   <li>Würfelpools (S. 287), Halterungen &amp; Waffen, Riggeradapter (S. 395, 398), Ausrüstung, Matrix (S. 260/261)
 *       und Zustandsmonitor (S. 197);</li>
 *   <li>Mitgeliefert, Hinweis und Quelle.</li>
 * </ol>
 * Abweichend von der Vorlage stehen die Knöpfe in den Abschnitten statt in einer Leiste, und die Teile werden in
 * Tabellen bedient statt als eigene Einträge (Nutzerentscheidung 2026-12-25).
 */
final class VehicleDetail {

  private static final double TILE_WIDTH = 96;

  private VehicleDetail() {
  }

  /**
   * @param openMounts aufgeklappte Halterungen, {@code openGear} aufgeklappte Gegenstände; gehören der Karte, damit
   *                   sie den Neuaufbau nach einer Änderung überstehen
   */
  static @NonNull Node of(@NonNull Character character, @NonNull Vehicle vehicle, @NonNull VehicleActions actions,
      @NonNull Set<WeaponMount> openMounts, @NonNull Set<Gear> openGear) {
    VehicleDetails d = VehicleDetails.of(vehicle);
    return new VBox(16, head(character, vehicle, d), values(vehicle, d),
        VehicleCombatSection.pools(character, vehicle),
        VehicleMountSection.of(vehicle, actions, openMounts),
        riggerAdapter(vehicle, actions),
        VehicleGearSection.of(vehicle, actions, openGear),
        matrix(vehicle, d, actions),
        VehicleCombatSection.damage(character, vehicle, actions),
        includedNoteAndSource(d));
  }

  private static @NonNull Node head(@NonNull Character character, @NonNull Vehicle vehicle,
      @NonNull VehicleDetails d) {
    AppText title = AppText.headline(d.name());
    title.setWrapText(true);
    HBox titleRow = new HBox(8, title);
    titleRow.setAlignment(Pos.CENTER_LEFT);
    if (vehicle.isDestroyed()) {
      titleRow.getChildren().add(new Badge("zerstört", Tone.WARNING));
    }
    AppText subtitle = AppText.small("%s · Grundpreis %s · Verf. %s".formatted(d.source(),
        Numbers.nuyen(vehicle.getData().cost()), d.availability()));
    subtitle.setWrapText(true);
    VBox text = new VBox(4, AppText.overline(d.category()), titleRow, subtitle);
    HBox.setHgrow(text, Priority.ALWAYS);

    Optional<DicePool> driver = VehiclePools.driverPool(character, vehicle);
    AppText pool = AppText.numberSmall(driver.map(p -> Numbers.integer(p.dice())).orElse(Numbers.NO_VALUE));
    pool.setTooltip(new Tooltip(driver.map(DicePool::breakdown)
        .orElse(vehicle.getData().skill() + " ohne Fertigkeitswert nicht möglich")));
    HBox driverBox = new HBox(6, AppText.small("Fahrerprobe:"), pool);
    driverBox.setAlignment(Pos.CENTER_LEFT);
    driverBox.setMinWidth(Region.USE_PREF_SIZE);
    HBox head = new HBox(12, text, driverBox);
    head.setAlignment(Pos.TOP_LEFT);
    return head;
  }

  private static @NonNull Node values(@NonNull Vehicle vehicle, @NonNull VehicleDetails d) {
    return new AdaptiveGrid(TILE_WIDTH, 4,
        StatTile.of("Handling", d.handling(), "Handling (GRW S. 397)"),
        StatTile.of("Beschl.", d.accel(), "Beschleunigung"),
        StatTile.of("Geschw.", d.speed(), "Höchstgeschwindigkeit"),
        StatTile.of("Pilot", d.pilot(), "Pilotstufe"),
        StatTile.of("Rumpf", d.body(), "Rumpf"),
        StatTile.of("Panzerung", d.armor(), "Panzerung"),
        StatTile.of("Sensor", sensor(vehicle),
            "Sensorstufe, dahinter der Durchschnitt der eingebauten Sensoren (GRW S. 380)"),
        StatTile.of("Gerätest.", d.deviceRating(), "Gerätestufe (GRW S. 261)"),
        StatTile.of("Gesamtpreis", Numbers.nuyen(vehicle.getNuyenCost()),
            "Grundpreis " + Numbers.nuyen(vehicle.getData().cost()) + " plus Ausstattung"));
  }

  /** Sensorstufe, mit eingebauten Sensoren kurz „3 · Ø 4“, damit es in die Kachel passt. */
  private static @NonNull String sensor(@NonNull Vehicle vehicle) {
    String rating = Numbers.integer(vehicle.getData().sensor());
    OptionalInt average = vehicle.getAverageSensorRating();
    return average.isPresent() ? rating + " · Ø " + average.getAsInt() : rating;
  }

  private static @NonNull Node riggerAdapter(@NonNull Vehicle vehicle, @NonNull VehicleActions actions) {
    AppButton button = null;
    String state;
    if (vehicle.isRiggerAdapterIncluded()) {
      state = "Mitgeliefert, bei Drohnen serienmäßig (GRW S. 398).";
    } else if (vehicle.isRiggerAdapterPurchased()) {
      state = "Nachgerüstet (%s, GRW S. 395).".formatted(Numbers.nuyen(VehicleModification.RIGGER_ADAPTER.cost()));
      button = AppButton.tertiary("Ausbauen", () -> actions.removeRiggerAdapter(vehicle));
    } else {
      state = "Keiner; damit kann ein Charakter mit Riggerkontrolle das Fahrzeug riggen (GRW S. 395).";
      button = AppButton.secondary("Einbauen", () -> actions.addRiggerAdapter(vehicle))
          .withIcon(FontAwesomeSolid.GAMEPAD);
    }
    AppText text = AppText.small(state);
    text.setWrapText(true);
    return new VBox(8, header("Riggeradapter", button), text);
  }

  private static @NonNull Node matrix(@NonNull Vehicle vehicle, @NonNull VehicleDetails d,
      @NonNull VehicleActions actions) {
    VBox box = new VBox(8, header("Matrix", AppButton.secondary("Matrix-Upgrade",
        () -> actions.addMatrixUpgrade(vehicle)).withIcon(FontAwesomeSolid.MICROCHIP)), AppText.small(d.matrix()));
    if (!vehicle.getMatrixUpgrades().isEmpty()) {
      DataGrid<Gear> grid = new DataGrid<>(List.of(
          GridColumn.text("Upgrade", (Gear upgrade) -> upgrade.getData().name()).growing(),
          GridColumn.number("Stufe", upgrade -> GearDetails.of(upgrade).rating()),
          GridColumn.number("Preis", upgrade -> Numbers.nuyen(upgrade.getNuyenCost())),
          GridColumn.action(upgrade -> AppButton.icon(FontAwesomeSolid.TRASH, upgrade.getDisplayName() + " ausbauen",
              () -> actions.removeMatrixUpgrade(vehicle, upgrade)).compact())));
      grid.show(vehicle.getMatrixUpgrades());
      box.getChildren().add(grid);
    }
    return box;
  }

  private static @NonNull Node header(@NonNull String title, @Nullable AppButton action) {
    return action == null ? AppText.overline(title) : new SectionHeader(title, action);
  }

  private static @NonNull Node includedNoteAndSource(@NonNull VehicleDetails d) {
    AppText included = AppText.body("Mitgeliefert: " + d.included());
    included.setWrapText(true);
    VBox box = new VBox(4, AppText.overline("Hinweis und Quelle"), included);
    if (!d.note().isEmpty()) {
      AppText note = AppText.body(d.note());
      note.setWrapText(true);
      box.getChildren().add(note);
    }
    box.getChildren().add(AppText.small(d.source()));
    return box;
  }
}
