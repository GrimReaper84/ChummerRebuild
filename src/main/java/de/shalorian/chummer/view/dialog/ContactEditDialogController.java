package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.view.converter.ContactKindStringConverter;
import java.util.Optional;
import java.util.function.IntFunction;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Controller für den Dialog, der sowohl zum Anlegen als auch — vorbefüllt über {@link #prefill(Contact)} — zum
 * Bearbeiten von Name und Kurzbeschreibung eines {@link Contact} verwendet wird. Connection und Loyalität werden hier
 * nicht abgefragt: Neue Kontakte starten bei 1 und werden in der Tabelle über +/− angepasst. Mit dem Runner-Kompendium
 * zeigt {@link #prefillWithKind} zusätzlich Art und Modifikatoren (RK S. 132, 137).
 */
public class ContactEditDialogController {

  @FXML
  private TextField nameField;
  @FXML
  private TextArea descriptionArea;
  @FXML
  private Label errorLabel;
  @FXML
  private VBox kindSection;
  @FXML
  private ComboBox<ContactKind> kindBox;
  @FXML
  private GridPane modifierGrid;
  @FXML
  private Label lockLabel;
  @FXML
  private Label modifierHint;

  private @Nullable Stage stage;
  private @Nullable ContactEditResult result;
  private @Nullable ContactModifierFields modifierFields;
  private @Nullable IntFunction<@Nullable String> validator;
  private int savedModifierSum;

  @FXML
  public void initialize() {
    nameField.textProperty().addListener((_, _, _) -> clearError());
    kindSection.managedProperty().bind(kindSection.visibleProperty());
    kindSection.setVisible(false);
    lockLabel.managedProperty().bind(lockLabel.visibleProperty());
    modifierHint.managedProperty().bind(modifierHint.visibleProperty());
    lockLabel.setVisible(false);
    // Ein Fehlertext kann eine Zeile mehr brauchen; das Fenster wächst mit, damit die Knöpfe sichtbar bleiben.
    errorLabel.textProperty().addListener((_, _, _) -> fitToContent());
  }

  /**
   * Passt das (nicht größenveränderliche) Fenster an den Inhalt an. Ohne das bliebe es so groß wie beim Öffnen: Wer
   * von „Person“ auf „Gruppe“ wechselt, schöbe die Knöpfe aus dem Fenster.
   */
  private void fitToContent() {
    if (stage != null) {
      stage.sizeToScene();
    }
  }

  public void setStage(@NonNull Stage stage) {
    this.stage = stage;
  }

  /**
   * Befüllt die Felder mit den aktuellen Werten des übergebenen Kontakts, für den Bearbeiten-Fall.
   */
  public void prefill(@NonNull Contact contact) {
    nameField.setText(contact.getName());
    descriptionArea.setText(contact.getDescription());
  }

  /**
   * Wie {@link #prefill(Contact)}, dazu Art und Modifikatoren. Ein Wechsel der Art baut die Modifikatoren neu auf;
   * gewählte, die die neue Art auch kennt, bleiben.
   *
   * @param lock      warum Art und Modifikatoren fest sind, z.B. bei einem Kontakt aus einer Gabe; {@code null} wenn
   *                  änderbar. Name und Beschreibung bleiben in jedem Fall änderbar.
   * @param validator bekommt die Änderung der Modifikatorsumme und nennt einen Grund, warum sie nicht geht, oder
   *                  {@code null} (Grenze 14, BP)
   */
  public void prefillWithKind(@NonNull Contact contact, @Nullable String lock,
      @NonNull IntFunction<@Nullable String> validator) {
    prefill(contact);
    kindSection.setVisible(true);
    kindBox.getItems().setAll(ContactKind.values());
    kindBox.setConverter(new ContactKindStringConverter());
    kindBox.setValue(contact.getKind());
    ContactModifierFields fields = new ContactModifierFields(modifierGrid, this::clearError);
    fields.show(contact.getKind(), contact.getModifiers(), contact.getNetworkType());
    modifierHint.setVisible(contact.getKind() != ContactKind.PERSON);
    savedModifierSum = contact.getModifiers().values().stream().mapToInt(Integer::intValue).sum();
    if (lock != null) {
      // Deaktivierte Felder zeigen keinen Tooltip; der Grund steht deshalb als Text darunter.
      kindBox.setDisable(true);
      modifierGrid.setDisable(true);
      lockLabel.setText(lock + ".");
      lockLabel.setVisible(true);
      return;
    }
    kindBox.valueProperty().addListener((_, _, kind) -> {
      if (kind != null) {
        ContactModifierResult current = fields.read();
        fields.show(kind, current.modifiers(), current.networkType());
        modifierHint.setVisible(kind != ContactKind.PERSON);
        clearError();
        fitToContent();
      }
    });
    this.modifierFields = fields;
    this.validator = validator;
  }

  private void clearError() {
    errorLabel.setText("");
  }

  @FXML
  private void onOk() {
    String name = nameField.getText() == null ? "" : nameField.getText().trim();
    if (name.isEmpty()) {
      errorLabel.setText("Der Name darf nicht leer sein.");
      return;
    }
    String description = descriptionArea.getText();
    ContactKind kind = null;
    ContactModifierResult modifiers = null;
    if (modifierFields != null && validator != null) {
      modifiers = modifierFields.read();
      int sum = modifiers.modifiers().values().stream().mapToInt(Integer::intValue).sum();
      String problem = validator.apply(sum - savedModifierSum);
      if (problem != null) {
        errorLabel.setText(problem);
        return;
      }
      kind = kindBox.getValue();
    }
    result = new ContactEditResult(name, description, kind, modifiers);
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

  public @NonNull Optional<ContactEditResult> getResult() {
    return Optional.ofNullable(result);
  }
}
