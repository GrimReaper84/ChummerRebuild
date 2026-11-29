package de.shalorian.chummer.view.converter;

import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityData;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import org.jspecify.annotations.Nullable;

/** Listenzelle der Lebensstilgaben: Name mit LP, Tooltip mit Seite und Kurzwirkung. */
public class LifestyleQualityListCell extends ListCell<LifestyleQualityData> {

  @Override
  protected void updateItem(@Nullable LifestyleQualityData item, boolean empty) {
    super.updateItem(item, empty);
    if (empty || item == null) {
      setText(null);
      setTooltip(null);
      return;
    }
    setText(LifestyleQualityStringConverter.text(item));
    setTooltip(new Tooltip("RK S. %d: %s".formatted(item.page(), item.note())));
  }
}
