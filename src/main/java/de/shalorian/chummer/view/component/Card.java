package de.shalorian.chummer.view.component;

import javafx.beans.DefaultProperty;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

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
 *
 * <p>{@link #setCollapsible zuklappbar}: Ein Chevron vor dem Titel und ein Klick auf den Titel klappen Inhalt und Fuß
 * ein und aus; Kopf und Zusatz bleiben sichtbar. Wird die Karte bei jeder Änderung neu gebaut, hält der Aufrufer den
 * Zustand und setzt ihn über {@link #expandedProperty()} wieder.
 */
@DefaultProperty("content")
public class Card extends VBox {

  private static final @NonNull String STYLE_COLLAPSIBLE = "app-card-collapsible";

  private final @NonNull VBox titles = new VBox();
  private final @NonNull HBox header = new HBox(titles);
  private final @NonNull VBox content = new VBox();
  private final @NonNull HBox footer = new HBox();
  private @NonNull String title = "";
  private @NonNull String subtitle = "";
  private @NonNull CardKind kind = CardKind.FLAT;
  private @Nullable Node trailing;
  private boolean collapsible;
  private final @NonNull BooleanProperty expanded = new SimpleBooleanProperty(this, "expanded", true);
  /** Chevron zum Zuklappen; erst angelegt, wenn die Karte zuklappbar wird. */
  private @Nullable AppButton toggle;

  public Card() {
    getStyleClass().addAll("app-card", kind.getStyleClass());
    header.getStyleClass().add("app-card-header");
    content.getStyleClass().add("app-card-content");
    footer.getStyleClass().add("app-card-footer");
    HBox.setHgrow(titles, Priority.ALWAYS);
    header.setAlignment(Pos.TOP_LEFT);
    footer.setAlignment(Pos.CENTER_RIGHT);
    footer.getChildren().subscribe(this::rebuild);
    expanded.subscribe(this::rebuild);
    titles.setOnMouseClicked(_ -> {
      if (collapsible) {
        setExpanded(!isExpanded());
      }
    });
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
    return trailing;
  }

  public void setTrailing(@Nullable Node node) {
    trailing = node;
    rebuild();
  }

  /** Zuklappbar machen, z.B. für Karten, die nicht immer gebraucht werden. */
  public @NonNull Card withCollapsible(boolean startExpanded) {
    setCollapsible(true);
    setExpanded(startExpanded);
    return this;
  }

  public boolean isCollapsible() {
    return collapsible;
  }

  public void setCollapsible(boolean value) {
    collapsible = value;
    if (value && toggle == null) {
      toggle = AppButton.icon(FontAwesomeSolid.CHEVRON_DOWN, "Zuklappen", () -> setExpanded(!isExpanded())).compact();
    }
    titles.setCursor(value ? Cursor.HAND : null);
    getStyleClass().remove(STYLE_COLLAPSIBLE);
    if (value) {
      getStyleClass().add(STYLE_COLLAPSIBLE);
    }
    rebuild();
  }

  /** Ob der Inhalt zu sehen ist; ohne {@link #setCollapsible zuklappbar} immer. */
  public @NonNull BooleanProperty expandedProperty() {
    return expanded;
  }

  public boolean isExpanded() {
    return expanded.get();
  }

  public void setExpanded(boolean value) {
    expanded.set(value);
  }

  /** Setzt Kopf und Fuß neu zusammen; leere Teile entfallen samt Trennlinie. */
  private void rebuild() {
    header.getChildren().setAll(titles);
    // zuklappbar steht der Titel mittig neben dem Chevron, sonst oben bündig (Untertitel, hoher Zusatz)
    header.setAlignment(collapsible ? Pos.CENTER_LEFT : Pos.TOP_LEFT);
    titles.setAlignment(collapsible ? Pos.CENTER_LEFT : Pos.TOP_LEFT);
    if (collapsible && toggle != null) {
      boolean open = isExpanded();
      toggle.withIcon(open ? FontAwesomeSolid.CHEVRON_DOWN : FontAwesomeSolid.CHEVRON_RIGHT);
      toggle.setHint(open ? "Zuklappen" : "Aufklappen");
      header.getChildren().addFirst(toggle);
    }
    if (trailing != null) {
      header.getChildren().add(trailing);
    }
    titles.getChildren().clear();
    if (!title.isEmpty()) {
      titles.getChildren().add(kind.title(title));
    }
    if (!subtitle.isEmpty()) {
      titles.getChildren().add(AppText.small(subtitle));
    }
    boolean open = !collapsible || isExpanded();
    getChildren().clear();
    if (open) {
      getChildren().add(content);
    }
    if (!titles.getChildren().isEmpty() || header.getChildren().size() > 1) {
      getChildren().addFirst(header);
    }
    if (open && !footer.getChildren().isEmpty()) {
      getChildren().add(footer);
    }
  }
}
