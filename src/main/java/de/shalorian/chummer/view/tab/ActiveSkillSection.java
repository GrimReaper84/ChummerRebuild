package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.model.character.skill.SkillCategory;
import de.shalorian.chummer.view.ViewPreferences;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.ButtonKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.GridSection;
import de.shalorian.chummer.view.component.SearchField;
import de.shalorian.chummer.view.component.SegmentedControl;
import de.shalorian.chummer.view.grid.SkillSortMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javafx.geometry.HPos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Subtab „Aktive Fertigkeiten &amp; Gruppen“ (ADR-084): feste Werkzeugleiste mit Suche, Sortierung und „Nur gelernte“,
 * darunter eine Tabelle. Sortierung, Schalter (je Modus) und zugeklappte Gruppen merkt sich das Programm für alle
 * Charaktere.
 */
final class ActiveSkillSection {

  private static final String PREF_SORT_ALPHABETICAL = "display.skillsAlphabetical";
  private static final String PREF_COLLAPSED_GROUPS = "display.skillGroupsCollapsed";
  private static final String PREF_LEARNED_ONLY_CREATION = "display.skillsLearnedOnlyCreation";
  private static final String PREF_LEARNED_ONLY_CAREER = "display.skillsLearnedOnlyCareer";
  private static final int GAP = 16;
  /** Breit genug für den Hinweistext. */
  private static final int SEARCH_COLUMNS = 17;

  private final @NonNull ScrollPane scroll;
  private final @NonNull VBox container;
  private final @NonNull CharacterTabHost host;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull SearchField search = new SearchField("Fertigkeit oder Attribut suchen…");
  private final @NonNull SegmentedControl<SkillSortMode> sort =
      new SegmentedControl<>(List.of(SkillSortMode.values()), SkillSortMode::getDisplayName);
  private final @NonNull CheckBox learnedOnly = new CheckBox("Nur gelernte (Wert > 0)");
  private final @NonNull Set<String> collapsedGroups = new HashSet<>();
  private final @NonNull List<Runnable> refreshers = new ArrayList<>();
  private @NonNull DataGrid<SkillRow> grid = new DataGrid<>(List.of());
  private @Nullable Character character;

  ActiveSkillSection(@NonNull FlowPane toolbar, @NonNull ScrollPane scroll, @NonNull VBox container,
      @NonNull CharacterTabHost host, @NonNull IncrementWiring wiring) {
    this.scroll = scroll;
    this.container = container;
    this.host = host;
    this.wiring = wiring;
    ViewPreferences preferences = ViewPreferences.user();
    collapsedGroups.addAll(preferences.getStringSet(PREF_COLLAPSED_GROUPS));
    sort.select(preferences.getBoolean(PREF_SORT_ALPHABETICAL, true) ? SkillSortMode.ALPHABETICAL
        : SkillSortMode.CATEGORY);
    sort.valueProperty().addListener((_, _, mode) -> onSortChanged(mode));
    learnedOnly.setOnAction(_ -> onLearnedOnlyChanged());
    search.textProperty().addListener((_, _, _) -> applyFilter());
    search.setPrefColumnCount(SEARCH_COLUMNS);
    toolbar.getChildren().setAll(search, sort, learnedOnly, AppButton.add("Exotische Fertigkeit", this::addExotic));
    container.setSpacing(GAP);
  }

  void setCharacter(@NonNull Character character) {
    this.character = character;
    scroll.setVvalue(0);
  }

  /** Bewertet alle Zeilen neu. Der Filter bleibt stehen, damit eine auf 0 gesenkte Zeile nicht unter der Maus verschwindet. */
  void refresh() {
    refreshers.forEach(Runnable::run);
  }

