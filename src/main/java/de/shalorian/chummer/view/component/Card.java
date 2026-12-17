package de.shalorian.chummer.view.component;

import javafx.beans.DefaultProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Karte mit Titel, Inhalt und optional einem Zusatz rechts im Kopf sowie Knöpfen im Fuß. Drei Formen ({@link CardKind}):
 *
 * <ul>
 *   <li>{@link #flat}: Übersicht, z.B. im Status-Panel; kleiner Titel in Großbuchstaben
 *   <li>{@link #section}: Abschnitt einer Seite, z.B. mit Eingabefeldern; größerer Titel
 *   <li>{@link #detail}: Einzelheiten eines Gegenstands; Titel mit Untertitel, Trennlinien und Knöpfe
 * </ul>
 *
 * <pre>{@code
 * Card.detail(weapon.getName(), "Leichte Pistole", text)
 *     .withTrailing(new Badge("4K", Tone.ACCENT))
 *     .withActions(AppButton.danger("Entfernen", this::remove));
 * }</pre>
 *
 * <p>In FXML: {@code <Card title="Initiative">…</Card>}, der Inhalt steht direkt in der Karte.
 */
@DefaultProperty("content")
public class Card extends VBox {

  private final @NonNull VBox titles = new VBox();
  private final @NonNull HBox header = new HBox(titles);
  private final @NonNull VBox content = new VBox();
  private final @NonNull HBox footer = new HBox();
  private @NonNull String title = "";
  private @NonNull String subtitle = "";
  private @NonNull CardKind kind = CardKind.FLAT;

  public Card() {
    getStyleClass().addAll("app-card", kind.getStyleClass());
    header.getStyleClass().add("app-card-header");
    content.getStyleClass().add("app-card-content");
    footer.getStyleClass().add("app-card-footer");
    HBox.setHgrow(titles, Priority.ALWAYS);
    header.setAlignment(Pos.TOP_LEFT);
    footer.setAlignment(Pos.CENTER_RIGHT);
    footer.getChildren().subscribe(this::rebuild);
    getChildren().add(content);
  }

  public static @NonNull Card flat(@NonNull String title, @NonNull Node... content) {
    Card card = new Card();
    card.setTitle(title);
    card.getContent().addAll(content);
    return card;
  }

  public static @NonNull Card section(@NonNull String title, @NonNull Node... content) {
    Card card = flat(title, content);
    card.setKind(CardKind.SECTION);
    return card;
  }

  public static @NonNull Card detail(@NonNull String title, @NonNull String subtitle, @NonNull Node... content) {
    Card card = flat(title, content);
    card.setKind(CardKind.DETAIL);
    card.setSubtitle(subtitle);
    return card;
  }

  /** Kurzer Zusatz rechts im Kopf, z.B. ein {@link Badge}. */
  public @NonNull Card withTrailing(@NonNull Node node) {
    setTrailing(node);
    return this;
  }

  public @NonNull Card withActions(@NonNull Node... actions) {
    getActions().setAll(actions);
    return this;
  }

  /** Knöpfe im Fuß der Karte. */
  public @NonNull ObservableList<Node> getActions() {
    return footer.getChildren();
  }

  public @NonNull ObservableList<Node> getContent() {
    return content.getChildren();
  }

  public @NonNull String getTitle() {
    return title;
  }

  public void setTitle(@NonNull String title) {
    this.title = title;
    rebuild();
  }

  public @NonNull String getSubtitle() {
    return subtitle;
  }

  public void setSubtitle(@NonNull String subtitle) {
    this.subtitle = subtitle;
    rebuild();
  }

  public @NonNull CardKind getKind() {
    return kind;
  }

  public void setKind(@NonNull CardKind newKind) {
    getStyleClass().remove(kind.getStyleClass());
    kind = newKind;
    getStyleClass().add(newKind.getStyleClass());
    rebuild();
  }

  public @Nullable Node getTrailing() {
    return header.getChildren().size() > 1 ? header.getChildren().getLast() : null;
  }

  public void setTrailing(@Nullable Node node) {
    header.getChildren().setAll(titles);
    if (node != null) {
      header.getChildren().add(node);
    }
    rebuild();
  }

  /** Setzt Kopf und Fuß neu zusammen; leere Teile entfallen samt Trennlinie. */
  private void rebuild() {
    titles.getChildren().clear();
    if (!title.isEmpty()) {
      titles.getChildren().add(kind.title(title));
    }
    if (!subtitle.isEmpty()) {
      titles.getChildren().add(AppText.small(subtitle));
    }
    getChildren().setAll(content);
    if (!titles.getChildren().isEmpty() || header.getChildren().size() > 1) {
      getChildren().addFirst(header);
    }
    if (!footer.getChildren().isEmpty()) {
      getChildren().add(footer);
    }
  }
}
