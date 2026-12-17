package de.shalorian.chummer.view.component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Umschalter zwischen wenigen Möglichkeiten, von denen immer genau eine gilt, z.B. eine Sortierung. Wechselt der Inhalt
 * einer ganzen Seite, ist {@link SubTabs} richtig; bei vielen Möglichkeiten eine Auswahlliste.
 *
 * <pre>{@code
 * SegmentedControl<SkillSortMode> sort = new SegmentedControl<>(List.of(SkillSortMode.values()), SkillSortMode::label);
 * sort.valueProperty().addListener((_, _, mode) -> rebuild(mode));
 * }</pre>
 *
 * @param <T> Typ der Möglichkeiten
 */
public class SegmentedControl<T> extends FlowPane {

  private static final @NonNull String STYLE_CHIPS = "app-segments-chips";

  private final @NonNull ToggleGroup group = new ToggleGroup();
  private final @NonNull List<T> options = new ArrayList<>();
  private final @NonNull ReadOnlyObjectWrapper<@Nullable T> value = new ReadOnlyObjectWrapper<>();

  /** Für FXML; die Möglichkeiten folgen mit {@link #setOptions}. */
  public SegmentedControl() {
    getStyleClass().add("app-segments");
    setMaxWidth(Region.USE_PREF_SIZE);
    group.selectedToggleProperty().addListener((_, _, toggle) -> {
      if (toggle instanceof SegmentButton button) {
        value.set(options.get(getChildren().indexOf(button)));
      }
    });
  }

  public SegmentedControl(@NonNull List<T> options, @NonNull Function<T, String> text) {
    this();
    setOptions(options, text);
  }

  /** Ersetzt alle Möglichkeiten und wählt die erste. */
  public final void setOptions(@NonNull List<T> newOptions, @NonNull Function<T, String> text) {
    if (newOptions.isEmpty()) {
      throw new IllegalArgumentException("Ein Umschalter braucht mindestens eine Möglichkeit");
    }
    group.getToggles().clear();
    options.clear();
    options.addAll(newOptions);
    getChildren().setAll(options.stream().map(option -> new SegmentButton(text.apply(option), group)).toList());
    select(options.getFirst());
  }

  public @NonNull SegmentedControl<T> withIcons(@NonNull Function<T, Ikon> icon) {
    for (int i = 0; i < options.size(); i++) {
      ((SegmentButton) getChildren().get(i)).setGraphic(new FontIcon(icon.apply(options.get(i))));
    }
    return this;
  }

  /** Einzelne abgerundete Felder, die umbrechen dürfen, z.B. für Kategorien über einer Liste. */
  public @NonNull SegmentedControl<T> asChips() {
    if (!getStyleClass().contains(STYLE_CHIPS)) {
      getStyleClass().add(STYLE_CHIPS);
    }
    return this;
  }

  /** Breite aller Felder in einer Zeile; umgebrochen wird erst, wenn der Platz dafür fehlt. */
  @Override
  protected double computePrefWidth(double height) {
    double fields = getManagedChildren().stream().mapToDouble(field -> snapSizeX(field.prefWidth(-1))).sum();
    return snappedLeftInset() + fields + getHgap() * Math.max(0, getManagedChildren().size() - 1)
        + snappedRightInset();
  }

  public void select(@NonNull T option) {
    int index = options.indexOf(option);
    if (index < 0) {
      throw new IllegalArgumentException("Unbekannte Möglichkeit: " + option);
    }
    ((SegmentButton) getChildren().get(index)).setSelected(true);
  }

  /** Die gewählte Möglichkeit; {@code null} nur vor {@link #setOptions}. */
  public @Nullable T getValue() {
    return value.get();
  }

  public @NonNull ReadOnlyObjectProperty<@Nullable T> valueProperty() {
    return value.getReadOnlyProperty();
  }
}
