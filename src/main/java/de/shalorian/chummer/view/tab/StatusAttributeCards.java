package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.armor.SpecialProtection;
import de.shalorian.chummer.model.character.attribute.SpecialAttribute;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.converter.EssenceStringConverter;
import java.util.List;
import java.util.function.BooleanSupplier;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Panzerung, Essenz und Sonderattribute im Status-Panel (ADR-101). Edge mit Edgepunkten im Spiel (GRW S. 98/99):
 * ausgeben, zurückgewinnen, auffrischen und verheizen mit Rückfrage; die Knöpfe sind gesperrt mit Grund statt
 * deaktiviert, bei der Erschaffung immer.
 */
final class StatusAttributeCards {

  private static final EssenceStringConverter ESSENCE_FORMAT = new EssenceStringConverter();
  private static final String EDGE_CREATION_HINT = "Edgepunkte erst im Karrieremodus nutzbar";
  private static final String EDGE_FULL = "Edgepunkte sind voll";

  private StatusAttributeCards() {
  }

  /**
   * Panzerung und Essenz als Kacheln nebeneinander, darunter Sonderschutz der angelegten Rüstung (GRW S. 372) und der
   * Schild-Malus.
   */
  static @NonNull Node protectionAndEssence(@NonNull Character c) {
    int penalty = c.getEquipment().getArmorEncumbrancePenalty();
    AppText armorCaption = StatusRows.note("Ballistik / Stoß"
        + (penalty == 0 ? "" : " · Behinderung " + Numbers.integer(penalty)));
    Card armor = Card.flat("Panzerung", AppText.number(StatusMonitorCard.ratio(c.getArmorBallistic(),
        c.getArmorImpact())), armorCaption);
    Tooltip.install(armor, new Tooltip(penalty == 0 ? "Keine Behinderung durch Rüstung"
        : "Behinderung " + Numbers.integer(penalty) + " auf GES und REA (GRW S. 190)"));
    Card essence = Card.flat("Essenz", AppText.number(ESSENCE_FORMAT.toString(c.getEssence())).withTone(Tone.ACCENT),
        StatusRows.note("Cyber %s · Bio %s".formatted(ESSENCE_FORMAT.toString(c.getCyberwareEssenceLoss()),
            ESSENCE_FORMAT.toString(c.getBiowareEssenceLoss()))));
    GridPane tiles = new GridPane();
    tiles.setHgap(12);
    for (int i = 0; i < 2; i++) {
      ColumnConstraints half = new ColumnConstraints();
      half.setPercentWidth(50);
      tiles.getColumnConstraints().add(half);
    }
    tiles.add(armor, 0, 0);
    tiles.add(essence, 1, 0);
    for (Card tile : List.of(armor, essence)) {
      tile.setMinWidth(0);
      GridPane.setFillHeight(tile, true);
    }
    VBox box = new VBox(6, tiles);
    for (SpecialProtection protection : c.getEquipment().getSpecialProtections()) {
      box.getChildren().add(StatusRows.note(protection.toString()));
    }
    if (c.getEquipment().hasShieldEquipped()) {
      AppText shield = StatusRows.note("Schild: −1 auf körperliche Proben");
      shield.setTone(Tone.WARNING);
      box.getChildren().add(shield);
    }
    return box;
  }

  /** Edge mit Knöpfen links, Magie bzw. Resonanz rechts, darunter der Durchschnitt angeschlossener Cybergliedmaßen. */
  static @NonNull Card specialAttributes(@NonNull Character c, @NonNull TabServices services,
      @NonNull Runnable onChanged) {
    GridPane grid = new GridPane();
    grid.setHgap(16);
    VBox edge = new VBox(4, AppText.small("Edge"),
        AppText.number(StatusMonitorCard.ratio(c.getEdgePoints(), c.getEdge().getValue())),
        edgeButtons(c, services, onChanged));
    SpecialAttribute magicOrResonance = c.getMagicOrResonance();
    VBox magic = magicOrResonance == null
        ? new VBox(4, AppText.small("Magie / Resonanz"), AppText.number("–"))
        : new VBox(4, AppText.small(magicOrResonance.getType().getDisplayName()),
            AppText.number(Numbers.integer(c.getEffectiveMagicOrResonanceValue())));
    grid.add(edge, 0, 0);
    grid.add(magic, 1, 0);
    GridPane.setValignment(magic, VPos.TOP);
    Card card = Card.flat("Sonderattribute", grid);
    if (!c.getImplants().getAttachedLimbs().isEmpty()) {
      card.getContent().add(StatusRows.note("Cybergliedmaßen, Durchschnitt: "
          + CyberwareTabBuilder.limbValuesText(c.getImplants().getLimbAverages())));
    }
    return card;
  }

  private static @NonNull HBox edgeButtons(@NonNull Character c, @NonNull TabServices services,
      @NonNull Runnable onChanged) {
    boolean career = c.isCreated();
    int points = c.getEdgePoints();
    int edge = c.getEdge().getValue();
    AppButton spend = edgeButton(FontAwesomeSolid.MINUS, "Edgepunkt ausgeben",
        !career ? EDGE_CREATION_HINT : points == 0 ? "Kein Edgepunkt übrig" : null, () -> {
          c.spendEdge();
          return true;
        }, onChanged);
    String fullReason = !career ? EDGE_CREATION_HINT : points == edge ? EDGE_FULL : null;
    AppButton regain = edgeButton(FontAwesomeSolid.PLUS, "Edgepunkt zurückgewinnen", fullReason, () -> {
      c.regainEdge();
      return true;
    }, onChanged);
    AppButton refresh = edgeButton(FontAwesomeSolid.UNDO, "Edge auffrischen (auf vollen Wert)", fullReason, () -> {
      c.refreshEdge();
      return true;
    }, onChanged);
    AppButton burn = edgeButton(FontAwesomeSolid.FIRE, "Edge verheizen (GRW S. 99): Edge dauerhaft −1",
        !career ? EDGE_CREATION_HINT : edge == 0 ? "Edge ist 0" : null, () -> {
          if (!services.confirmYesNo("Edge verheizen", "Edge dauerhaft um 1 senken?",
              "Das Edgeattribut sinkt von " + Numbers.integer(edge) + " auf " + Numbers.integer(edge - 1)
                  + " (GRW S. 99).")) {
            return false;
          }
          c.burnEdge();
          return true;
        }, onChanged);
    HBox buttons = new HBox(4, spend, regain, refresh, burn);
    buttons.setAlignment(Pos.CENTER_LEFT);
    return buttons;
  }

  /**
   * @param blocked Sperrgrund oder {@code null}
   * @param action  führt aus; {@code false}, wenn abgebrochen
   */
  private static @NonNull AppButton edgeButton(@NonNull FontAwesomeSolid icon, @NonNull String hint,
      @Nullable String blocked, @NonNull BooleanSupplier action, @NonNull Runnable onChanged) {
    AppButton button = AppButton.icon(icon, hint, () -> {
      if (action.getAsBoolean()) {
        onChanged.run();
      }
    }).compact();
    if (blocked != null) {
      button.block(blocked);
    }
    return button;
  }
}
