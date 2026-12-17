package de.shalorian.chummer.view.component;

import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/** Quadratischer Rahmen für ein Bild; ohne Bild steht dort ein Platzhalter in derselben Größe. */
public class ImageFrame extends StackPane {

  /** Breite des Rahmens je Seite; das Bild liegt innerhalb, damit er sichtbar bleibt. */
  private static final double BORDER = 1;

  private final @NonNull ImageView view = new ImageView();
  private final @NonNull AppText placeholderText = AppText.small("Kein Bild");
  private final @NonNull VBox placeholder = new VBox(8, new FontIcon(FontAwesomeSolid.IMAGE), placeholderText);

  public ImageFrame() {
    getStyleClass().add("app-image-frame");
    placeholder.setAlignment(Pos.CENTER);
    view.setPreserveRatio(true);
    view.setSmooth(true);
    getChildren().addAll(placeholder, view);
    setSize(200);
  }

  public ImageFrame(double size, @NonNull String placeholderText) {
    this();
    setSize(size);
    setPlaceholder(placeholderText);
  }

  public double getSize() {
    return getPrefWidth();
  }

  /** Kantenlänge in Pixeln; das Bild behält sein Seitenverhältnis. */
  public final void setSize(double size) {
    view.setFitWidth(size - 2 * BORDER);
    view.setFitHeight(size - 2 * BORDER);
    setMinSize(size, size);
    setPrefSize(size, size);
    setMaxSize(size, size);
  }

  public @NonNull String getPlaceholder() {
    return placeholderText.getText();
  }

  public final void setPlaceholder(@NonNull String text) {
    placeholderText.setText(text);
  }

  public @Nullable Image getImage() {
    return view.getImage();
  }

  /** {@code null} zeigt wieder den Platzhalter. */
  public void setImage(@Nullable Image image) {
    view.setImage(image);
    placeholder.setVisible(image == null);
  }
}
