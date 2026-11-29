package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.model.character.contact.GroupModifier;
import de.shalorian.chummer.model.character.contact.GroupModifierLevel;
import de.shalorian.chummer.model.character.contact.NetworkType;
import de.shalorian.chummer.view.converter.NetworkTypeStringConverter;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Dialog für die Modifikatoren einer Gruppen- bzw. virtuellen Connection (RK S. 132, 137): je Modifikator eine
 * Auswahl der Stufen, bei virtuellen Connections nur Mitglieder und Matrix sowie die Netzwerkart. Ob die neue Summe
 * erlaubt ist (Grenze 14, BP), prüft ein übergebener Prüfer.
 */
public class ContactModifierDialogController {

  private static final String NONE = "keine";

  @FXML
  private GridPane modifierGrid;
  @FXML
  private Label errorLabel;

  private final Map<GroupModifier, ComboBox<String>> boxes = new EnumMap<>(GroupModifier.class);
  private @Nullable ComboBox<NetworkType> networkBox;
  private @Nullable Stage stage;
  private @Nullable ContactModifierResult result;
  private @Nullable IntFunction<@Nullable String> validator;
  private int currentSum;

  public void setStage(@NonNull Stage stage) {
    this.stage = stage;
  }

  /**
   * Baut die Auswahlen für {@code contact}. {@code validator} bekommt die Änderung der Modifikatorsumme und liefert
   * einen Grund, warum sie nicht geht, oder {@code null}.
   */
  public void prefill(@NonNull Contact contact, @NonNull IntFunction<@Nullable String> validator) {
    this.validator = validator;
    int row = 0;
    for (GroupModifier modifier : GroupModifier.values()) {
      if (!modifier.isAllowedFor(contact.getKind())) {
        continue;
      }
      ComboBox<String> box = new ComboBox<>();
      box.getItems().add(NONE);
      for (GroupModifierLevel level : modifier.getLevels()) {
        box.getItems().add("%s (+%d)".formatted(level.label(), level.value()));
      }
      int value = contact.getModifier(modifier);
      int index = 0;
      for (int i = 0; i < modifier.getLevels().size(); i++) {
        if (modifier.getLevels().get(i).value() == value) {
          index = i + 1;
        }
      }
      box.getSelectionModel().select(index);
      box.valueProperty().addListener((_, _, _) -> errorLabel.setText(""));
      boxes.put(modifier, box);
      modifierGrid.add(fieldLabel(modifier.getDisplayName() + ":"), 0, row);
      modifierGrid.add(box, 1, row++);
      currentSum += value;
    }
    NetworkType network = contact.getNetworkType();
    if (contact.getKind() == ContactKind.VIRTUAL) {
      ComboBox<NetworkType> box = new ComboBox<>();
      box.getItems().addAll(NetworkType.values());
      box.setConverter(new NetworkTypeStringConverter());
      box.getSelectionModel().select(network != null ? network : NetworkType.GENERAL);
      networkBox = box;
      modifierGrid.add(fieldLabel("Netzwerkart:"), 0, row);
      modifierGrid.add(box, 1, row);
    }
  }

  private static @NonNull Label fieldLabel(@NonNull String text) {
    Label label = new Label(text);
    label.getStyleClass().add("field-label");
    return label;
  }

  @FXML
  private void onOk() {
    Map<GroupModifier, Integer> chosen = new EnumMap<>(GroupModifier.class);
    boxes.forEach((modifier, box) -> {
      int index = box.getSelectionModel().getSelectedIndex();
      if (index > 0) {
        chosen.put(modifier, modifier.getLevels().get(index - 1).value());
      }
    });
    int sum = chosen.values().stream().mapToInt(Integer::intValue).sum();
    String problem = validator == null ? null : validator.apply(sum - currentSum);
    if (problem != null) {
      errorLabel.setText(problem);
      return;
    }
    result = new ContactModifierResult(chosen, networkBox == null ? null : networkBox.getValue());
    if (stage != null) {
      stage.close();
    }
  }

  @FXML
  private void onCancel() {
    if (stage != null) {
      stage.close();
    }
  }

  public @NonNull Optional<ContactModifierResult> getResult() {
    return Optional.ofNullable(result);
  }
}
