package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.MatrixAccess;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.Tone;
import java.util.List;
import javafx.scene.control.ComboBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Karte „Initiative“ des Status-Panels (ADR-101): je Art eine knappe Zeile „Init / DG“, Zusammensetzung und Höchstwert
 * im Tooltip. Die Matrixzeile nennt den Zugang (GRW S. 265, 276, 279), die astrale erscheint nur mit Astralzugang
 * (ADR-045). Mehr als ein Durchgang steht in der Akzentfarbe. Bei mehreren Kommlinks folgt die Wahl des aktiven.
 */
final class StatusInitiativeCard {

  private StatusInitiativeCard() {
  }

  static @NonNull Card of(@NonNull Character c, @NonNull Runnable onChanged) {
    int wound = c.getWoundModifier();
    String woundPart = wound == 0 ? "" : " − " + Numbers.integer(-wound) + " Verletzung";
    Card card = Card.flat("Initiative").withTrailing(AppText.small("Init / DG"));
    card.getContent().add(StatusRows.row("Körperlich", ratio(c.getInitiative(), c.getInitiativePasses()),
        passesTone(c.getInitiativePasses()),
        "REA " + Numbers.integer(c.getAugmentedAttributeValue(AttributeType.REA)) + " + INT "
            + Numbers.integer(c.getAugmentedAttributeValue(AttributeType.INT)) + woundPart + " · Höchstwert "
            + Numbers.integer(c.getInitiativeMaximum()) + " (GRW S. 172)"));
    MatrixAccess access = c.getMatrixAccess();
    boolean online = access != MatrixAccess.NONE;
    String matrixDetail = access == MatrixAccess.AR ? "In AR gilt die körperliche Initiative (GRW S. 265)"
        : online ? "Matrixinitiative " + access.getDisplayName() + " (GRW S. 276/279)" : null;
    card.getContent().add(StatusRows.row(online ? "Matrix (" + access.getDisplayName() + ")" : "Matrix",
        online ? ratio(c.getMatrixInitiative(), c.getMatrixInitiativePasses()) : "–",
        online ? passesTone(c.getMatrixInitiativePasses()) : null, matrixDetail));
    String note = online ? c.getMatrixAccessHint() : joined(access.getDisplayName(), c.getMatrixAccessHint());
    if (note != null) {
      card.getContent().add(StatusRows.note(note));
    }
    if (c.hasAstralAccess()) {
      card.getContent().add(StatusRows.row("Astral",
          ratio(c.getAstralInitiative(), Character.ASTRAL_INITIATIVE_PASSES),
          passesTone(Character.ASTRAL_INITIATIVE_PASSES),
          "INT " + Numbers.integer(c.getAugmentedAttributeValue(AttributeType.INT)) + " × 2" + woundPart));
    }
    List<Gear> commlinks = c.getEquipment().getCommlinks();
    if (commlinks.size() > 1) {
      card.getContent().add(commlinkChooser(c, commlinks, onChanged));
    }
    return card;
  }

  /** „Initiative / Durchgänge“, z.B. „10 / 3“. */
  private static @NonNull String ratio(int initiative, int passes) {
    return StatusMonitorCard.ratio(initiative, passes);
  }

  private static @NonNull String joined(@NonNull String first, @Nullable String second) {
    return second == null ? first : first + " · " + second;
  }

  private static @Nullable Tone passesTone(int passes) {
    return passes > 1 ? Tone.ACCENT : null;
  }

  /**
   * Auswahl des aktiven Kommlinks bei mehreren (Ausrüstung und Kommlink-Headware); ohne Wahl gilt keins, und die
   * Matrixzeile nennt das. Das Panel wird nach jeder Änderung neu gebaut, die Auswahl veraltet also nicht.
   */
  private static @NonNull FormField commlinkChooser(@NonNull Character c, @NonNull List<Gear> commlinks,
      @NonNull Runnable onChanged) {
    List<Gear> carried = c.getEquipment().getGear();
    ComboBox<String> box = new ComboBox<>();
    box.setPromptText("Aktives Kommlink wählen");
    box.getItems().setAll(commlinks.stream()
        .map(g -> g.getDisplayName() + (carried.contains(g) ? "" : " (implantiert)")).toList());
    Gear active = c.getEquipment().getActiveCommlink();
    if (active != null) {
      box.getSelectionModel().select(commlinks.indexOf(active));
    }
    box.getSelectionModel().selectedIndexProperty().addListener((_, _, index) -> {
      if (index.intValue() >= 0) {
        c.getEquipment().setActiveCommlink(commlinks.get(index.intValue()));
        onChanged.run();
      }
    });
    box.setMaxWidth(Double.MAX_VALUE);
    return new FormField("Aktives Kommlink", box);
  }
}
