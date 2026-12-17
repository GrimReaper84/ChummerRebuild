package de.shalorian.chummer.view.component;

import org.controlsfx.control.textfield.CustomTextField;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Suchfeld mit Lupe und einem Knopf zum Leeren, sobald etwas darin steht. Es ist ein normales {@code TextField}; die
 * passende Filterregel steht in {@link SearchText}.
 */
public class SearchField extends CustomTextField {

  public SearchField() {
    this("Suche…");
  }

  public SearchField(@NonNull String prompt) {
    getStyleClass().add("app-search-field");
    setPromptText(prompt);
    setLeft(new FontIcon(FontAwesomeSolid.SEARCH));
    AppButton clear = new AppButton();
    clear.setKind(ButtonKind.ICON);
    clear.withIcon(FontAwesomeSolid.TIMES).withHint("Suche leeren");
    clear.setFocusTraversable(false);
    clear.setOnAction(_ -> {
      clear();
      requestFocus();
    });
    clear.visibleProperty().bind(textProperty().isNotEmpty());
    setRight(clear);
  }
}
