package de.shalorian.chummer.view.shell;

import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.ButtonKind;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Das Status-Panel rechts neben bzw. über dem Charakterbogen (ADR-101, ersetzt das Slide-Panel aus ADR-049).
 * Angepinnt steht es als feste Spalte neben der Seite, sofern der Bogen breit genug ist; sonst gleitet es über die
 * Seite, und eine Abdeckung schließt es beim Klick daneben, ohne dass der Klick die Seite erreicht. Geöffnet und
 * geschlossen wird es über den Status-Knopf der Fußzeile ({@link #toggle}); Pin und Schließen liefert
 * {@link #headerActions} für den Kopf des Inhalts.
 */
public final class StatusPanel {

  /** Breite des Panels, wie der rechte Inspektor der Vorlagen. */
  static final double WIDTH = 340;
  /** Ab dieser Breite des Bogens dockt ein angepinntes Panel an (Seitenleiste + Panel + gut 560 px Seite). */
  static final double DOCK_MIN_HOST_WIDTH = 1100;
  private static final Duration SLIDE_TIME = Duration.millis(180);
  private static final double SHADOW_RADIUS = 12;
  private static final double SHADOW_OPACITY = 0.45;

  private final @NonNull ScrollPane panel = new ScrollPane();
  private final @NonNull Pane scrim = new Pane();
  private final @NonNull HBox row;
  private final @NonNull StackPane host;
  private final @NonNull TranslateTransition slide = new TranslateTransition(SLIDE_TIME, panel);
  private final @NonNull StatusPinSetting pin;
  private final @NonNull AppButton pinButton;
  private final @NonNull AppButton closeButton = AppButton.icon(FontAwesomeSolid.TIMES, "Status schließen",
      this::close).compact();
  /** Strenge Referenz auf den schwachen Zuhörer am gemeinsamen Pin; lebt so lange wie das Panel. */
  private final @NonNull InvalidationListener pinListener = _ -> onPinChanged();
  private boolean open;
  private boolean docked;
  /** Ob der Bogen schon eine Breite hatte; erst dann steht fest, ob ein angepinntes Panel andocken kann. */
  private boolean sized;

  public StatusPanel(@NonNull Node base, @NonNull StatusPinSetting pin) {
    this.pin = pin;
    pinButton = AppButton.icon(FontAwesomeSolid.THUMBTACK, "Anpinnen", () -> pin.set(!pin.pinned().get())).compact();
    scrim.getStyleClass().add("slide-panel-scrim");
    scrim.setPickOnBounds(true);
    scrim.setVisible(false);
    scrim.setOnMousePressed(event -> {
      close();
      event.consume();
    });
    panel.setFitToWidth(true);
    panel.getStyleClass().add("slide-panel");
    panel.setPadding(new Insets(20));
    panel.setMinWidth(0);
    row = new HBox(base);
    HBox.setHgrow(base, Priority.ALWAYS);
    host = new StackPane(row, scrim);
    host.widthProperty().addListener((_, _, width) -> {
      if (!sized && width.doubleValue() > 0) {
        // Beim Öffnen des Charakters ist ein angepinntes Panel nur offen, wenn es andocken kann; schwebend zu
        // starten hieße, die Seite gleich mit der Abdeckung zuzudecken.
        sized = true;
        open = docks(pin.pinned().get(), width.doubleValue());
        Platform.runLater(this::layout);
      } else if (open && docked != docks(pin.pinned().get(), width.doubleValue())) {
        // nicht mitten im Layout-Durchlauf umhängen
        Platform.runLater(this::layout);
      }
    });
    pin.pinned().addListener(new WeakInvalidationListener(pinListener));
    updatePinButton();
    layout();
  }

  /** Ob ein offenes Panel bei dieser Breite des Bogens andockt statt zu schweben. */
  static boolean docks(boolean pinned, double hostWidth) {
    return pinned && hostWidth >= DOCK_MIN_HOST_WIDTH;
  }

  /** Breite des Panels: fest, aber nie breiter als der Bogen. */
  static double width(double hostWidth) {
    return Math.min(WIDTH, hostWidth);
  }

  /** Charakterbogen samt Panel, so wie er ins Hauptfenster gehört. */
  public @NonNull Node node() {
    return host;
  }

  /** Pin und Schließen für den Kopf des Inhalts; dieselben Knöpfe bei jedem Neuaufbau. */
  public @NonNull HBox headerActions() {
    HBox actions = new HBox(4, pinButton, closeButton);
    actions.setAlignment(Pos.TOP_RIGHT);
    return actions;
  }

  /** Ersetzt den Inhalt; die Bildlaufposition bleibt. */
  public void setContent(@NonNull Node content) {
    double scrollPosition = panel.getVvalue();
    panel.setContent(content);
    Platform.runLater(() -> panel.setVvalue(scrollPosition));
  }

  public boolean isOpen() {
    return open;
  }

  /** Öffnet bzw. schließt das Panel (Status-Knopf). */
  public void toggle() {
    if (open) {
      close();
    } else {
      open = true;
      layout();
      if (!docked) {
        slide.stop();
        slide.setOnFinished(null);
        panel.setTranslateX(panel.getPrefWidth());
        slide.setToX(0);
        slide.playFromStart();
      }
    }
  }

  /** Schließt das Panel; ein schwebendes gleitet hinaus, die Abdeckung bleibt bis zum Ende. */
  public void close() {
    if (!open) {
      return;
    }
    open = false;
    if (docked) {
      layout();
      return;
    }
    slide.stop();
    slide.setToX(panel.getPrefWidth());
    slide.setOnFinished(_ -> layout());
    slide.playFromStart();
  }

  /** Schließt ein schwebendes Panel, z.B. vor dem Sprung zu einer Seite; ein angedocktes bleibt stehen. */
  public void closeIfFloating() {
    if (open && !docked) {
      close();
    }
  }

  private void onPinChanged() {
    updatePinButton();
    // in anderen Dokumenten öffnet der Pin das Panel nur, wenn es dort andocken kann
    if (docks(pin.pinned().get(), host.getWidth())) {
      open = true;
    }
    layout();
  }

  private void updatePinButton() {
    boolean pinned = pin.pinned().get();
    pinButton.setKind(pinned ? ButtonKind.SECONDARY : ButtonKind.ICON);
    pinButton.setHint(pinned ? "Lösen: Status schwebt über der Seite" : "Anpinnen: Status fest neben der Seite");
  }

  /** Setzt das Panel je nach Zustand neben die Seite, über die Seite oder nimmt es heraus. */
  private void layout() {
    boolean hadFocus = containsFocus();
    slide.stop();
    panel.setTranslateX(0);
    row.getChildren().remove(panel);
    host.getChildren().remove(panel);
    docked = open && docks(pin.pinned().get(), host.getWidth());
    scrim.setVisible(open && !docked);
    if (!open) {
      if (hadFocus) {
        host.requestFocus();
      }
      return;
    }
    double width = width(host.getWidth() > 0 ? host.getWidth() : WIDTH);
    panel.setPrefWidth(width);
    panel.setMaxWidth(width);
    panel.setMinWidth(width);
    if (docked) {
      panel.setEffect(null);
      row.getChildren().add(panel);
    } else {
      panel.setEffect(new DropShadow(SHADOW_RADIUS, Color.gray(0, SHADOW_OPACITY)));
      host.getChildren().add(panel);
      StackPane.setAlignment(panel, Pos.CENTER_RIGHT);
    }
    // Umhängen nimmt dem Panel den Fokus; er geht an den Bogen statt ins Leere
    if (hadFocus) {
      host.requestFocus();
    }
  }

  @SuppressWarnings("ReferenceEquality") // gesucht ist genau dieser Knoten unter den Vorfahren des Fokus
  private boolean containsFocus() {
    Scene scene = host.getScene();
    for (Node node = scene == null ? null : scene.getFocusOwner(); node != null; node = node.getParent()) {
      if (node == panel) {
        return true;
      }
    }
    return false;
  }
}
