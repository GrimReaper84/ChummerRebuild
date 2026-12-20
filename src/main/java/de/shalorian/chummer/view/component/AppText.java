package de.shalorian.chummer.view.component;

import java.util.Locale;
import javafx.scene.control.Label;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Text des Designsystems. Der Aufrufer wählt die Rolle ({@link TextKind}), nie Schrift oder Größe:
 *
 * <pre>{@code
 * AppText.section("Initiative");
 * AppText.number(Numbers.nuyen(cost));
 * }</pre>
 *
 * <p>In FXML: {@code <AppText kind="SECTION" text="Initiative"/>}.
 */
public class AppText extends Label {

  private @NonNull TextKind kind = TextKind.BODY;
  private @Nullable Tone tone;

  /** Für FXML; ohne weitere Angaben normaler Text ({@link TextKind#BODY}). */
  public AppText() {
    getStyleClass().addAll("app-text", kind.getStyleClass());
    setWrapText(true);
    textProperty().addListener((_, _, _) -> applyCase());
  }

  public AppText(@NonNull TextKind kind, @NonNull String text) {
    this();
    setKind(kind);
    setText(text);
  }

  public static @NonNull AppText pageTitle(@NonNull String text) {
    return new AppText(TextKind.PAGE_TITLE, text);
  }

  public static @NonNull AppText headline(@NonNull String text) {
    return new AppText(TextKind.HEADLINE, text);
  }

  public static @NonNull AppText section(@NonNull String text) {
    return new AppText(TextKind.SECTION, text);
  }

  public static @NonNull AppText title(@NonNull String text) {
    return new AppText(TextKind.TITLE, text);
  }

  public static @NonNull AppText body(@NonNull String text) {
    return new AppText(TextKind.BODY, text);
  }

  public static @NonNull AppText small(@NonNull String text) {
    return new AppText(TextKind.SMALL, text);
  }

  /** Kleine Beschriftung; sie erscheint immer in Großbuchstaben. */
  public static @NonNull AppText overline(@NonNull String text) {
    return new AppText(TextKind.OVERLINE, text);
  }

  /** Wert mit gleich breiten Ziffern; {@code text} kommt fertig formatiert aus {@code utils.Numbers}. */
  public static @NonNull AppText number(@NonNull String text) {
    return new AppText(TextKind.NUMBER, text);
  }

  /** Wie {@link #number}, kleiner und gedämpft. */
  public static @NonNull AppText numberSmall(@NonNull String text) {
    return new AppText(TextKind.NUMBER_SMALL, text);
  }

  /** Färbt den Text nach Bedeutung, z.B. einen verstärkten Wert mit {@link Tone#ACCENT}. */
  public @NonNull AppText withTone(@NonNull Tone tone) {
    setTone(tone);
    return this;
  }

  /** Der gesetzte Ton; {@code null}, solange die Farbe der Rolle gilt. */
  public @Nullable Tone getTone() {
    return tone;
  }

  public void setTone(@NonNull Tone newTone) {
    tone = newTone;
    newTone.applyTo(this);
  }

  /** Nimmt den Ton wieder weg, z.B. wenn ein Wert nicht mehr gewarnt werden muss; danach gilt die Farbe der Rolle. */
  public void clearTone() {
    tone = null;
    Tone.clear(this);
  }

  public @NonNull TextKind getKind() {
    return kind;
  }

  public final void setKind(@NonNull TextKind newKind) {
    getStyleClass().remove(kind.getStyleClass());
    kind = newKind;
    getStyleClass().add(newKind.getStyleClass());
    setWrapText(newKind.wraps());
    applyCase();
  }

  /** Großbuchstaben für {@link TextKind#OVERLINE}; das Stylesheet von JavaFX kann das nicht. */
  private void applyCase() {
    if (kind == TextKind.OVERLINE && getText() != null && !textProperty().isBound()) {
      setText(getText().toUpperCase(Locale.GERMAN));
    }
  }
}