  void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    refreshers.clear();
    learnedOnly.setSelected(ViewPreferences.user().getBoolean(learnedOnlyKey(ch), ch.isCreated()));
    SkillsoftCard softs = new SkillsoftCard(ch);
    refreshers.add(softs::refresh);
    grid = new DataGrid<>(columns(ch));
    SkillRows rows = new SkillRows(ch, wiring, refreshers, new SkillActions(ch, host, this::build));
    grid.showSections(sort.getValue() == SkillSortMode.CATEGORY ? byCategory(ch, rows) : alphabetical(ch, rows));
    applyFilter();
    container.getChildren().setAll(softs, grid);
  }

  /** Alle Spalten wachsen, damit im breiten Fenster keine Lücke zwischen Name und Wert entsteht. */
  private @NonNull List<GridColumn<SkillRow>> columns(@NonNull Character ch) {
    List<GridColumn<SkillRow>> columns = new ArrayList<>(List.of(
        GridColumn.node("Fertigkeit", SkillRow::name).growing(),
        GridColumn.node("Wert", SkillRow::value).growing(),
        new GridColumn<>("Pool", SkillRow::pool, HPos.CENTER, true),
        GridColumn.node("Spez.", SkillRow::specialization).growing()));
    if (wiring.isCostColumnShown()) {
      columns.add(new GridColumn<>(ch.isCreated() || ch.isKarmaCreation() ? "Karma" : "BP", SkillRow::cost,
          HPos.RIGHT, true));
    }
    return columns;
  }

  /** Ein Abschnitt je Kategorie; Gruppenmitglieder stehen eingerückt unter ihrer Gruppe. */
  private @NonNull List<GridSection<SkillRow>> byCategory(@NonNull Character ch, @NonNull SkillRows rows) {
    Map<SkillCategory, Map<String, List<Skill>>> grouped = new LinkedHashMap<>();
    for (SkillCategory category : SkillCategory.values()) {
      grouped.put(category, new LinkedHashMap<>());
    }
    for (Skill skill : ch.getSkills()) {
      String group = skill.getGroupName() == null ? "" : skill.getGroupName();
      Objects.requireNonNull(grouped.get(skill.getCategory())).computeIfAbsent(group, _ -> new ArrayList<>()).add(skill);
    }
    List<GridSection<SkillRow>> sections = new ArrayList<>();
    grouped.forEach((category, groups) -> {
      List<SkillRow> sectionRows = new ArrayList<>();
      groups.forEach((group, members) -> {
        if (!group.isEmpty()) {
          sectionRows.add(rows.group(group, members, collapseButton(group)));
        }
        members.forEach(skill -> sectionRows.add(rows.skill(skill, group.isEmpty() ? null : group)));
      });
      if (!sectionRows.isEmpty()) {
        sections.add(new GridSection<>(category.getDisplayName(), sectionRows));
      }
    });
    return sections;
  }

  /** Oben die noch gekoppelten Gruppen, weil ihre Mitglieder darunter gesperrt sind; dann alle Fertigkeiten. */
  private @NonNull List<GridSection<SkillRow>> alphabetical(@NonNull Character ch, @NonNull SkillRows rows) {
    List<SkillRow> groups = ch.getCoupledGroupNames().stream()
        .map(group -> rows.group(group,
            ch.getSkills().stream().filter(skill -> group.equals(skill.getGroupName())).toList(), null))
        .toList();
    List<SkillRow> skills = ch.getSkills().stream().sorted(Comparator.comparing(Skill::getName))
        .map(skill -> rows.skill(skill, null)).toList();
    return List.of(new GridSection<>("Fertigkeitsgruppen", groups), new GridSection<>("Fertigkeiten", skills));
  }

  private @NonNull AppButton collapseButton(@NonNull String group) {
    AppButton button = new AppButton();
    button.setKind(ButtonKind.ICON);
    button.setCompact(true);
    Runnable show = () -> {
      boolean collapsed = collapsedGroups.contains(group);
      button.withIcon(collapsed ? FontAwesomeSolid.CHEVRON_RIGHT : FontAwesomeSolid.CHEVRON_DOWN)
          .withHint(collapsed ? "Mitglieder einblenden" : "Mitglieder ausblenden");
    };
    button.setOnAction(_ -> {
      if (!collapsedGroups.remove(group)) {
        collapsedGroups.add(group);
      }
      ViewPreferences.user().putStringSet(PREF_COLLAPSED_GROUPS, collapsedGroups);
      show.run();
      applyFilter();
    });
    show.run();
    return button;
  }

  private void applyFilter() {
    SkillRowFilter filter = new SkillRowFilter(search.getText(), learnedOnly.isSelected(), collapsedGroups);
    grid.setFilter(row -> filter.shows(row.searchText(), row.parentGroup(), row.learned().getAsBoolean()));
  }

  private void onSortChanged(@Nullable SkillSortMode mode) {
    ViewPreferences.user().putBoolean(PREF_SORT_ALPHABETICAL, mode == SkillSortMode.ALPHABETICAL);
    build();
    scroll.setVvalue(0);
  }

  private void onLearnedOnlyChanged() {
    if (character != null) {
      ViewPreferences.user().putBoolean(learnedOnlyKey(character), learnedOnly.isSelected());
    }
    applyFilter();
  }

  private static @NonNull String learnedOnlyKey(@NonNull Character ch) {
    return ch.isCreated() ? PREF_LEARNED_ONLY_CAREER : PREF_LEARNED_ONLY_CREATION;
  }

  private void addExotic() {
    if (character != null && new SkillActions(character, host, this::build).addExotic()) {
      showAllRows();
    }
  }

  /** Damit eine neue Zeile mit Wert 0 nicht sofort ausgeblendet ist; die gemerkte Wahl „Nur gelernte“ bleibt. */
  private void showAllRows() {
    search.clear();
    learnedOnly.setSelected(false);
    applyFilter();
  }
}
