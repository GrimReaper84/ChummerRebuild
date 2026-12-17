package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.ButtonKind;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.dialog.DialogButtons;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javafx.scene.control.TextField;
import javafx.stage.Window;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Die einfachen Dialoge der App, je ein Aufruf. Alle warten auf die Antwort; Schließen und Escape zählen als Abbruch.
 * Texte sind ganze Sätze, Knöpfe nennen die Aktion („Speichern“ statt „OK“).
 */
public final class AppDialogs {

  private AppDialogs() {
  }

  /** Meldung mit „OK“, z.B. ein Fehler beim Laden ({@link Tone#ERROR}). */
  public static void message(@Nullable Window owner, @NonNull Tone tone, @NonNull String title,
      @NonNull String text) {
    DialogFrame frame = frame(title, text, tone);
    DialogStage stage = new DialogStage(owner, title, frame);
    AppButton ok = AppButton.primary(DialogButtons.OK.getText(), stage::close);
    ok.setDefaultButton(true);
    frame.getActions().add(ok);
    stage.showAndWait();
  }

  public static boolean confirm(@Nullable Window owner, @NonNull String title, @NonNull String text,
      @NonNull String confirmLabel) {
    return new ConfirmDialog(title, confirmLabel).withText(text).show(owner);
  }

  /** Rückfrage vor dem Löschen oder Entfernen; Enter bricht ab. */
  public static boolean confirmDanger(@Nullable Window owner, @NonNull String title, @NonNull String text,
      @NonNull String confirmLabel) {
    return new ConfirmDialog(title, confirmLabel).danger().withText(text).show(owner);
  }

  /**
   * Fragt eine Zeile Text ab.
   *
   * @param label   Beschriftung des Felds
   * @param initial Vorbelegung, markiert zum Überschreiben
   * @return der Text ohne Leerzeichen am Rand, nie leer; nichts bei Abbruch
   */
  public static @NonNull Optional<String> input(@Nullable Window owner, @NonNull String title, @NonNull String text,
      @NonNull String label, @NonNull String initial) {
    DialogFrame frame = frame(title, text, Tone.ACCENT);
    frame.setIcon(FontAwesomeSolid.PEN);
    DialogStage stage = new DialogStage(owner, title, frame);
    AtomicReference<@Nullable String> answer = new AtomicReference<>();
    TextField field = new TextField(initial);
    AppButton confirm = AppButton.primary("Übernehmen", () -> {
      answer.set(field.getText().strip());
      stage.close();
    });
    confirm.setDefaultButton(true);
    field.textProperty().subscribe(value -> {
      if (value.isBlank()) {
        confirm.block("Das Feld ist leer");
      } else {
        confirm.unblock();
      }
    });
    frame.getContent().add(new FormField(label, field));
    frame.getActions().addAll(AppButton.secondary(DialogButtons.CANCEL.getText(), stage::close), confirm);
    stage.setOnShown(_ -> field.selectAll());
    stage.showAndWait();
    return Optional.ofNullable(answer.get());
  }

  /**
   * Lässt zwischen zwei oder drei Aktionen wählen, je ein Knopf, z.B. „Verwerfen“ und „Speichern“. Die letzte ist die
   * Hauptaktion und liegt auf Enter; für mehr Möglichkeiten gibt es {@link SelectionDialog}.
   */
  public static <T> @NonNull Optional<T> choose(@Nullable Window owner, @NonNull String title, @NonNull String text,
      @NonNull List<T> options, @NonNull Function<T, String> label) {
    DialogFrame frame = frame(title, text, Tone.ACCENT);
    frame.setIcon(FontAwesomeSolid.QUESTION_CIRCLE);
    DialogStage stage = new DialogStage(owner, title, frame);
    AtomicReference<@Nullable T> answer = new AtomicReference<>();
    frame.getActions().add(AppButton.secondary(DialogButtons.CANCEL.getText(), stage::close));
    for (T option : options) {
      AppButton button = AppButton.secondary(label.apply(option), () -> {
        answer.set(option);
        stage.close();
      });
      if (option.equals(options.getLast())) {
        button.setKind(ButtonKind.PRIMARY);
        button.setDefaultButton(true);
      }
      frame.getActions().add(button);
    }
    stage.showAndWait();
    return Optional.ofNullable(answer.get());
  }

  private static @NonNull DialogFrame frame(@NonNull String title, @NonNull String text, @NonNull Tone tone) {
    DialogFrame frame = new DialogFrame();
    frame.setSize(DialogSize.S);
    frame.setTone(tone);
    frame.setIcon(tone == Tone.WARNING || tone == Tone.ERROR ? FontAwesomeSolid.EXCLAMATION_TRIANGLE
        : FontAwesomeSolid.INFO_CIRCLE);
    frame.setTitle(title);
    frame.getContent().add(AppText.body(text));
    return frame;
  }
}
