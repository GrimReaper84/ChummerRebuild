package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.SkillsoftStatus;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Übersicht der Talentsofts (GRW S. 377, 389): je Soft Fertigkeit, Stufe, Wirkung bzw. Grund und Pool, dazu die
 * Auslastung der Talentleitungen. Der Inhalt wird in jedem Refresh neu gefüllt, weil Kauf und Laden von Softs im Bereich
 * Ausrüstung passieren; ohne Softs bleibt die Karte unsichtbar.
 */
final class SkillsoftCard extends Card {

  private final @NonNull Character character;
  private final @NonNull AppText wires = AppText.small("");
  private final @NonNull DataGrid<Gear> grid;

  SkillsoftCard(@NonNull Character character) {
    this.character = character;
    setKind(CardKind.SECTION);
    setTitle("Talentsofts");
    grid = new DataGrid<>(List.of(
        GridColumn.node("Talentsoft",
            soft -> new VBox(AppText.body(soft.getName()), AppText.small(soft.getExtra()))),
        GridColumn.number("Stufe", soft -> Numbers.integer(soft.getRating())),
        GridColumn.<Gear>node("Wirkung", this::effect).growing(),
        GridColumn.node("Pool", this::pool)));
    getContent().addAll(wires, grid);
    refresh();
  }

  void refresh() {
    List<Gear> softs = character.getSkillsofts();
    setVisible(!softs.isEmpty());
    setManaged(!softs.isEmpty());
    wires.setText(character.getSkillwireRating() == 0
        ? "Keine Talentleitungen: Aktionssofts wirken nicht (GRW S. 389)."
        : "Talentleitungen Stufe %d, Aktionssofts geladen %d von %d Stufen (GRW S. 389). Laden im Bereich Ausrüstung."
            .formatted(character.getSkillwireRating(), character.getLoadedActivesoftRating(),
                character.getActivesoftCapacity()));
    grid.show(softs);
  }

  private @NonNull Node effect(@NonNull Gear soft) {
    String problem = character.getSkillsoftStatus(soft).problem();
    return AppText.small(problem != null ? problem : "wirkt");
  }

  private @NonNull Node pool(@NonNull Gear soft) {
    SkillsoftStatus status = character.getSkillsoftStatus(soft);
    Label pool = DicePoolLabel.create();
    DicePoolLabel.show(pool, character.getSkillsoftPool(soft), status.rating(), null);
    return pool;
  }
}
