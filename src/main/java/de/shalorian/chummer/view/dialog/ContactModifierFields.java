package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.model.character.contact.GroupModifier;
import de.shalorian.chummer.model.character.contact.GroupModifierLevel;
import de.shalorian.chummer.model.character.contact.NetworkType;
import de.shalorian.chummer.view.converter.NetworkTypeStringConverter;
import java.util.EnumMap;
import java.util.Map;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Auswahlen der Modifikatoren einer Gruppen- bzw. virtuellen Connection (RK S. 132, 137) in einem {@link GridPane}: je
 * Modifikator die Stufen, bei virtuellen Connections nur Mitglieder und Matrix sowie die Netzwerkart. {@link #show} baut
 * für eine Art neu auf, z.B. wenn der Nutzer die Art wechselt.
 */
final class ContactModifierFields {

  private static final String NONE = "keine";

  private final @NonNull GridPane grid;
  private final @NonNull Runnable onChange;
  private final @NonNull Map<GroupModifier, ComboBox<String>> boxes = new EnumMap<>(GroupModifier.class);
  private @Nullable ComboBox<NetworkType> networkBox;

  ContactModifierFields(@NonNull GridPane grid, @NonNull Runnable onChange) {
    this.grid = grid;
    this.onChange = onChange;
  }

  /**
   * Zeigt die Modifikatoren, die {@code kind} kennt, mit den Werten aus {@code values}; andere entfallen.
   *
   * @param network Netzwerkart, vorgewählt bei virtuellen Connections; ohne Angabe „allgemein“
   */
  void show(@NonNull ContactKind kind, @NonNull Map<GroupModifier, Integer> values, @Nullable NetworkType network) {
    grid.getChildren().clear();
    boxes.clear();
    networkBox = null;
    int row = 0;
    for (GroupModifier modifier : GroupModifier.values()) {
      if (!modifier.isAllowedFor(kind)) {
        continue;
      }
      ComboBox<String> box = new ComboBox<>();
      box.getItems().add(NONE);
      int value = values.getOrDefault(modifier, 0);
      int index = 0;
      for (int i = 0; i < modifier.getLevels().size(); i++) {
        GroupModifierLevel level = modifier.getLevels().get(i);
        box.getItems().add("%s (+%d)".formatted(level.label(), level.value()));
        if (level.value() == value) {
          index = i + 1;
        }
      }
      box.getSelectionModel().select(index);
      box.valueProperty().addListener((_, _, _) -> onChange.run());
      boxes.put(modifier, box);
      grid.add(fieldLabel(modifier.getDisplayName() + ":"), 0, row);
      box.setMaxWidth(Double.MAX_VALUE);
      grid.add(box, 1, row++);
    }
    if (kind == ContactKind.VIRTUAL) {
      ComboBox<NetworkType> box = new ComboBox<>();
      box.getItems().addAll(NetworkType.values());
      box.setConverter(new NetworkTypeStringConverter());
      box.getSelectionModel().select(network != null ? network : NetworkType.GENERAL);
      networkBox = box;
      grid.add(fieldLabel("Netzwerkart:"), 0, row);
      box.setMaxWidth(Double.MAX_VALUE);
      grid.add(box, 1, row);
    }
  }

  /** Gewählte Zuschläge (nur die gesetzten) und die Netzwerkart, wenn die Art eine hat. */
  @NonNull ContactModifierResult read() {
    Map<GroupModifier, Integer> chosen = new EnumMap<>(GroupModifier.class);
    boxes.forEach((modifier, box) -> {
      int index = box.getSelectionModel().getSelectedIndex();
      if (index > 0) {
        chosen.put(modifier, modifier.getLevels().get(index - 1).value());
      }
    });
    return new ContactModifierResult(chosen, networkBox == null ? null : networkBox.getValue());
  }

  private static @NonNull Label fieldLabel(@NonNull String text) {
    Label label = new Label(text);
    label.getStyleClass().add("field-label");
    return label;
  }
}
