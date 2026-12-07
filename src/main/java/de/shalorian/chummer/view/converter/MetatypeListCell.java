package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.metatype.MetatypeData;
import java.util.function.Supplier;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Listenzelle der Metatyp-Auswahl: Metavarianten stehen eingerückt unter ihrem Grundmetatyp (ADR-074). Das Anzeigefeld
 * der ausgewählten Variante bleibt ohne Einrückung, weil es den Converter direkt nutzt.
 */
public class MetatypeListCell extends ListCell<MetatypeData> {

  private static final String VARIANT_INDENT = "    ";

  private final @NonNull MetatypeStringConverter converter;

  private MetatypeListCell(@NonNull MetatypeStringConverter converter) {
    this.converter = converter;
  }

  /** Richtet Converter und eingerückte Listenzellen an einer Metatyp-Auswahl ein, Kosten in BP. */
  public static void install(ComboBox<MetatypeData> box) {
    install(box, () -> "BP");
  }

  /**
   * Wie {@link #install(ComboBox)} mit der Einheit der Erschaffungsart (ADR-079); ein erneuter Aufruf frischt die Anzeige
   * auf, z.B. nach einem Wechsel der Erschaffungsart.
   */
  public static void install(ComboBox<MetatypeData> box, @NonNull Supplier<@NonNull String> unit) {
    MetatypeStringConverter converter = new MetatypeStringConverter(unit);
    box.setConverter(converter);
    box.setCellFactory(_ -> new MetatypeListCell(converter));
  }

  @Override
  protected void updateItem(@Nullable MetatypeData item, boolean empty) {
    super.updateItem(item, empty);
    if (empty || item == null) {
      setText(null);
      return;
    }
    setText((item.isVariant() ? VARIANT_INDENT : "") + converter.toString(item));
  }
}
