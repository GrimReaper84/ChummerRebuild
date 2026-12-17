package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.App;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.ButtonKind;
import java.util.List;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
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

  static @NonNull Parent content() {
    Label title = new Label("Komponenten");
    title.getStyleClass().add("page-title");
    VBox page = new VBox(24, title,
        section("Flächen und Text", swatches(SURFACES)),
        section("Akzent und Bedeutung", swatches(ACCENTS)),
        section("Schriften", fontSamples()),
        section("Knöpfe", row(buttons(false))),
        section("Knöpfe, kompakt", row(buttons(true))),
        section("Knöpfe, gesperrt mit Grund (Tooltip und Klick)", row(blockedButtons())),
        section("Knöpfe ohne Baustein und deaktiviert",
            row(List.of(new Button("Einfacher Button"), disabledButton()))));
    page.getStyleClass().add("page");
    page.setPadding(new Insets(20));
    return page;
  }

  private static @NonNull List<Node> buttons(boolean compact) {
    List<AppButton> buttons = List.of(
        AppButton.primary("Speichern", ComponentGallery::nothing),
        AppButton.add("Hinzufügen", ComponentGallery::nothing),
        AppButton.secondary("Abbrechen", ComponentGallery::nothing),
        AppButton.secondary("Einbauen", ComponentGallery::nothing).withIcon(FontAwesomeSolid.PUZZLE_PIECE)
            .withHint("Zubehör in die gewählte Waffe einbauen"),
        AppButton.tertiary("Spez. wählen", ComponentGallery::nothing),
        AppButton.danger("Entfernen", ComponentGallery::nothing),
        AppButton.icon(FontAwesomeSolid.PEN, "Bearbeiten", ComponentGallery::nothing));
    buttons.forEach(button -> button.setCompact(compact));
    return List.copyOf(buttons);
  }

  private static @NonNull List<Node> blockedButtons() {
    return List.of(blocked(AppButton.primary("Kaufen", ComponentGallery::nothing), "Nicht genug Nuyen"),
        blocked(AppButton.add("Hinzufügen", ComponentGallery::nothing), "Erst eine Kategorie wählen"),
        blocked(AppButton.danger("Entfernen", ComponentGallery::nothing), "Mit dem Fahrzeug geliefert"),
        blocked(AppButton.icon(FontAwesomeSolid.TRASH, "Entfernen", ComponentGallery::nothing),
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

  private static void nothing() {
    // Die Knöpfe der Musterseite zeigen nur ihr Aussehen.
  }

  private static @NonNull Node swatches(@NonNull List<String> names) {
    return row(names.stream().map(ComponentGallery::swatch).toList());
  }

  private static @NonNull Node swatch(@NonNull String name) {
    Region color = new Region();
    color.setPrefSize(172, 36);
    // Nur die Musterseite setzt Farben direkt, weil sie die Variablen selbst zeigt.
    color.setStyle("-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: -ds-outline-variant; "
        + "-fx-background-color: -ds-" + name + ";");
    Label label = new Label(name);
    label.getStyleClass().add("key-caption");
    return new VBox(4, color, label);
  }

  private static @NonNull Node fontSamples() {
    return new VBox(8,
        fontSample("\"Chakra Petch\"", "bold", 28, "Seitentitel, Chakra Petch Bold 28"),
        fontSample("\"Chakra Petch SemiBold\"", "normal", 22, "Überschrift, Chakra Petch SemiBold 22"),
        fontSample("\"Chakra Petch SemiBold\"", "normal", 16, "Abschnitt, Chakra Petch SemiBold 16"),
        fontSample("\"Inter SemiBold\"", "normal", 14, "Kartentitel, Inter SemiBold 14"),
        fontSample("\"Inter\"", "normal", 13, "Fließtext, Inter Regular 13"),
        fontSample("\"JetBrains Mono SemiBold\"", "normal", 13,
            "12400 ¥  6,00  −2  Zahlen, JetBrains Mono SemiBold 13"),
        fontSample("\"JetBrains Mono Medium\"", "normal", 12,
            "12400 ¥  6,00  −2  Zahlen, JetBrains Mono Medium 12"));
  }

  private static @NonNull Node fontSample(@NonNull String family, @NonNull String weight, int size,
      @NonNull String text) {
    Label label = new Label(text);
    label.setStyle("-fx-font-family: " + family + "; -fx-font-weight: " + weight + "; -fx-font-size: " + size
        + "px; -fx-text-fill: -ds-on-surface;");
    return label;
  }

  private static @NonNull Node row(@NonNull List<? extends Node> nodes) {
    FlowPane row = new FlowPane(12, 12);
    row.setAlignment(Pos.CENTER_LEFT);
    row.getChildren().addAll(nodes);
    return row;
  }

  private static @NonNull Node section(@NonNull String title, @NonNull Node content) {
    Label label = new Label(title);
    label.getStyleClass().add("section-title");
    return new VBox(12, label, content);
  }
}
