package de.shalorian.chummer.view.component;

import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import org.jspecify.annotations.NonNull;

/**
 * Reiter innerhalb einer Seite, z.B. „Aktive Fertigkeiten“ und „Wissensfertigkeiten“. Ein normales {@code TabPane} ohne
 * Schließen und Verschieben, auch in FXML mit {@code <Tab>} nutzbar.
 */
public class SubTabs extends TabPane {

  public SubTabs() {
    getStyleClass().add("app-sub-tabs");
    setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
    setTabDragPolicy(TabDragPolicy.FIXED);
  }

  public @NonNull Tab addTab(@NonNull String title, @NonNull Node content) {
    Tab tab = new Tab(title, content);
    getTabs().add(tab);
    return tab;
  }
}
