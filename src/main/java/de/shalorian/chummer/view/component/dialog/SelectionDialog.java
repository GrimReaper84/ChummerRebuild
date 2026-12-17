package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.SearchField;
import de.shalorian.chummer.view.dialog.DialogButtons;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Window;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Auswahl aus einer Liste mit Suche: ein Eintrag oder mehrere bis zu einer Obergrenze, auf Wunsch auch ein eigener.
 * Klick oder Leertaste wählt, Enter bestätigt. Für Kataloge mit Kosten und Einzelheiten ist {@link CatalogDialogLayout}
 * gedacht.
 *
 * <pre>{@code
 * Optional<Selection<String>> choice = SelectionDialog.single("Spezialisierung wählen", names, Function.identity())
 *     .withCustomEntry("Oder eigene Spezialisierung", "z.B. Schnellziehen")
 *     .show(owner);
 * }</pre>
 *
 * @param <T> Typ der Einträge; er braucht ein passendes {@code equals}
 */
public final class SelectionDialog<T> {

  private final @NonNull String title;
  private final @NonNull List<T> options;
  private final @NonNull Function<T, String> text;
  private final int limit;
  private @NonNull Function<T, String> description = _ -> "";
  private @NonNull Function<T, @Nullable String> problem = _ -> null;
  private @NonNull String overline = "";
  private @NonNull String subtitle = "";
  private @NonNull String confirmLabel = "Übernehmen";
  private @Nullable String customLabel;
  private @NonNull String customPrompt = "";

  private SelectionDialog(@NonNull String title, @NonNull List<T> options, @NonNull Function<T, String> text,
      int limit) {
    this.title = title;
    this.options = options;
    this.text = text;
    this.limit = limit;
  }

  public static <T> @NonNull SelectionDialog<T> single(@NonNull String title, @NonNull List<T> options,
      @NonNull Function<T, String> text) {
    return new SelectionDialog<>(title, options, text, 1);
  }

  /** Mehrfachauswahl, höchstens {@code limit} Einträge (mindestens 2, sonst {@link #single}). */
  public static <T> @NonNull SelectionDialog<T> multiple(@NonNull String title, @NonNull List<T> options,
      @NonNull Function<T, String> text, int limit) {
    return new SelectionDialog<>(title, options, text, limit);
  }

  public @NonNull SelectionDialog<T> withDescription(@NonNull Function<T, String> value) {
    description = value;
    return this;
  }

  /** Sperrt Einträge, für die {@code reason} einen Grund liefert; sie bleiben sichtbar und nennen ihn. */
  public @NonNull SelectionDialog<T> blockedWhen(@NonNull Function<T, @Nullable String> reason) {
    problem = reason;
    return this;
  }

  /** Erlaubt einen selbst eingegebenen Eintrag unter der Liste. */
  public @NonNull SelectionDialog<T> withCustomEntry(@NonNull String label, @NonNull String prompt) {
    customLabel = label;
    customPrompt = prompt;
    return this;
  }

  public @NonNull SelectionDialog<T> withOverline(@NonNull String value) {
    overline = value;
    return this;
  }

  public @NonNull SelectionDialog<T> withSubtitle(@NonNull String value) {
    subtitle = value;
    return this;
  }

  public @NonNull SelectionDialog<T> withConfirmLabel(@NonNull String value) {
    confirmLabel = value;
    return this;
  }

  /** Öffnet den Dialog und wartet; nichts bei Abbruch. */
  public @NonNull Optional<Selection<T>> show(@Nullable Window owner) {
    AtomicReference<@Nullable Selection<T>> answer = new AtomicReference<>();
    SelectionModel<T> model = new SelectionModel<>(options, limit, problem);
    DialogFrame frame = new DialogFrame();
    DialogStage stage = new DialogStage(owner, title, frame);
    fill(frame, model, () -> {
      answer.set(model.result());
      stage.close();
    }, stage::close);
    stage.showAndWait();
    return Optional.ofNullable(answer.get());
  }

  private void fill(@NonNull DialogFrame frame, @NonNull SelectionModel<T> model, @NonNull Runnable onConfirm,
      @NonNull Runnable onCancel) {
    frame.setSize(DialogSize.L);
    frame.setIcon(FontAwesomeSolid.LIST_UL);
    frame.setOverline(overline);
    frame.setTitle(title);
    frame.setSubtitle(subtitle);

    AppButton confirm = AppButton.primary(confirmLabel, onConfirm);
    confirm.setDefaultButton(true);
    ListView<T> list = new ListView<>();
    TextField custom = new TextField();
    FormField customField = new FormField(customLabel == null ? "" : customLabel, custom);
    Runnable refresh = () -> {
      // bei jeder Änderung neu prüfen: Eine abgewählte Zeile kann Platz für den eigenen Eintrag schaffen
      String customProblem = model.setCustom(custom.getText());
      customField.setError(customProblem == null ? null : customProblem + ".");
      list.refresh();
      if (customProblem != null) {
        confirm.block(customProblem);
      } else if (model.count() == 0) {
        confirm.block("Nichts ausgewählt");
      } else {
        confirm.unblock();
      }
      frame.setStatus(model.isSingle() ? "" : "%d von %d gewählt".formatted(model.count(), model.limit()));
    };

    SearchField search = new SearchField();
    search.textProperty().subscribe(query -> list.getItems().setAll(model.matching(query, text)));
    list.getStyleClass().add("app-selection-list");
    list.setPrefHeight(260);
    list.setPlaceholder(AppText.small("Kein Eintrag passt zur Suche."));
    list.setCellFactory(_ -> new SelectionCell<>(model, text, description,
        option -> toggle(model, option, custom, refresh, frame)));
    list.setOnKeyPressed(event -> {
      T focused = list.getFocusModel().getFocusedItem();
      if (event.getCode() == KeyCode.SPACE && focused != null) {
        toggle(model, focused, custom, refresh, frame);
        event.consume();
      }
    });
    frame.getContent().addAll(search, list);

    if (customLabel != null) {
      custom.setPromptText(customPrompt);
      custom.textProperty().addListener((_, _, _) -> refresh.run());
      frame.getContent().add(customField);
    }
    frame.getActions().setAll(AppButton.secondary(DialogButtons.CANCEL.getText(), onCancel), confirm);
    refresh.run();
  }

  private static <T> void toggle(@NonNull SelectionModel<T> model, @NonNull T option, @NonNull TextField custom,
      @NonNull Runnable refresh, @NonNull DialogFrame frame) {
    String reason = model.toggle(option);
    if (reason == null && model.isSingle()) {
      custom.clear();
    }
    refresh.run();
    frame.showProblem(reason == null ? null : reason + ".");
  }
}
