package de.shalorian.chummer.view.component;

import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import org.jspecify.annotations.NonNull;

/** Ein Feld des {@link SegmentedControl}: Ein Klick auf das gewählte Feld wählt es nicht ab, wie bei Radioknöpfen. */
final class SegmentButton extends ToggleButton {

  SegmentButton(@NonNull String text, @NonNull ToggleGroup group) {
    super(text);
    setToggleGroup(group);
    // eigene Regeln statt der allgemeinen für ToggleButton
    getStyleClass().setAll("app-segment");
    // Tab springt nur auf das gewählte Feld, die Pfeiltasten wechseln darin
    focusTraversableProperty().bind(selectedProperty());
  }

  @Override
  public void fire() {
    if (!isSelected()) {
      super.fire();
    }
  }
}
