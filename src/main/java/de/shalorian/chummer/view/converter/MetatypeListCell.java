package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.metatype.MetatypeData;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import org.jspecify.annotations.Nullable;

/**
 * Listenzelle der Metatyp-Auswahl: Metavarianten stehen eingerückt unter ihrem Grundmetatyp (ADR-074). Das Anzeigefeld
 * der ausgewählten Variante bleibt ohne Einrückung, weil es den Converter direkt nutzt.
 */
public class MetatypeListCell extends ListCell<MetatypeData> {

  private static final String VARIANT_INDENT = "    ";
  private static final MetatypeStringConverter CONVERTER = new MetatypeStringConverter();

  /** Richtet Converter und eingerückte Listenzellen an einer Metatyp-Auswahl ein. */
  public static void install(ComboBox<MetatypeData> box) {
    box.setConverter(CONVERTER);
    box.setCellFactory(_ -> new MetatypeListCell());
  }

  @Override
  protected void updateItem(@Nullable MetatypeData item, boolean empty) {
    super.updateItem(item, empty);
    if (empty || item == null) {
      setText(null);
      return;
    }
    setText((item.isVariant() ? VARIANT_INDENT : "") + CONVERTER.toString(item));
  }
}
