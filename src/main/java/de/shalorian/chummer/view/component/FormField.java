package de.shalorian.chummer.view.component;

import javafx.beans.DefaultProperty;
import javafx.css.PseudoClass;
import javafx.scene.control.Control;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Eingabefeld mit Beschriftung darüber und Hinweis oder Fehler darunter. Passt um jedes Eingabe-Control,
 * auch um {@link Stepper} und {@link SegmentedControl}:
 *
 * <pre>{@code
 * FormField name = new FormField("Name", nameField);
 * name.setError("Der Name fehlt.");
 * }</pre>
 *
 * <p>In FXML: {@code <FormField label="Name"><TextField fx:id="nameField"/></FormField>}.
 */
@DefaultProperty("control")
public class FormField extends VBox {

  private static final @NonNull PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

  private final @NonNull AppText title = AppText.overline("");
  private final @NonNull AppText message = AppText.small("");
  private @NonNull String label = "";
  private @NonNull String hint = "";
  private @Nullable String error;
  private @Nullable Region control;

  public FormField() {
    getStyleClass().add("app-form-field");
    for (AppText text : new AppText[] {title, message}) {
      text.managedProperty().bind(text.visibleProperty());
      text.visibleProperty().bind(text.textProperty().isNotEmpty());
    }
    getChildren().addAll(title, message);
  }

  public FormField(@NonNull String label, @NonNull Region control) {
    this();
    setLabel(label);
    setControl(control);
  }

  public @NonNull String getLabel() {
    return label;
  }

  public final void setLabel(@NonNull String label) {
    this.label = label;
    title.setText(label);
  }

  public @Nullable Region getControl() {
    return control;
  }

  /** Das Eingabefeld; Standard-Controls füllen die Breite, {@link Stepper} und Umschalter behalten ihre. */
  public final void setControl(@NonNull Region newControl) {
    control = newControl;
    if (newControl instanceof Control standard) {
      standard.setMaxWidth(Double.MAX_VALUE);
    }
    title.setLabelFor(newControl);
    getChildren().setAll(title, newControl, message);
  }

  public @NonNull String getHint() {
    return hint;
  }

  /** Erklärung unter dem Feld; ein Fehler ersetzt sie, solange er besteht. */
  public void setHint(@NonNull String hint) {
    this.hint = hint;
    updateMessage();
  }

  /** Markiert das Feld als fehlerhaft und nennt den Grund als Satz; {@code null} hebt das auf. */
  public void setError(@Nullable String error) {
    this.error = error;
    updateMessage();
  }

  private void updateMessage() {
    message.setText(error == null ? hint : error);
    message.getStyleClass().remove("app-form-field-error");
    if (error != null) {
      message.getStyleClass().add("app-form-field-error");
    }
    pseudoClassStateChanged(INVALID, error != null);
  }
}
