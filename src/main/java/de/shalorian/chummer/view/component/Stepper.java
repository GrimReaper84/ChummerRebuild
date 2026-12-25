package de.shalorian.chummer.view.component;

import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.grid.RowControls;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * „−“, Wert und „+“ für Stufen. Bewusst ohne Tippfeld, weil jeder Schritt einzeln kosten und bestätigt werden kann.
 *
 * <p>Für sich allein zeigt er einen {@link StepperState} und meldet die Klicks:
 *
 * <pre>{@code
 * stepper.setOnIncrease(() -> changeBy(1));
 * stepper.setOnDecrease(() -> changeBy(-1));
 * stepper.show(StepperState.of(rating, 1, 6));
 * }</pre>
 *
 * <p>In Zeilen mit BP- oder Karmakosten übernimmt {@code IncrementWiring} Anzeige, Sperre und Klicks; dafür gibt
 * {@link #controls} die Knoten heraus. Beides zugleich geht nicht.
 */
public class Stepper extends HBox {

  private static final @NonNull PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");
  private static final @NonNull PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

  private final @NonNull AppButton minus = stepButton(FontAwesomeSolid.MINUS, "Senken");
  private final @NonNull AppButton plus = stepButton(FontAwesomeSolid.PLUS, "Steigern");
  private final @NonNull AppText value = AppText.number("");
  private final @NonNull AppText error = AppText.small("").withTone(Tone.ERROR);

  public Stepper() {
    getStyleClass().add("app-stepper");
    setAlignment(Pos.CENTER_LEFT);
    // sonst zieht eine hohe Tabellenzeile den Rahmen in die Länge
    setFillHeight(false);
    setMaxWidth(Region.USE_PREF_SIZE);
    value.getStyleClass().add("app-stepper-value");
    error.setWrapText(false);
    HBox box = new HBox(minus, value, plus);
    box.getStyleClass().add("app-stepper-box");
    box.setAlignment(Pos.CENTER);
    // Im Karrieremodus blendet IncrementWiring „−“ aus; dann soll auch sein Platz entfallen.
    minus.managedProperty().bind(minus.visibleProperty());
    error.managedProperty().bind(error.visibleProperty());
    error.setVisible(false);
    getChildren().addAll(box, error);
  }

  private static @NonNull AppButton stepButton(@NonNull FontAwesomeSolid icon, @NonNull String name) {
    AppButton button = new AppButton();
    button.setKind(ButtonKind.ICON);
    button.withIcon(icon).setAccessibleText(name);
    return button;
  }

  public void setOnIncrease(@NonNull Runnable action) {
    plus.setOnAction(_ -> action.run());
  }

  public void setOnDecrease(@NonNull Runnable action) {
    minus.setOnAction(_ -> action.run());
  }

  /** Zeigt {@code state}: Wert, Sperre von „−“ und „+“ mit Grund (ADR-069) und bei ungültigem Wert den Fehler. */
  public void show(@NonNull StepperState state) {
    value.setText(Numbers.integer(state.value()));
    showBlock(minus, state.decreaseProblem());
    showBlock(plus, state.increaseProblem());
    String message = state.error();
    error.setText(message == null ? "" : message);
    error.setVisible(message != null);
    pseudoClassStateChanged(INVALID, state.isInvalid());
    setActive(state.isActive());
  }

  private static void showBlock(@NonNull AppButton button, @Nullable String problem) {
    if (problem == null) {
      button.unblock();
    } else {
      button.block(problem);
    }
  }

  /** Hebt einen gesteigerten Wert hervor; {@link #show} setzt das selbst. */
  public void setActive(boolean active) {
    pseudoClassStateChanged(ACTIVE, active);
  }

  /**
   * Knoten für {@code IncrementWiring}.
   *
   * @param cost Anzeige der Kosten; sie steht in einer eigenen Spalte, deshalb gehört sie dem Aufrufer
   */
  public @NonNull RowControls controls(@NonNull Label cost) {
    return new RowControls(value, cost, minus, plus);
  }
}
