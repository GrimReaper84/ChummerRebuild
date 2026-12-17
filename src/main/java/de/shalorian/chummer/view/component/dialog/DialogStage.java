package de.shalorian.chummer.view.component.dialog;

import de.shalorian.chummer.App;
import java.util.Objects;
import java.util.Optional;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Fenster eines Dialogs: gehört zum Besitzerfenster, sperrt es, lädt {@code style.css} und schließt mit Escape. Enter
 * löst den Knopf mit {@code defaultButton} aus, auch wenn eine Liste den Fokus hat. Beim Öffnen steht der Fokus im
 * ersten Textfeld, sonst auf diesem Knopf. Für eigene Dialoge mit {@link DialogFrame} als Wurzel; für übliche
 * Rückfragen genügt {@link AppDialogs}.
 */
public class DialogStage extends Stage {

  public DialogStage(@Nullable Window owner, @NonNull String title, @NonNull Parent root) {
    setTitle(title);
    initOwner(owner);
    initModality(Modality.WINDOW_MODAL);
    setResizable(false);
    Scene scene = new Scene(root);
    scene.getStylesheets().add(Objects.requireNonNull(App.class.getResource("style.css")).toExternalForm());
    // Filter statt Handler: Listen verbrauchen Enter und Escape sonst selbst.
    scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
      if (event.getCode() == KeyCode.ESCAPE && !isPopupOpen(scene.getFocusOwner())) {
        event.consume();
        close();
      } else if (event.getCode() == KeyCode.ENTER && isList(scene.getFocusOwner())) {
        event.consume();
        defaultButton(root).ifPresent(Button::fire);
      }
    });
    setScene(scene);
    // Ohne das bekäme der erste Knopf den Fokus, meist „Abbrechen“, und Enter löste ihn statt der Hauptaktion aus.
    addEventHandler(WindowEvent.WINDOW_SHOWN, _ -> initialFocus(root).ifPresent(Node::requestFocus));
  }

  /** Eine offene Auswahlliste oder ein Kontextmenü schließt sich mit Escape zuerst selbst. */
  private static boolean isPopupOpen(@Nullable Node focusOwner) {
    return (focusOwner instanceof ComboBoxBase<?> box && box.isShowing())
        || Window.getWindows().stream().anyMatch(ContextMenu.class::isInstance);
  }

  private static boolean isList(@Nullable Node focusOwner) {
    return focusOwner instanceof ListView<?> || focusOwner instanceof TreeView<?>
        || focusOwner instanceof TableView<?>;
  }

  private static @NonNull Optional<? extends Node> initialFocus(@NonNull Parent root) {
    Optional<Node> field = root.lookupAll(".text-field").stream()
        .filter(node -> node.isFocusTraversable() && !node.isDisabled()).findFirst();
    return field.isPresent() ? field : defaultButton(root);
  }

  private static @NonNull Optional<Button> defaultButton(@NonNull Parent root) {
    return root.lookupAll(".button").stream().filter(Button.class::isInstance).map(Button.class::cast)
        .filter(Button::isDefaultButton).findFirst();
  }
}
