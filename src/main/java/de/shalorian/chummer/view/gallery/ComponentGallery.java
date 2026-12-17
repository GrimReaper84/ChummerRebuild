package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.App;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.ButtonKind;
import java.util.List;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Musterseite mit allen Bausteinen aus {@code view.component} in allen Zuständen. Sie ist nur über das Beta-Menü
 * erreichbar und dient als Vorlage für neue Oberflächen; jeder neue Baustein bekommt hier einen Abschnitt.
 */
public final class ComponentGallery {

  private static final @NonNull List<String> SURFACES = List.of("surface-container-lowest", "surface",
      "surface-container-low", "surface-container", "surface-container-high", "surface-container-highest",
      "outline-variant", "outline", "on-surface-variant", "on-surface");
  private static final @NonNull List<String> ACCENTS = List.of("secondary-container", "primary-container", "primary",
      "warning-container", "warning", "error-container", "error", "stun-container", "stun");

  private ComponentGallery() {
  }

  /** Öffnet die Musterseite in einem eigenen, nicht modalen Fenster. */
  public static void open(@Nullable Window owner) {
    ScrollPane scroll = new ScrollPane(content());
    scroll.setFitToWidth(true);
    scroll.getStyleClass().add("attr-scroll");
    Scene scene = new Scene(scroll, 960, 720);
    scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource("style.css")).toExternalForm());
    Stage stage = new Stage();
    stage.initOwner(owner);
    stage.setTitle("Komponenten");
    stage.setScene(scene);
    stage.show();
  }

  private static @NonNull Parent content() {
    VBox page = new VBox(24, AppText.pageTitle("Komponenten"),
        GallerySupport.section("Flächen und Text", swatches(SURFACES)),
        GallerySupport.section("Akzent und Bedeutung", swatches(ACCENTS)),
        GallerySupport.section("Knöpfe", buttons(false)),
        GallerySupport.section("Knöpfe, kompakt", buttons(true)),
        GallerySupport.section("Knöpfe, gesperrt mit Grund (Tooltip und Klick)", blockedButtons()),
        GallerySupport.section("Knöpfe ohne Baustein und deaktiviert",
            GallerySupport.row(new Button("Einfacher Button"), disabledButton())));
    page.getChildren().addAll(DisplaySamples.sections());
    page.getChildren().addAll(InputSamples.sections());
    page.getChildren().addAll(StructureSamples.sections());
    page.getChildren().addAll(DialogSamples.sections());
    page.getStyleClass().add("page");
    page.setPadding(new Insets(20));
    return page;
  }

  private static @NonNull Node buttons(boolean compact) {
    List<AppButton> buttons = List.of(
        AppButton.primary("Speichern", GallerySupport::nothing),
        AppButton.add("Hinzufügen", GallerySupport::nothing),
        AppButton.secondary("Abbrechen", GallerySupport::nothing),
        AppButton.secondary("Einbauen", GallerySupport::nothing).withIcon(FontAwesomeSolid.PUZZLE_PIECE)
            .withHint("Zubehör in die gewählte Waffe einbauen"),
        AppButton.tertiary("Spez. wählen", GallerySupport::nothing),
        AppButton.danger("Entfernen", GallerySupport::nothing),
        AppButton.icon(FontAwesomeSolid.PEN, "Bearbeiten", GallerySupport::nothing));
    buttons.forEach(button -> button.setCompact(compact));
    return GallerySupport.row(buttons.toArray(Node[]::new));
  }

  private static @NonNull Node blockedButtons() {
    return GallerySupport.row(blocked(AppButton.primary("Kaufen", GallerySupport::nothing), "Nicht genug Nuyen"),
        blocked(AppButton.add("Hinzufügen", GallerySupport::nothing), "Erst eine Kategorie wählen"),
        blocked(AppButton.danger("Entfernen", GallerySupport::nothing), "Mit dem Fahrzeug geliefert"),
        blocked(AppButton.icon(FontAwesomeSolid.TRASH, "Entfernen", GallerySupport::nothing),
            "Mit dem Fahrzeug geliefert"));
  }

  private static @NonNull Node blocked(@NonNull AppButton button, @NonNull String reason) {
    button.block(reason);
    return button;
  }

  private static @NonNull Node disabledButton() {
    AppButton button = new AppButton();
    button.setKind(ButtonKind.PRIMARY);
    button.setText("Deaktiviert");
    button.setDisable(true);
    return button;
  }

  private static @NonNull Node swatches(@NonNull List<String> names) {
    return GallerySupport.row(names.stream().map(ComponentGallery::swatch).toArray(Node[]::new));
  }

  private static @NonNull Node swatch(@NonNull String name) {
    Region color = new Region();
    color.setPrefSize(172, 36);
    // Nur die Musterseite setzt Farben direkt, weil sie die Variablen selbst zeigt.
    color.setStyle("-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: -ds-outline-variant; "
        + "-fx-background-color: -ds-" + name + ";");
    return new VBox(4, color, AppText.small(name));
  }
}
