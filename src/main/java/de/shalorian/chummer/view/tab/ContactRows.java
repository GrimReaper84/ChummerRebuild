package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/** Gemeinsame Zellen der Karten Kontakte und Feinde: Name mit Angaben darunter, Stufe der Connection, Knöpfe. */
final class ContactRows {

  private static final int BUTTON_GAP = 4;

  private ContactRows() {
  }

  /**
   * Name; darunter klein {@code origin} (z.B. „Aus der Gabe Mafiasoldat“), {@code cost} (z.B. „Kosten: 9 BP“), Art
   * und Modifikatoren samt modifizierter Stufe (nur mit Runner-Kompendium und nicht bei einer Person), die
   * Beschreibung und {@code extra}, z.B. die Bedeutung der Feindschaftsstufe. Kosten, modifizierte Stufe und
   * {@code extra} folgen über {@code refreshers} jeder Änderung. Kosten und modifizierte Stufe stehen hier statt in
   * eigenen Spalten bzw. im Stepper, damit dem Namen auch im schmalen Fenster Platz bleibt.
   */
  static @NonNull Node name(@NonNull Contact contact, boolean rk, @Nullable String origin,
      @Nullable Supplier<String> cost, @Nullable Supplier<String> extra, @NonNull List<Runnable> refreshers) {
    VBox cell = new VBox(AppText.body(contact.getName()));
    if (origin != null) {
      cell.getChildren().add(AppText.small(origin));
    }
    if (cost != null) {
      cell.getChildren().add(refreshed(cost, refreshers));
    }
    if (rk && contact.getKind() != ContactKind.PERSON) {
      cell.getChildren().add(refreshed(() -> {
        String modifiers = contact.getModifiersText();
        return contact.getKind().getDisplayName() + (modifiers.isEmpty() ? ""
            : " · " + modifiers + " · Stufe " + Numbers.integer(contact.getModifiedConnection()));
      }, refreshers));
    }
    String description = contact.getDescription();
    if (description != null && !description.isBlank()) {
      cell.getChildren().add(AppText.small(description));
    }
    if (extra != null) {
      cell.getChildren().add(refreshed(extra, refreshers));
    }
    return cell;
  }

  private static @NonNull AppText refreshed(@NonNull Supplier<String> text, @NonNull List<Runnable> refreshers) {
    AppText label = AppText.small("");
    Runnable refresh = () -> label.setText(text.get());
    refreshers.add(refresh);
    refresh.run();
    return label;
  }

  /**
   * Connectionstufe 1–6 über +/− (die modifizierte Stufe steht unter dem Namen); gesperrt mit
   * {@code lock} (Gabe, Feinde in der Karriere), sonst prüft {@code validator} den Schritt um 1 (Grenze 14, RK S. 132,
   * bei Feinden die Grenze des Handicaps).
   */
  static @NonNull RowModel connectionModel(@NonNull Contact contact, @Nullable String lock,
      @NonNull IntFunction<@Nullable String> validator) {
    return new RatingModel(contact.getName() + " Connection", contact::getConnection, contact::setConnection,
        Contact.MIN_RATING, Contact.MAX_RATING, lock) {
      @Override
      public @Nullable String incrementProblem() {
        String problem = super.incrementProblem();
        return problem != null ? problem : validator.apply(1);
      }
    };
  }

  /** Stift und Mülleimer; der Mülleimer ist mit {@code lock} gesperrt und nennt den Grund. */
  static @NonNull Node buttons(@NonNull String name, @NonNull Runnable edit, @NonNull Runnable remove,
      @Nullable String lock) {
    AppButton editButton = AppButton.icon(FontAwesomeSolid.PEN, name + " bearbeiten", edit).compact();
    AppButton removeButton = AppButton.icon(FontAwesomeSolid.TRASH, name + " entfernen", remove).compact();
    if (lock != null) {
      removeButton.block(lock);
    }
    HBox buttons = new HBox(BUTTON_GAP, editButton, removeButton);
    buttons.setAlignment(Pos.CENTER_RIGHT);
    return buttons;
  }
}
