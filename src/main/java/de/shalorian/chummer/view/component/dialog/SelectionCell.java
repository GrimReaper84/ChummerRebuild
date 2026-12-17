package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.view.component.AppText;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeRegular;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/** Zeile im {@link SelectionDialog}: Auswahlzeichen, Name und darunter Beschreibung oder Sperrgrund. */
final class SelectionCell<T> extends ListCell<T> {

  private static final @NonNull PseudoClass BLOCKED = PseudoClass.getPseudoClass("blocked");
  private static final @NonNull PseudoClass CHOSEN = PseudoClass.getPseudoClass("chosen");

  private final @NonNull SelectionModel<T> model;
  private final @NonNull Function<T, String> text;
  private final @NonNull Function<T, String> description;
  private final @NonNull FontIcon mark = new FontIcon(FontAwesomeRegular.CIRCLE);
  private final @NonNull AppText name = AppText.title("");
  private final @NonNull AppText detail = AppText.small("");
  private final @NonNull HBox row;

  SelectionCell(@NonNull SelectionModel<T> model, @NonNull Function<T, String> text,
      @NonNull Function<T, String> description, @NonNull Consumer<T> onClick) {
    this.model = model;
    this.text = text;
    this.description = description;
    VBox texts = new VBox(name, detail);
    HBox.setHgrow(texts, Priority.ALWAYS);
    row = new HBox(12, mark, texts);
    row.setAlignment(Pos.CENTER_LEFT);
    // Breite der Liste statt der des Textes, damit lange Beschreibungen umbrechen
    setPrefWidth(0);
    setOnMouseClicked(event -> {
      if (event.getButton() == MouseButton.PRIMARY && getItem() != null) {
        onClick.accept(getItem());
      }
    });
  }

  @Override
  protected void updateItem(@Nullable T item, boolean empty) {
    super.updateItem(item, empty);
    if (empty || item == null) {
      setGraphic(null);
      pseudoClassStateChanged(BLOCKED, false);
      pseudoClassStateChanged(CHOSEN, false);
      return;
    }
    String problem = model.problem(item);
    boolean chosen = model.isChosen(item);
    name.setText(text.apply(item));
    detail.setText(problem == null ? description.apply(item) : problem);
    detail.setVisible(!detail.getText().isEmpty());
    detail.setManaged(detail.isVisible());
    if (model.isSingle()) {
      mark.setIconCode(chosen ? FontAwesomeSolid.CHECK_CIRCLE : FontAwesomeRegular.CIRCLE);
    } else {
      mark.setIconCode(chosen ? FontAwesomeSolid.CHECK_SQUARE : FontAwesomeRegular.SQUARE);
    }
    pseudoClassStateChanged(BLOCKED, problem != null);
    pseudoClassStateChanged(CHOSEN, chosen);
    setGraphic(row);
  }
}
