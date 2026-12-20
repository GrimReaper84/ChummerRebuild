package de.shalorian.chummer.view.shell;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Seitenleiste des Charakterbogens und der Inhaltsbereich daneben: ein Knopf je {@link CharacterSection}, nach
 * {@link SectionGroup} gegliedert; ein Klick zeigt die Seite des Bereichs unter einem einheitlichen Seitentitel.
 * Bereiche, die für den Charakter nicht gelten (z.B. Magie ohne Gabe), sind ausgeblendet; hat eine Gruppe keinen
 * sichtbaren Eintrag, fehlt auch ihre Überschrift (ADR-092). Zwei Bereiche dürfen sich eine Seite teilen (Initiation
 * und Wandlung); sie hängt dann in der Hülle des gewählten Bereichs.
 */
public final class SectionNavigator {

  private static final String STYLE_SELECTED = "nav-item-selected";

  private final @NonNull StackPane content;
  /** Hülle je Bereich: Seitentitel, darunter beim Anzeigen die Seite aus {@link #pageContents}. */
  private final @NonNull Map<CharacterSection, VBox> pages = new EnumMap<>(CharacterSection.class);
  private final @NonNull Map<CharacterSection, Node> pageContents = new EnumMap<>(CharacterSection.class);
  private final @NonNull Map<SectionGroup, VBox> groups = new EnumMap<>(SectionGroup.class);
  private final @NonNull Map<CharacterSection, Button> buttons = new EnumMap<>(CharacterSection.class);
  private final @NonNull Map<CharacterSection, StackPane> holders = new EnumMap<>(CharacterSection.class);
  private final @NonNull ScrollPane scroll = new ScrollPane();
  private @NonNull CharacterSection selected = CharacterSection.DEFAULT;

  /**
   * @param content der Inhaltsbereich, in dem immer genau die Seite des gewählten Bereichs liegt
   * @param pages   die Seite je Bereich; ein Bereich ohne Seite bekommt keinen Knopf, zwei Bereiche dürfen dieselbe
   *                Seite nennen
   */
  public SectionNavigator(@NonNull StackPane content, @NonNull Map<CharacterSection, Node> pages) {
    this.content = content;
    pages.forEach((section, page) -> {
      pageContents.put(section, page);
      this.pages.put(section, withTitle(section, page));
    });
    VBox nav = new VBox(18);
    nav.getStyleClass().add("side-nav");
    for (SectionGroup group : SectionGroup.values()) {
      VBox box = new VBox(2);
      Label title = new Label(group.getTitle().toUpperCase(Locale.GERMAN));
      title.getStyleClass().add("nav-group");
      title.setMaxWidth(Double.MAX_VALUE);
      VBox.setMargin(title, new Insets(0, 0, 4, 0));
      box.getChildren().add(title);
      for (CharacterSection section : CharacterSection.of(group)) {
        if (this.pages.containsKey(section)) {
          box.getChildren().add(createButton(section));
        }
      }
      groups.put(group, box);
      nav.getChildren().add(box);
    }
    scroll.setContent(nav);
    scroll.setFitToWidth(true);
    scroll.setFitToHeight(true);
    scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    scroll.getStyleClass().add("side-nav-scroll");
    scroll.setMinWidth(200);
    scroll.setPrefWidth(220);
    showSelected();
  }

  /**
   * Hülle mit dem Bereichsnamen als Seitentitel; die Seite hängt {@link #showSelected} darunter, weil zwei Bereiche
   * dieselbe Seite nutzen können. Die Seite füllt den Rest der Höhe.
   */
  private @NonNull VBox withTitle(@NonNull CharacterSection section, @NonNull Node page) {
    Label title = new Label(section.getTitle());
    title.getStyleClass().add("page-title");
    title.setPadding(new Insets(20, 36, 4, 36));
    VBox.setVgrow(page, Priority.ALWAYS);
    VBox box = new VBox(title);
    box.getStyleClass().add("page");
    return box;
  }

  private @NonNull Node createButton(@NonNull CharacterSection section) {
    Button button = new Button(section.getTitle());
    button.getStyleClass().setAll("nav-item");
    button.setMaxWidth(Double.MAX_VALUE);
    button.setOnAction(_ -> select(section));
    StackPane holder = new StackPane(button);
    buttons.put(section, button);
    holders.put(section, holder);
    return holder;
  }

  /** Die Seitenleiste. */
  public @NonNull Node node() {
    return scroll;
  }

  public @NonNull CharacterSection getSelected() {
    return selected;
  }

  /** Zeigt den Bereich, sofern er einen Knopf hat und nutzbar ist. */
  public void select(@NonNull CharacterSection section) {
    if (!isAvailable(section)) {
      return;
    }
    selected = section;
    showSelected();
  }

  /** Ob der Bereich einen Knopf hat, der eingeblendet ist. */
  private boolean isAvailable(@NonNull CharacterSection section) {
    StackPane holder = holders.get(section);
    return holder != null && holder.isVisible();
  }

  /**
   * Blendet den Knopf eines Bereichs ein oder aus (Status nur bei statischer Anzeige, Magie & Resonanz nach den Gaben).
   * Eine Gruppe ohne sichtbaren Eintrag verliert auch ihre Überschrift; fällt der gewählte Bereich weg, wird {@link
   * CharacterSection#DEFAULT} gewählt.
   */
  public void setShown(@NonNull CharacterSection section, boolean shown) {
    StackPane holder = holders.get(section);
    if (holder == null) {
      return;
    }
    holder.setVisible(shown);
    holder.setManaged(shown);
    groups.forEach((group, box) -> {
      boolean any = CharacterSection.of(group).stream().anyMatch(this::isAvailable);
      box.setVisible(any);
      box.setManaged(any);
    });
    fallBackIfUnavailable();
  }

  private void fallBackIfUnavailable() {
    if (!isAvailable(selected)) {
      selected = CharacterSection.DEFAULT;
    }
    showSelected();
  }

  private void showSelected() {
    buttons.forEach((section, button) -> {
      button.getStyleClass().remove(STYLE_SELECTED);
      if (section == selected) {
        button.getStyleClass().add(STYLE_SELECTED);
      }
    });
    VBox page = pages.get(selected);
    Node pageContent = pageContents.get(selected);
    if (page == null || pageContent == null) {
      return;
    }
    if (!page.getChildren().contains(pageContent)) {
      page.getChildren().add(pageContent);
    }
    if (!content.getChildren().equals(List.of(page))) {
      content.getChildren().setAll(page);
    }
  }
}
