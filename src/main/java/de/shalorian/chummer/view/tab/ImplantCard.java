package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.Tone;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Karte „Cyberware“, „Bioware“ bzw. „Cybergliedmaßen“ der Seite Cyber- &amp; Bioware nach der Vorlage (ADR-095): Titel
 * mit Zahl der Einträge, rechts „… hinzufügen“, darunter die Tabelle Implantat / Stufe / Essenz / Preis mit den
 * Knöpfen der Zeile. Unter dem Namen stehen Kategorie und Grad sowie die Wirkung; anders als in der Vorlage hat die
 * Wirkung keine eigene Spalte, weil die Namen bei 580 px sonst mitten im Wort umbrechen. Zubehör, Kommlink und dessen
 * Einbauten stehen eingerückt unter ihrem Implantat. Ohne Einträge zeigt sie einen leeren Zustand mit
 * Hinzufügen-Knopf.
 */
final class ImplantCard extends Card {

  /** Einzug je Ebene unter dem Implantat. */
  private static final double INDENT = 16;
  private static final double MUTED_OPACITY = 0.6;

  private final boolean noLines;

  /**
   * @param title      Titel der Karte
   * @param count      Zahl der Einträge im Untertitel, z.B. „4 Implantate“; leer ohne Einträge
   * @param addLabel   Text der Hinzufügen-Knöpfe, z.B. „Cyberware hinzufügen“
   * @param add        Kauf über den Auswahldialog
   * @param emptyTitle Titel des leeren Zustands
   * @param emptyText  Text des leeren Zustands
   * @param above      Text über der Tabelle (Durchschnitt der Glieder), oder {@code null}
   * @param lines      Zeilen aus {@link ImplantLines}
   */
  ImplantCard(@NonNull String title, @NonNull String count, @NonNull String addLabel, @NonNull Runnable add,
      @NonNull String emptyTitle, @NonNull String emptyText, @Nullable Node above, @NonNull List<ImplantLine> lines) {
    noLines = lines.isEmpty();
    setKind(CardKind.SECTION);
    setTitle(title);
    setSubtitle(count);
    setTrailing(AppButton.add(addLabel, add));
    DataGrid<ImplantLine> grid = new DataGrid<>(List.of(
        GridColumn.node("Implantat", ImplantCard::name).growing(),
        GridColumn.number("Stufe", ImplantLine::rating),
        // „Kap. n“ der Zubehörzeilen erklärt sich selbst; der kurze Kopf lässt dem Namen Platz
        GridColumn.number("Essenz", ImplantLine::essence),
        GridColumn.number("Preis", ImplantLine::price),
        GridColumn.node("", ImplantCard::actions)))
        .withEmptyState(new EmptyState(emptyTitle, emptyText, AppButton.add(addLabel, add)));
    grid.show(lines);
    if (above != null && !noLines) {
      getContent().add(above);
    }
    getContent().add(grid);
  }

  /** Ob die Karte keine Einträge hat; leere Karten stehen nebeneinander. */
  boolean isEmpty() {
    return noLines;
  }

  /** Name, darunter Kategorie und Grad sowie die Wirkung; Kinder eingerückt mit „↳“, abgenommene Glieder gedimmt. */
  private static @NonNull Node name(@NonNull ImplantLine line) {
    AppText name = AppText.body(line.depth() == 0 ? line.name() : "↳\u00A0" + line.name());
    name.setWrapText(true);
    if (!line.tooltip().isEmpty()) {
      name.setTooltip(new Tooltip(line.tooltip()));
    }
    VBox cell = new VBox(name);
    if (!line.detail().isEmpty()) {
      AppText detail = AppText.small(line.detail());
      detail.setWrapText(true);
      cell.getChildren().add(detail);
    }
    if (!line.effect().isEmpty()) {
      cell.getChildren().add(effect(line));
    }
    cell.setPadding(new Insets(0, 0, 0, line.depth() * INDENT));
    if (line.muted()) {
      cell.setOpacity(MUTED_OPACITY);
    }
    return cell;
  }

  private static @NonNull Node effect(@NonNull ImplantLine line) {
    AppText effect = AppText.small(line.effect()).withTone(Tone.ACCENT);
    effect.setWrapText(true);
    if (!line.effectTooltip().isEmpty()) {
      effect.setTooltip(new Tooltip(line.effectTooltip()));
    }
    return effect;
  }

  private static @NonNull Node actions(@NonNull ImplantLine line) {
    HBox actions = new HBox(4);
    actions.setAlignment(Pos.CENTER_RIGHT);
    actions.getChildren().setAll(line.actions());
    actions.setMinWidth(Region.USE_PREF_SIZE);
    return actions;
  }
}
