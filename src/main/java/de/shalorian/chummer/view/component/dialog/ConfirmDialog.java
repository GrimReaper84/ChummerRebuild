package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.ButtonKind;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.ChangeRow;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.dialog.DialogButtons;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javafx.scene.control.CheckBox;
import javafx.stage.Window;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Rückfrage, die zeigt, was die Aktion ändert. Für eine Rückfrage ohne Einzelheiten genügt {@link AppDialogs#confirm}.
 *
 * <pre>{@code
 * boolean remove = new ConfirmDialog("Reflexbooster entfernen?", "Implantat entfernen")
 *     .danger()
 *     .withText("Das Implantat wird aus dem Charakterbogen entfernt.")
 *     .withChange(new ChangeRow("Essenz", "2,50", "4,50", Tone.ACCENT))
 *     .show(owner);
 * }</pre>
 */
public final class ConfirmDialog {

  private final @NonNull String title;
  private final @NonNull String confirmLabel;
  private final @NonNull List<ChangeRow> changes = new ArrayList<>();
  private @NonNull Tone tone = Tone.ACCENT;
  private @NonNull String overline = "";
  private @NonNull String text = "";
  private @NonNull String source = "";
  private @NonNull String status = "";
  private @Nullable String acknowledgement;
  private @Nullable String option;
  private @NonNull String optionText = "";
  private boolean optionSelected;

  /**
   * Noch ohne Fenster; {@link #show} öffnet es.
   *
   * @param title        Frage, z.B. „Reflexbooster entfernen?“
   * @param confirmLabel was der Knopf tut, z.B. „Implantat entfernen“ statt „OK“
   */
  public ConfirmDialog(@NonNull String title, @NonNull String confirmLabel) {
    this.title = title;
    this.confirmLabel = confirmLabel;
  }

  /** Entfernt oder löscht etwas: roter Knopf, und Enter bricht ab, statt zu löschen. */
  public @NonNull ConfirmDialog danger() {
    tone = Tone.ERROR;
    return this;
  }

  /** Erlaubt, verletzt aber eine Regel oder Empfehlung. */
  public @NonNull ConfirmDialog warning() {
    tone = Tone.WARNING;
    return this;
  }

  public @NonNull ConfirmDialog withOverline(@NonNull String value) {
    overline = value;
    return this;
  }

  public @NonNull ConfirmDialog withText(@NonNull String value) {
    text = value;
    return this;
  }

  /** Eine Zeile unter „Auswirkung“. */
  public @NonNull ConfirmDialog withChange(@NonNull ChangeRow change) {
    changes.add(change);
    return this;
  }

  /** Quelle rechts neben „Auswirkung“, z.B. „GRW S. 346“. */
  public @NonNull ConfirmDialog withSource(@NonNull String value) {
    source = value;
    return this;
  }

  /** Zustand unten links, z.B. ob sich die Aktion rückgängig machen lässt. */
  public @NonNull ConfirmDialog withStatus(@NonNull String value) {
    status = value;
    return this;
  }

  /** Verlangt ein Häkchen bei {@code label}, bevor bestätigt werden kann. */
  public @NonNull ConfirmDialog withAcknowledgement(@NonNull String label) {
    acknowledgement = label;
    return this;
  }

  /**
   * Ein freier Haken, z.B. „Gratis“: Er sperrt nichts, ersetzt aber den Text durch {@code textWhenSelected}, solange er
   * gesetzt ist. Nach {@link #show} liefert {@link #isOptionSelected()} seinen Stand.
   */
  public @NonNull ConfirmDialog withOption(@NonNull String label, @NonNull String textWhenSelected) {
    option = label;
    optionText = textWhenSelected;
    return this;
  }

  /** Ob der Haken aus {@link #withOption} beim Bestätigen gesetzt war; ohne Bestätigung {@code false}. */
  public boolean isOptionSelected() {
    return optionSelected;
  }

  /** Öffnet den Dialog und wartet; {@code true} nur, wenn bestätigt wurde. */
  public boolean show(@Nullable Window owner) {
    AtomicBoolean confirmed = new AtomicBoolean();
    DialogFrame frame = new DialogFrame();
    DialogStage stage = new DialogStage(owner, title, frame);
    fill(frame, () -> {
      confirmed.set(true);
      stage.close();
    }, stage::close);
    stage.showAndWait();
    if (!confirmed.get()) {
      optionSelected = false;
    }
    return confirmed.get();
  }

  private void fill(@NonNull DialogFrame frame, @NonNull Runnable onConfirm, @NonNull Runnable onCancel) {
    frame.setTone(tone);
    frame.setIcon(switch (tone) {
      case ERROR -> FontAwesomeSolid.TRASH;
      case WARNING -> FontAwesomeSolid.EXCLAMATION_TRIANGLE;
      case NEUTRAL, ACCENT -> FontAwesomeSolid.QUESTION_CIRCLE;
    });
    frame.setOverline(overline);
    frame.setTitle(title);
    frame.setStatus(status);
    AppText body = AppText.body(text);
    if (!text.isEmpty() || option != null) {
      frame.getContent().add(body);
    }
    if (!changes.isEmpty()) {
      Card card = Card.flat("Auswirkung", changes.toArray(ChangeRow[]::new));
      if (!source.isEmpty()) {
        card.setTrailing(AppText.numberSmall(source));
      }
      frame.getContent().add(card);
    }

    boolean danger = tone == Tone.ERROR;
    AppButton cancel = AppButton.secondary(DialogButtons.CANCEL.getText(), onCancel);
    AppButton confirm = AppButton.secondary(confirmLabel, onConfirm);
    confirm.setKind(danger ? ButtonKind.DANGER : ButtonKind.PRIMARY);
    cancel.setDefaultButton(danger);
    confirm.setDefaultButton(!danger);
    if (acknowledgement != null) {
      CheckBox check = new CheckBox(acknowledgement);
      check.setWrapText(true);
      check.selectedProperty().subscribe(selected -> {
        if (selected) {
          confirm.unblock();
        } else {
          confirm.block("Zuerst das Häkchen setzen");
        }
      });
      frame.getContent().add(check);
    }
    if (option != null) {
      CheckBox check = new CheckBox(option);
      check.setWrapText(true);
      check.selectedProperty().subscribe(selected -> {
        optionSelected = selected;
        body.setText(selected ? optionText : text);
      });
      frame.getContent().add(check);
    }
    frame.getActions().setAll(cancel, confirm);
  }
}
