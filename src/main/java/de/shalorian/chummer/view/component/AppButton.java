package de.shalorian.chummer.view.component;

import javafx.css.PseudoClass;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Knopf des Designsystems. Der Aufrufer wählt nur die Bedeutung ({@link ButtonKind}), nie Farben oder Stilklassen:
 *
 * <pre>{@code
 * AppButton.primary("Speichern", this::save);
 * AppButton.icon(FontAwesomeSolid.TRASH, "Waffe entfernen", this::remove);
 * }</pre>
 *
 * <p>In FXML: {@code <AppButton kind="PRIMARY" iconLiteral="fas-save" text="Speichern" onAction="#onSave"/>}.
 *
 * <p>Nicht nutzbare Knöpfe werden mit {@link #block} gesperrt statt mit {@code setDisable}, damit der Grund sichtbar
 * bleibt (ADR-069).
 */
public class AppButton extends Button {

  private static final @NonNull PseudoClass BLOCKED = PseudoClass.getPseudoClass("blocked");
  private static final @NonNull String STYLE = "app-button";
  private static final @NonNull String STYLE_COMPACT = "app-button-compact";

  private @NonNull ButtonKind kind = ButtonKind.SECONDARY;
  private @Nullable String hint;
  private @Nullable String blockedReason;

  /** Für FXML; ohne weitere Angaben ein normaler Knopf ({@link ButtonKind#SECONDARY}). */
  public AppButton() {
    getStyleClass().addAll(STYLE, kind.getStyleClass());
  }

  private AppButton(@NonNull ButtonKind kind, @NonNull String text, @NonNull Runnable action) {
    this();
    setKind(kind);
    setText(text);
    setOnAction(_ -> action.run());
  }

  public static @NonNull AppButton primary(@NonNull String text, @NonNull Runnable action) {
    return new AppButton(ButtonKind.PRIMARY, text, action);
  }

  /** Knopf zum Hinzufügen, mit Plus-Icon. */
  public static @NonNull AppButton add(@NonNull String text, @NonNull Runnable action) {
    return new AppButton(ButtonKind.ADD, text, action).withIcon(FontAwesomeSolid.PLUS);
  }

  public static @NonNull AppButton secondary(@NonNull String text, @NonNull Runnable action) {
    return new AppButton(ButtonKind.SECONDARY, text, action);
  }

  public static @NonNull AppButton tertiary(@NonNull String text, @NonNull Runnable action) {
    return new AppButton(ButtonKind.TERTIARY, text, action);
  }

  /** Knopf zum Entfernen oder Löschen, mit Papierkorb-Icon. */
  public static @NonNull AppButton danger(@NonNull String text, @NonNull Runnable action) {
    return new AppButton(ButtonKind.DANGER, text, action).withIcon(FontAwesomeSolid.TRASH);
  }

  /** Knopf nur mit Icon; {@code hint} sagt, was er tut (Tooltip und Vorlesetext). */
  public static @NonNull AppButton icon(@NonNull Ikon icon, @NonNull String hint, @NonNull Runnable action) {
    return new AppButton(ButtonKind.ICON, "", action).withIcon(icon).withHint(hint);
  }

  public @NonNull AppButton withIcon(@NonNull Ikon icon) {
    setGraphic(new FontIcon(icon));
    return this;
  }

  /** Tooltip, der die Aktion genauer erklärt. */
  public @NonNull AppButton withHint(@NonNull String text) {
    setHint(text);
    return this;
  }

  /** Kleinere Ausführung für Werkzeugleisten und Tabellenzeilen. */
  public @NonNull AppButton compact() {
    setCompact(true);
    return this;
  }

  /**
   * Sperrt den Knopf sichtbar. Der Grund steht im Tooltip; ein Klick zeigt ihn als Hinweis (in Dialogen unten
   * links), statt die Aktion auszuführen.
   *
   * @param reason Stichpunkt ohne Punkt am Ende, z.B. „Nicht genug Nuyen“
   */
  public void block(@NonNull String reason) {
    blockedReason = reason;
    pseudoClassStateChanged(BLOCKED, true);
    updateTooltip();
  }

  /** Hebt {@link #block} auf; Aktion und Hinweistext gelten wieder. */
  public void unblock() {
    ProblemDisplay display = problemDisplay();
    if (blockedReason != null && display != null) {
      display.showProblem(null);
    }
    blockedReason = null;
    pseudoClassStateChanged(BLOCKED, false);
    updateTooltip();
  }

  /** Auslösen per Maus, Tastatur oder als Standardknopf; gesperrt nennt es nur den Grund. */
  @Override
  public void fire() {
    if (blockedReason == null) {
      super.fire();
      return;
    }
    if (isDisabled()) {
      return;
    }
    ProblemDisplay display = problemDisplay();
    if (display != null) {
      display.showProblem(blockedReason + ".");
    } else {
      String name = getText() == null || getText().isEmpty() ? getAccessibleText() : getText();
      Notices.warn(getScene() == null ? null : getScene().getWindow(), name == null ? "Gesperrt" : name,
          blockedReason + ".");
    }
  }

  private @Nullable ProblemDisplay problemDisplay() {
    for (Parent parent = getParent(); parent != null; parent = parent.getParent()) {
      if (parent instanceof ProblemDisplay display) {
        return display;
      }
    }
    return null;
  }

  public @NonNull ButtonKind getKind() {
    return kind;
  }

  public final void setKind(@NonNull ButtonKind newKind) {
    getStyleClass().remove(kind.getStyleClass());
    kind = newKind;
    getStyleClass().add(newKind.getStyleClass());
  }

  public boolean isCompact() {
    return getStyleClass().contains(STYLE_COMPACT);
  }

  public void setCompact(boolean compact) {
    getStyleClass().remove(STYLE_COMPACT);
    if (compact) {
      getStyleClass().add(STYLE_COMPACT);
    }
  }

  public @Nullable String getHint() {
    return hint;
  }

  public void setHint(@Nullable String hint) {
    this.hint = hint;
    updateTooltip();
  }

  /** Icon für FXML als Ikonli-Kürzel, z.B. {@code fas-save}. */
  public @Nullable String getIconLiteral() {
    return getGraphic() instanceof FontIcon icon ? icon.getIconLiteral() : null;
  }

  public void setIconLiteral(@NonNull String literal) {
    setGraphic(new FontIcon(literal));
  }

  private void updateTooltip() {
    String text = blockedReason == null ? hint : blockedReason;
    setTooltip(text == null ? null : new Tooltip(text));
    if (hint != null && (getText() == null || getText().isEmpty())) {
      setAccessibleText(hint);
    }
  }
}
