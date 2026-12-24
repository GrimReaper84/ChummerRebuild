package de.shalorian.chummer.view.component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Liste links, Einzelheiten des gewählten Eintrags rechts (ADR-035). Die Liste ist nach Abschnitten gruppiert, jeder
 * Abschnitt lässt sich zuklappen; je Eintrag stehen der Name und rechts ein kurzer Wert (z.B. der Entzug eines
 * Zaubers). Ist die Fläche schmaler als {@value #STACK_WIDTH} px, stehen Liste und Einzelheiten untereinander.
 *
 * <pre>{@code
 * MasterDetail<SpellData> spells = new MasterDetail<>(SpellData::name, SpellData::dv, this::detail)
 *     .withEmptyState(new EmptyState("Noch keine Zauber", "Gelernte Zauber erscheinen hier.", null));
 * spells.showSections(List.of(new GridSection<>("Kampf", combatSpells)));
 * spells.setFilter(spell -> "Kampf".equals(spell.category()));
 * }</pre>
 *
 * <p>Mit {@link #withSubLines} stehen unter dem Namen kleine, gedämpfte Zeilen mit „↳“, z.B. das Zubehör einer Waffe;
 * sie gehören zum Eintrag und lassen sich nicht einzeln wählen.
 *
 * <p>Die Auswahl bleibt bei {@link #showSections}, solange der Eintrag noch da und sichtbar ist, sonst springt sie auf
 * den ersten sichtbaren ({@link MasterDetailSelection}). Bedienung mit der Maus oder mit Pfeil hoch/runter in der
 * Liste.
 *
 * @param <T> Typ der Einträge
 */
public class MasterDetail<T> extends Pane {

  /** Breite, unter der Liste und Einzelheiten untereinander stehen (Vorlage: ab mittlerer Breite nebeneinander). */
  static final double STACK_WIDTH = 640;
  private static final double LIST_WIDTH = 260;
  private static final @NonNull PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
  private static final @NonNull PseudoClass STACKED = PseudoClass.getPseudoClass("stacked");

  private final @NonNull Function<T, String> name;
  private final @NonNull Function<T, String> trailing;
  private final @NonNull Function<T, Node> details;
  private final @NonNull VBox list = new VBox();
  private final @NonNull VBox detailPane = new VBox();
  private final @NonNull AppText noMatch = AppText.small("Kein Eintrag passt zum Filter.");
  private final @NonNull ReadOnlyObjectWrapper<@Nullable T> selected = new ReadOnlyObjectWrapper<>();
  /** Zugeklappte Abschnitte nach Titel; bleiben bei {@link #showSections}. */
  private final @NonNull Set<String> collapsed = new HashSet<>();
  private final @NonNull List<MasterDetailGroup<T>> groups = new ArrayList<>();
  private @NonNull List<GridSection<T>> sections = List.of();
  private @NonNull Predicate<T> filter = _ -> true;
  private @Nullable EmptyState emptyState;
  private @NonNull Function<T, List<String>> subLines = _ -> List.of();

  /**
   * @param name     Name in der Liste
   * @param trailing kurzer Wert rechts in der Zeile, leer für keinen
   * @param details  baut die Einzelheiten des gewählten Eintrags
   */
  public MasterDetail(@NonNull Function<T, String> name, @NonNull Function<T, String> trailing,
      @NonNull Function<T, Node> details) {
    this.name = name;
    this.trailing = trailing;
    this.details = details;
    getStyleClass().add("app-master-detail");
    list.getStyleClass().add("app-master-detail-list");
    detailPane.getStyleClass().add("app-master-detail-pane");
    list.setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.UP || event.getCode() == KeyCode.DOWN) {
        select(MasterDetailSelection.neighbour(selected.get(), visibleRows(true),
            event.getCode() == KeyCode.UP ? -1 : 1));
        event.consume();
      }
    });
    selected.addListener((_, _, _) -> showSelection());
    showSections(List.of());
  }

  /** Was ohne Einträge statt Liste und Einzelheiten erscheint. */
  public @NonNull MasterDetail<T> withEmptyState(@NonNull EmptyState state) {
    emptyState = state;
    showSections(sections);
    return this;
  }

  /** Zeilen unter dem Namen eines Eintrags, z.B. sein Zubehör; leer für keine. */
  public @NonNull MasterDetail<T> withSubLines(@NonNull Function<T, List<String>> lines) {
    subLines = lines;
    showSections(sections);
    return this;
  }

  /** Ersetzt alle Einträge; ein Abschnitt ohne sichtbaren Eintrag verschwindet. */
  public final void showSections(@NonNull List<GridSection<T>> newSections) {
    sections = List.copyOf(newSections);
    groups.clear();
    list.getChildren().clear();
    boolean empty = sections.stream().allMatch(section -> section.rows().isEmpty());
    if (empty && emptyState != null) {
      getChildren().setAll(emptyState);
      selected.set(null);
      return;
    }
    for (GridSection<T> section : sections) {
      groups.add(addGroup(section));
    }
    list.getChildren().add(noMatch);
    getChildren().setAll(list, detailPane);
    applyFilter();
  }

  /** Blendet Einträge aus, z.B. nach einer Kategorie; gilt auch für später gezeigte. */
  public void setFilter(@NonNull Predicate<T> newFilter) {
    filter = newFilter;
    applyFilter();
  }

  /**
   * Wählt {@code row} und klappt ihren Abschnitt auf; blendet der Filter sie aus, bleibt die Auswahl, wie sie ist.
   * {@code null} hebt die Auswahl auf.
   */
  public void select(@Nullable T row) {
    if (row != null && !visibleRows(false).contains(row)) {
      return;
    }
    if (row != null) {
      groups.stream().filter(group -> group.items().stream().anyMatch(item -> item.row().equals(row)))
          .findFirst()
          .filter(group -> collapsed.remove(group.title()))
          .ifPresent(_ -> showSections(sections));
    }
    selected.set(row);
    // gleiche Auswahl, aber neue Knoten nach showSections: Markierung trotzdem setzen
    markSelection();
  }

  public @Nullable T getSelected() {
    return selected.get();
  }

  public @NonNull ReadOnlyObjectProperty<@Nullable T> selectedProperty() {
    return selected.getReadOnlyProperty();
  }

  private @NonNull MasterDetailGroup<T> addGroup(@NonNull GridSection<T> section) {
    List<MasterDetailItem<T>> items = new ArrayList<>();
    HBox header = null;
    if (!section.title().isEmpty()) {
      header = groupHeader(section.title(), section.rows().size());
      list.getChildren().add(header);
    }
    for (T row : section.rows()) {
      MasterDetailItem<T> item = new MasterDetailItem<>(row, itemNode(row));
      items.add(item);
      list.getChildren().add(item.node());
    }
    return new MasterDetailGroup<>(section.title(), header, items);
  }

  private @NonNull HBox groupHeader(@NonNull String title, int count) {
    boolean open = !collapsed.contains(title);
    FontIcon chevron = new FontIcon(open ? FontAwesomeSolid.CHEVRON_DOWN : FontAwesomeSolid.CHEVRON_RIGHT);
    AppText label = AppText.overline(title);
    Region gap = new Region();
    HBox.setHgrow(gap, Priority.ALWAYS);
    HBox header = new HBox(8, chevron, label, gap, AppText.numberSmall(String.valueOf(count)));
    header.getStyleClass().add("app-master-detail-group");
    header.setAlignment(Pos.CENTER_LEFT);
    header.setFocusTraversable(true);
    header.setAccessibleRole(AccessibleRole.BUTTON);
    header.setAccessibleText(title + (open ? " zuklappen" : " aufklappen"));
    Runnable toggle = () -> {
      if (!collapsed.remove(title)) {
        collapsed.add(title);
      }
      showSections(sections);
    };
    header.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
      if (event.getButton() == MouseButton.PRIMARY) {
        toggle.run();
        event.consume();
      }
    });
    header.setOnKeyPressed(event -> {
      if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
        toggle.run();
        event.consume();
      }
    });
    return header;
  }

  private @NonNull HBox itemNode(@NonNull T row) {
    AppText label = AppText.body(name.apply(row));
    label.setWrapText(true);
    label.setMinWidth(0);
    label.setMaxWidth(Double.MAX_VALUE);
    VBox text = new VBox(2, label);
    for (String line : subLines.apply(row)) {
      AppText sub = AppText.small("↳\u00A0" + line);
      sub.setWrapText(true);
      sub.setMinWidth(0);
      text.getChildren().add(sub);
    }
    text.setMinWidth(0);
    text.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(text, Priority.ALWAYS);
    HBox item = new HBox(8, text);
    String value = trailing.apply(row);
    if (!value.isEmpty()) {
      AppText number = AppText.numberSmall(value);
      number.setMinWidth(Region.USE_PREF_SIZE);
      item.getChildren().add(number);
    }
    item.getStyleClass().add("app-master-detail-item");
    // mit Unterzeilen steht der Wert rechts auf der Höhe des Namens
    item.setAlignment(text.getChildren().size() > 1 ? Pos.BASELINE_LEFT : Pos.CENTER_LEFT);
    item.setAccessibleRole(AccessibleRole.LIST_ITEM);
    item.setAccessibleText(name.apply(row));
    // beim Drücken statt beim Klick und verbraucht: sonst ziehen Register (TabPane) und Scroll-Bereich den Fokus an
    // sich, und die Fokusmarkierung der Liste verschwindet bis zum Loslassen
    item.addEventHandler(MouseEvent.MOUSE_PRESSED, event -> {
      if (event.getButton() == MouseButton.PRIMARY) {
        select(row);
        list.requestFocus();
        event.consume();
      }
    });
    return item;
  }

  private void applyFilter() {
    boolean any = false;
    for (MasterDetailGroup<T> group : groups) {
      boolean open = !collapsed.contains(group.title());
      boolean groupVisible = false;
      for (MasterDetailItem<T> item : group.items()) {
        boolean matches = filter.test(item.row());
        groupVisible |= matches;
        show(item.node(), matches && open);
      }
      if (group.header() != null) {
        show(group.header(), groupVisible);
      }
      any |= groupVisible;
    }
    show(noMatch, !any);
    list.setFocusTraversable(any);
    // die bisherige Auswahl bleibt auch in einem zugeklappten Abschnitt; neu gewählt wird nur unter den offenen
    List<T> open = visibleRows(true);
    T next = visibleRows(false).contains(selected.get()) ? selected.get()
        : MasterDetailSelection.resolve(null, open.isEmpty() ? visibleRows(false) : open);
    boolean same = Objects.equals(next, selected.get());
    selected.set(next);
    if (same) {
      // ohne Wechsel meldet die Eigenschaft nichts; neue Knoten nach showSections brauchen Markierung und Inhalt
      showSelection();
    }
  }

  /** Einträge, die der Filter zeigt; mit {@code openOnly} nur die in aufgeklappten Abschnitten. */
  private @NonNull List<T> visibleRows(boolean openOnly) {
    List<T> visible = new ArrayList<>();
    for (MasterDetailGroup<T> group : groups) {
      if (openOnly && collapsed.contains(group.title())) {
        continue;
      }
      for (MasterDetailItem<T> item : group.items()) {
        if (filter.test(item.row())) {
          visible.add(item.row());
        }
      }
    }
    return visible;
  }

  private void markSelection() {
    T current = selected.get();
    for (MasterDetailGroup<T> group : groups) {
      for (MasterDetailItem<T> item : group.items()) {
        item.node().pseudoClassStateChanged(SELECTED, item.row().equals(current));
      }
    }
  }

  private void showSelection() {
    markSelection();
    T current = selected.get();
    detailPane.getChildren().setAll(current == null ? AppText.small("Kein Eintrag gewählt.") : details.apply(current));
  }

  private static void show(@NonNull Node node, boolean shown) {
    node.setVisible(shown);
    node.setManaged(shown);
  }

  /** Die Höhe hängt von der Breite ab, weil sie über nebeneinander oder untereinander entscheidet. */
  @Override
  public @NonNull Orientation getContentBias() {
    return Orientation.HORIZONTAL;
  }

  @Override
  protected double computeMinWidth(double height) {
    return horizontalInsets();
  }

  @Override
  protected double computePrefWidth(double height) {
    return horizontalInsets() + STACK_WIDTH;
  }

  @Override
  protected double computeMinHeight(double width) {
    return computePrefHeight(width);
  }

  @Override
  protected double computePrefHeight(double width) {
    double inner = (width < 0 ? STACK_WIDTH : width) - horizontalInsets();
    return getInsets().getTop() + arrange(inner, false) + getInsets().getBottom();
  }

  @Override
  protected void layoutChildren() {
    arrange(getWidth() - horizontalInsets(), true);
  }

  /** Ordnet Liste und Einzelheiten für die Breite {@code inner} an und liefert die Gesamthöhe. */
  private double arrange(double inner, boolean place) {
    Insets insets = getInsets();
    if (getChildren().size() == 1) {
      Node only = getChildren().getFirst();
      double height = snapSizeY(only.prefHeight(inner));
      if (place) {
        only.resizeRelocate(insets.getLeft(), insets.getTop(), inner, height);
      }
      return height;
    }
    boolean stacked = inner < STACK_WIDTH;
    list.pseudoClassStateChanged(STACKED, stacked);
    if (stacked) {
      double listHeight = snapSizeY(list.prefHeight(inner));
      double detailHeight = snapSizeY(detailPane.prefHeight(inner));
      if (place) {
        list.resizeRelocate(insets.getLeft(), insets.getTop(), inner, listHeight);
        detailPane.resizeRelocate(insets.getLeft(), insets.getTop() + listHeight, inner, detailHeight);
      }
      return listHeight + detailHeight;
    }
    double detailWidth = Math.max(0, inner - LIST_WIDTH);
    double height = snapSizeY(Math.max(list.prefHeight(LIST_WIDTH), detailPane.prefHeight(detailWidth)));
    if (place) {
      list.resizeRelocate(insets.getLeft(), insets.getTop(), LIST_WIDTH, height);
      detailPane.resizeRelocate(insets.getLeft() + LIST_WIDTH, insets.getTop(), detailWidth, height);
    }
    return height;
  }

  private double horizontalInsets() {
    return getInsets().getLeft() + getInsets().getRight();
  }
}
