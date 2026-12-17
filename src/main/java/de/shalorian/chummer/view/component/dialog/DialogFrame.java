package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.ProblemDisplay;
import de.shalorian.chummer.view.component.Tone;
import javafx.beans.DefaultProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Aufbau jedes Dialogs: Kopf mit Icon, Oberzeile, Titel und Untertitel, dann der Inhalt, unten links ein Zustandstext
 * und rechts die Knöpfe. Der Aufrufer füllt nur die Teile; leere entfallen.
 *
 * <pre>{@code
 * <DialogFrame title="Connection bearbeiten" iconLiteral="fas-user" size="M">
 *   <FormField label="Name"><TextField fx:id="nameField"/></FormField>
 *   <actions>
 *     <AppButton text="Abbrechen" onAction="#onCancel"/>
 *     <AppButton kind="PRIMARY" text="Übernehmen" defaultButton="true" onAction="#onOk"/>
 *   </actions>
 * </DialogFrame>
 * }</pre>
 *
 * <p>Ein Schließen-Kreuz gibt es nicht, weil die Titelleiste des Fensters eines hat.
 */
@DefaultProperty("content")
public class DialogFrame extends VBox implements ProblemDisplay {

  private final @NonNull StackPane iconBox = new StackPane();
  private final @NonNull VBox titles = new VBox();
  private final @NonNull VBox content = new VBox();
  private final @NonNull AppText status = AppText.small("");
  private final @NonNull AppText problemText = AppText.small("").withTone(Tone.WARNING);
  private final @NonNull HBox actions = new HBox();
  private @NonNull String overline = "";
  private @NonNull String title = "";
  private @NonNull String subtitle = "";
  private @NonNull Tone tone = Tone.ACCENT;
  private @NonNull DialogSize size = DialogSize.M;

  public DialogFrame() {
    getStyleClass().add("app-dialog");
    iconBox.getStyleClass().add("app-dialog-icon");
    iconBox.setVisible(false);
    iconBox.managedProperty().bind(iconBox.visibleProperty());
    titles.getStyleClass().add("app-dialog-titles");
    HBox.setHgrow(titles, Priority.ALWAYS);
    HBox header = new HBox(iconBox, titles);
    header.getStyleClass().add("app-dialog-header");
    header.setAlignment(Pos.CENTER_LEFT);
    content.getStyleClass().add("app-dialog-content");
    VBox.setVgrow(content, Priority.ALWAYS);
    // Ein Sperrgrund ersetzt den Zustandstext, solange er gilt
    problemText.setVisible(false);
    status.visibleProperty().bind(problemText.visibleProperty().not());
    for (AppText text : new AppText[] {status, problemText}) {
      text.managedProperty().bind(text.visibleProperty());
      text.setMaxWidth(Double.MAX_VALUE);
      HBox.setHgrow(text, Priority.ALWAYS);
    }
    actions.getStyleClass().add("app-dialog-actions");
    actions.setAlignment(Pos.CENTER_RIGHT);
    actions.setMinWidth(USE_PREF_SIZE);
    HBox footer = new HBox(status, problemText, actions);
    footer.getStyleClass().add("app-dialog-footer");
    footer.setAlignment(Pos.CENTER_LEFT);
    getChildren().addAll(header, content, footer);
    setSize(DialogSize.M);
    setTone(Tone.ACCENT);
  }

  public @NonNull ObservableList<Node> getContent() {
    return content.getChildren();
  }

  /** Knöpfe rechts unten: erst Abbrechen, zuletzt die Hauptaktion. */
  public @NonNull ObservableList<Node> getActions() {
    return actions.getChildren();
  }

  public @NonNull DialogSize getSize() {
    return size;
  }

  public final void setSize(@NonNull DialogSize newSize) {
    size = newSize;
    setPrefWidth(newSize.getWidth());
  }

  public @NonNull String getTitle() {
    return title;
  }

  public void setTitle(@NonNull String title) {
    this.title = title;
    rebuildTitles();
  }

  public @NonNull String getOverline() {
    return overline;
  }

  /** Kleine Zeile über dem Titel, z.B. der betroffene Gegenstand. */
  public void setOverline(@NonNull String overline) {
    this.overline = overline;
    rebuildTitles();
  }

  public @NonNull String getSubtitle() {
    return subtitle;
  }

  public void setSubtitle(@NonNull String subtitle) {
    this.subtitle = subtitle;
    rebuildTitles();
  }

  public @NonNull String getStatus() {
    return status.getText();
  }

  /** Zustand unten links, z.B. „2 von 3 gewählt“. */
  public void setStatus(@NonNull String text) {
    status.setText(text);
  }

  @Override
  public void showProblem(@Nullable String problem) {
    problemText.setText(problem == null ? "" : problem);
    problemText.setVisible(problem != null);
  }

  public @NonNull Tone getTone() {
    return tone;
  }

  /** Bedeutung des Dialogs; färbt Icon und Oberzeile. */
  public final void setTone(@NonNull Tone newTone) {
    tone = newTone;
    iconBox.getStyleClass().setAll("app-dialog-icon", switch (newTone) {
      case NEUTRAL, ACCENT -> "app-dialog-icon-accent";
      case WARNING -> "app-dialog-icon-warning";
      case ERROR -> "app-dialog-icon-error";
    });
    rebuildTitles();
  }

  public void setIcon(@NonNull Ikon icon) {
    setIconNode(new FontIcon(icon));
  }

  /** Icon für FXML als Ikonli-Kürzel, z.B. {@code fas-user}. */
  public void setIconLiteral(@NonNull String literal) {
    setIconNode(new FontIcon(literal));
  }

  public @Nullable String getIconLiteral() {
    return !iconBox.getChildren().isEmpty() && iconBox.getChildren().getFirst() instanceof FontIcon icon
        ? icon.getIconLiteral() : null;
  }

  private void setIconNode(@NonNull FontIcon icon) {
    iconBox.getChildren().setAll(icon);
    iconBox.setVisible(true);
  }

  private void rebuildTitles() {
    titles.getChildren().clear();
    if (!overline.isEmpty()) {
      titles.getChildren().add(AppText.overline(overline).withTone(tone));
    }
    AppText heading = AppText.section(title);
    heading.setWrapText(true);
    titles.getChildren().add(heading);
    if (!subtitle.isEmpty()) {
      titles.getChildren().add(AppText.small(subtitle));
    }
  }
}
