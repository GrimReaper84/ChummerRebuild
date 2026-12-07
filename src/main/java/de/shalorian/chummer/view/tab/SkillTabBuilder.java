package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.grid.GridSupport.addHeaderRow;
import static de.shalorian.chummer.view.grid.GridSupport.addRowCells;
import static de.shalorian.chummer.view.grid.GridSupport.iconTextButton;
import static de.shalorian.chummer.view.grid.GridSupport.preventShrink;
import static de.shalorian.chummer.view.grid.GridSupport.useIcon;
import static de.shalorian.chummer.view.grid.GridSupport.withRightFiller;
import static de.shalorian.chummer.view.grid.StyleClasses.MIGPANE_HIDEMODE_3;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_ABBR;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_GRID;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_NAME;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_ATTR_VALUE;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_BTN_SECONDARY;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_DETAIL_HINT;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_SECTION_TITLE;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.SkillsoftStatus;
import de.shalorian.chummer.model.character.skill.ExoticSkills;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.model.character.skill.SkillCategory;
import de.shalorian.chummer.view.ViewPreferences;
import de.shalorian.chummer.view.dialog.DialogButtons;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.ExoticSkillAddDialogController;
import de.shalorian.chummer.view.grid.RowControls;
import de.shalorian.chummer.view.grid.RowModel;
import de.shalorian.chummer.view.grid.SkillSortMode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import net.miginfocom.layout.CC;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import org.tbee.javafx.scene.layout.MigPane;

/**
 * Fertigkeiten-Tab: aktive Fertigkeiten (nach Kategorie oder alphabetisch, Gruppen mit Auskoppeln) und
 * Wissensfertigkeiten samt Muttersprache, jeweils mit Spezialisierungen. BP- bzw. Karma-Kosten über
 * {@link IncrementWiring}. Links stehen die aktiven Fertigkeiten, rechts die Wissensfertigkeiten (Aufteilung über
 * {@code ContentWidthColumns}); die zugeklappten Fertigkeitsgruppen stehen in den {@link ViewPreferences} (ADR-072).
 */
public final class SkillTabBuilder {

  private static final String CELL_COL_0 = "cell 0 ";
  private static final String CELL_COL_1 = "cell 1 ";
  private static final String CELL_COL_2 = "cell 2 ";
  private static final String CELL_COL_3 = "cell 3 ";
  private static final String CELL_COL_4 = "cell 4 ";
  /** Spalte der Gruppen-BP: im Fertigkeiten-Grid unter der Spezialisierung (hinter der Pool-Spalte). */
  private static final int SKILL_GRID_GROUP_BP_COLUMN = 6;
  /** Spalte der Gruppen-BP im schmalen Gruppen-Grid des Alphabet-Modus. */
  private static final int GROUP_ONLY_BP_COLUMN = 5;
  /** Einrückung der Exotik-Instanzen unter ihrer Grundzeile, in Pixeln. */
  private static final int EXOTIC_INDENT = 16;

  private final @NonNull ScrollPane skillsScroll;
  private final @NonNull ScrollPane knowledgeScroll;
  private final @NonNull VBox skillsContainer;
  private final @NonNull ToggleGroup skillSortToggleGroup;
  private final @NonNull ToggleButton sortByAlphabetBtn;
  private final @NonNull ToggleButton sortByCategoryBtn;
  private final @NonNull CharacterTabHost host;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> skillRefreshers = new ArrayList<>();
  /** Preferences-Schlüssel der Sortierung; Standard ist alphabetisch (Nutzerentscheidung 2026-11-19). */
  private static final String PREF_SORT_ALPHABETICAL = "display.skillsAlphabetical";
  private static final String PREF_COLLAPSED_GROUPS = "display.skillGroupsCollapsed";

  private @NonNull SkillSortMode skillSortMode = SkillSortMode.ALPHABETICAL;
  private final @NonNull KnowledgeSkillSection knowledgeSection;
  /** Zugeklappte Fertigkeitsgruppen der Ansicht nach Kategorie, global für alle Charaktere; leer heißt alles aufgeklappt. */
  private final @NonNull Set<String> collapsedGroups = new HashSet<>();
  private @Nullable Character character;

  public SkillTabBuilder(@NonNull ScrollPane skillsScroll, @NonNull ScrollPane knowledgeScroll,
      @NonNull VBox skillsContainer,
      @NonNull VBox knowledgeSkillsContainer,
      @NonNull ToggleGroup skillSortToggleGroup, @NonNull ToggleButton sortByAlphabetBtn,
      @NonNull ToggleButton sortByCategoryBtn, @NonNull CharacterTabHost host,
      @NonNull IncrementWiring wiring) {
    this.skillsScroll = skillsScroll;
    this.knowledgeScroll = knowledgeScroll;
    this.skillsContainer = skillsContainer;
    this.skillSortToggleGroup = skillSortToggleGroup;
    this.sortByAlphabetBtn = sortByAlphabetBtn;
    this.sortByCategoryBtn = sortByCategoryBtn;
    this.host = host;
    this.wiring = wiring;
    this.knowledgeSection = new KnowledgeSkillSection(knowledgeSkillsContainer, host, wiring);
    boolean alphabetical = ViewPreferences.user().getBoolean(PREF_SORT_ALPHABETICAL, true);
    skillSortMode = alphabetical ? SkillSortMode.ALPHABETICAL : SkillSortMode.CATEGORY;
    skillSortToggleGroup.selectToggle(alphabetical ? sortByAlphabetBtn : sortByCategoryBtn);
    skillSortToggleGroup.selectedToggleProperty()
        .addListener((_, old, newVal) -> onSortToggled(old, newVal));
    collapsedGroups.addAll(ViewPreferences.user().getStringSet(PREF_COLLAPSED_GROUPS));
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
    knowledgeSection.setCharacter(character);
  }

  /** Bewertet die +/−-Zeilen dieses Tabs neu (Restpunkte, Karma, Caps). */
  public void refresh() {
    skillRefreshers.forEach(Runnable::run);
    knowledgeSection.refresh();
    relayoutColumns();
  }

  public void build() {
    buildActiveSkills();
    knowledgeSection.build();
    relayoutColumns();
  }

  /**
   * Lässt die beiden Spalten ihre Breite neu bemessen. Ändert sich nur die Breite des Inhalts (Kostenspalte, lange
   * Spezialisierung), meldet die ScrollPane das sonst nicht weiter, weil ihr Viewport das Layout abfängt (ADR-072).
   */
  private void relayoutColumns() {
    skillsScroll.requestLayout();
    knowledgeScroll.requestLayout();
  }

  /**
   * Baut die aktive-Fertigkeiten-Sektion neu auf, je nach {@link #skillSortMode} entweder nach Kategorie ({@link #buildCategorySkillsSection}) oder
   * alphabetisch ({@link #buildAlphabeticalSkillsSection}). Betrifft ausschließlich {@link #skillsContainer} — die
   * Wissensfertigkeiten-Sektion liegt rechts daneben in einem eigenen Container und wird unabhängig über
   * {@link KnowledgeSkillSection#build()} aufgebaut.
   */
  private void buildActiveSkills() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }

    skillsContainer.getChildren().clear();
    skillRefreshers.clear();
    skillsScroll.setVvalue(0);
    skillsContainer.getChildren().add(buildSkillsoftSection(ch));
    if (skillSortMode == SkillSortMode.ALPHABETICAL) {
      buildAlphabeticalSkillsSection(ch);
    } else {
      buildCategorySkillsSection(ch);
    }
  }

  private void buildCategorySkillsSection(@NonNull Character character) {
    Map<SkillCategory, Map<String, List<Skill>>> grouped = groupSkillsByCategory(character);

    boolean firstSection = true;
    for (Map.Entry<SkillCategory, Map<String, List<Skill>>> catEntry : grouped.entrySet()) {
      if (catEntry.getValue().isEmpty()) {
        continue;
      }

      skillsContainer.getChildren().add(sectionTitle(catEntry.getKey().getDisplayName(), !firstSection));
      firstSection = false;

      MigPane grid = buildSkillGrid();
      skillsContainer.getChildren().add(withRightFiller(grid));

      int row = 1;
      for (Map.Entry<String, List<Skill>> groupEntry : catEntry.getValue().entrySet()) {
        row = addSkillGroupRows(grid, row, groupEntry.getKey(), groupEntry.getValue(), character);
      }
    }
  }

  /**
   * Alphabet-Modus: zwei alphabetisch sortierte Listen untereinander — oben alle noch gekoppelten Fertigkeitsgruppen (nur Name + gemeinsame
   * Rating-Steuerung, keine Mitgliedsnamen), darunter alle Fertigkeiten. Fertigkeiten einer noch gekoppelten Gruppe stehen mit dem
   * Gruppenwert da, ihre Knöpfe sind gesperrt mit Grund, bis die Gruppe ausgekoppelt ist (ADR-069). Untereinander statt nebeneinander,
   * damit neben den Wissensfertigkeiten keine zwei schmalen Spalten entstehen; ohne gekoppelte Gruppe entfällt der obere Block (ADR-072).
   */
  private void buildAlphabeticalSkillsSection(@NonNull Character character) {
    List<String> coupledGroups = character.getCoupledGroupNames();
    if (!coupledGroups.isEmpty()) {
      MigPane groupGrid = buildGroupOnlyGrid();
      int groupRow = 0;
      for (String groupName : coupledGroups) {
        groupRow = addGroupHeaderRow(groupGrid, groupRow, groupName, true, GROUP_ONLY_BP_COLUMN, character, null);
      }
      skillsContainer.getChildren().addAll(sectionTitle("Fertigkeitsgruppen", false), withRightFiller(groupGrid));
    }
    MigPane skillGrid = buildSkillGrid();
    int skillRow = 1;
    // alle Fertigkeiten, auch die einer noch gekoppelten Gruppe: sie stehen gesperrt mit Grund da (Nutzerbefund 2026-11-19)
    List<Skill> all = character.getSkills().stream().sorted(Comparator.comparing(Skill::getName)).toList();
    for (Skill skill : all) {
      String group = skill.getGroupName();
      addSkillRow(skillGrid, skillRow++, skill, group != null && character.isGroupCoupled(group), character);
    }
    skillsContainer.getChildren().addAll(sectionTitle("Fertigkeiten", !coupledGroups.isEmpty()), withRightFiller(skillGrid));
  }

  /** Abschnittstitel der Fertigkeitenliste; ab dem zweiten Abschnitt mit Abstand nach oben. */
  private static @NonNull Label sectionTitle(@NonNull String title, boolean spaced) {
    Label label = new Label(title);
    label.getStyleClass().add(STYLE_SECTION_TITLE);
    VBox.setMargin(label, new Insets(spaced ? 20 : 0, 0, 4, 0));
    return label;
  }

  /**
   * Schmaleres Grid für die Gruppen-Liste im Alphabet-Modus — {@link #addGroupHeaderRow} befüllt die Spalten 0 (Name), 1 (Auskoppeln-Button, nur bei
   * gekoppelten Gruppen im Karrieremodus) und 2/3/4/5 (−/Wert/+/BP), nie Pool oder Spezialisierung. Die volle 9-Spalten-Spec
   * aus {@link #buildSkillGrid()} würde daher unnötig Platz verschenken. Der Auskoppeln-Button steht bewusst in einer
   * eigenen Spalte statt direkt am Namenstext dran, damit er über alle Zeilen hinweg untereinander ausgerichtet ist statt je nach Namenslänge zu
   * wandern.
   */
  private @NonNull MigPane buildGroupOnlyGrid() {
    // Wert-Spalte ist bei Fertigkeitsgruppen durch Skill.MAX_RATING = 6 einstellig und braucht keine
    // feste Ausnahme (siehe Kommentar zu AttributeTabBuilder.ATTRIBUTE_VALUE_COLUMN_WIDTH). Kein eigenes
    // Spaltenwachstum — ungenutzter Platz wird außen über withRightFiller verteilt.
    MigPane grid = new MigPane(MIGPANE_HIDEMODE_3, "[][][center][center][center][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    return grid;
  }

  /**
   * Gruppiert die Fertigkeiten des Charakters nach Kategorie und innerhalb der Kategorie nach Gruppenname ({@code ""} für ungruppierte
   * Fertigkeiten).
   */
  private @NonNull Map<SkillCategory, Map<String, List<Skill>>> groupSkillsByCategory(
      @NonNull Character character) {
    Map<SkillCategory, Map<String, List<Skill>>> grouped = new LinkedHashMap<>();
    for (SkillCategory cat : SkillCategory.values()) {
      grouped.put(cat, new LinkedHashMap<>());
    }
    for (Skill skill : character.getSkills()) {
      String key = skill.getGroupName() != null ? skill.getGroupName() : "";
      Objects.requireNonNull(grouped.get(skill.getCategory()))
          .computeIfAbsent(key, _ -> new ArrayList<>()).add(skill);
    }
    return grouped;
  }

  /**
   * Fügt die Zeilen einer Gruppe (bzw. der ungruppierten Fertigkeiten, wenn {@code groupName} leer ist) in den Skill-Grid ein.
   *
   * @return die Zeilennummer nach den eingefügten Zeilen
   */
  private int addSkillGroupRows(@NonNull MigPane grid, int row, @NonNull String groupName,
      @NonNull List<Skill> skills, @NonNull Character character) {
    if (groupName.isEmpty()) {
      for (Skill skill : skills) {
        addSkillRow(grid, row++, skill, false, character);
      }
      return row;
    }
    boolean coupled = character.isGroupCoupled(groupName);
    Button collapseBtn = new Button();
    row = addGroupHeaderRow(grid, row, groupName, coupled, SKILL_GRID_GROUP_BP_COLUMN, character, collapseBtn);
    List<Node> members = new ArrayList<>();
    for (Skill skill : skills) {
      members.addAll(addSkillRow(grid, row++, skill, coupled, character));
    }
    wireCollapse(grid, collapseBtn, groupName, members);
    return row;
  }

  /**
   * Klapp-Knopf einer Fertigkeitsgruppe (ADR-072): Zuklappen nimmt die Mitgliedszeilen aus dem Grid, Aufklappen fügt
   * sie mit ihren alten Zellen wieder ein; die Kopfzeile mit Gruppenwert bleibt. Herausnehmen statt Ausblenden, weil
   * die Zeilen-Refresher die Sichtbarkeit einzelner Knöpfe selbst steuern (−-Knopf in Karriere und Spielleiter-Modus);
   * ohne Neuaufbau bleiben Scrollposition und Refresher erhalten. Der Zustand wird sofort gespeichert.
   */
  private void wireCollapse(@NonNull MigPane grid, @NonNull Button collapseBtn, @NonNull String groupName,
      @NonNull List<Node> members) {
    List<CC> constraints = members.stream().map(grid::getComponentConstraints).toList();
    collapseBtn.getStyleClass().add("btn-collapse");
    preventShrink(collapseBtn);
    FontIcon icon = new FontIcon();
    collapseBtn.setGraphic(icon);
    Tooltip tooltip = new Tooltip();
    collapseBtn.setTooltip(tooltip);
    Runnable apply = () -> {
      boolean collapsed = collapsedGroups.contains(groupName);
      icon.setIconCode(collapsed ? FontAwesomeSolid.CHEVRON_RIGHT : FontAwesomeSolid.CHEVRON_DOWN);
      tooltip.setText(collapsed ? "Mitglieder einblenden" : "Mitglieder ausblenden");
      for (int i = 0; i < members.size(); i++) {
        Node member = members.get(i);
        boolean attached = grid.getChildren().contains(member);
        if (collapsed && attached) {
          grid.remove(member);
        } else if (!collapsed && !attached) {
          grid.add(member, constraints.get(i));
        }
      }
    };
    collapseBtn.setOnAction(_ -> {
      if (collapsedGroups.contains(groupName)) {
        collapsedGroups.remove(groupName);
      } else {
        collapsedGroups.add(groupName);
      }
      ViewPreferences.user().putStringSet(PREF_COLLAPSED_GROUPS, collapsedGroups);
      apply.run();
      relayoutColumns();
    });
    apply.run();
  }

  /**
   * Baut den Skills-Tab neu auf, z.B. nach dem Entkoppeln einer Gruppe.
   */
  private void rebuildSkillsTab() {
    build();
    host.refreshRows();
    host.onBpChanged();
  }

  private @NonNull MigPane buildSkillGrid() {
    // Wert-Spalte durch Skill.MAX_RATING = 6 einstellig, keine feste Ausnahme nötig. Kein eigenes
    // Spaltenwachstum — ungenutzter Platz wird außen über withRightFiller verteilt.
    MigPane grid = new MigPane(MIGPANE_HIDEMODE_3,
        "[][center][center][center][center][center][][][]");
    grid.getStyleClass().add(STYLE_ATTR_GRID);
    addHeaderRow(grid, "", "", "", "Wert", "", "Pool");
    return grid;
  }

  /**
   * Fügt eine Gruppen-Kopfzeile mit +/−-Buttons und Auskoppeln-Button ein; {@code collapseBtn} steht, falls gesetzt, vor
   * dem Namen (nur in der Ansicht nach Kategorie, siehe {@link #wireCollapse}).
   */
  private int addGroupHeaderRow(@NonNull MigPane grid, int row, @NonNull String groupName,
      boolean coupled, int bpColumn, @NonNull Character character, @Nullable Button collapseBtn) {
    Label groupLabel = new Label(groupName);
    groupLabel.getStyleClass().add(coupled ? "skill-group-header-coupled" : "skill-group-header");
    preventShrink(groupLabel);
    if (collapseBtn == null) {
      grid.add(groupLabel, CELL_COL_0 + row);
    } else {
      HBox nameCell = new HBox(2, collapseBtn, groupLabel);
      nameCell.setAlignment(Pos.CENTER_LEFT);
      preventShrink(nameCell);
      grid.add(nameCell, CELL_COL_0 + row);
    }

    // GRW S. 108: Fertigkeitsgruppen dürfen während der Erstellung nicht aufgelöst werden (außer mit Regel-Option bzw.
    // im Spielleiter-Modus). Eigene Spalte statt Anhängen an groupLabel, damit der Button unabhängig von der
    // Namenslänge über alle Zeilen hinweg untereinander steht.
    if (coupled && character.canDecoupleGroups()) {
      Button decoupleBtn = buildDecoupleButton(groupName, character);
      preventShrink(decoupleBtn);
      grid.add(decoupleBtn, CELL_COL_1 + row);
    }

    if (coupled) {
      RowControls controls = RowControls.create();
      Button minus = controls.minus();
      Label ratingLabel = controls.valueLabel();
      Button plus = controls.plus();
      Label bpLabel = controls.costLabel();

      wiring.wire(skillRefreshers, controls,
          character.isCreated(), new RowModel() {
            @Override
            public int value() {
              return character.getGroupRating(groupName);
            }

            @Override
            public int min() {
              return 0;
            }

            @Override
            public int max() {
              return Skill.MAX_RATING;
            }

            @Override
            public @Nullable String incrementProblem() {
              return character.getGroupRaiseProblem(groupName);
            }

            @Override
            public int bpStepCost() {
              return 10;
            }

            @Override
            public @NonNull String bpDisplayText() {
              int rating = character.getGroupRating(groupName);
              return rating == 0 ? "–" : (rating * 10) + " BP";
            }

            @Override
            public int karmaStepCost() {
              return character.getGroupKarmaCost(groupName);
            }

            @Override
            public void increment() {
              character.raiseGroup(groupName);
            }

            @Override
            public void decrement() {
              character.lowerGroup(groupName);
            }

            @Override
            public @NonNull String actionLabel(int from, int to) {
              return groupName + " " + from + " → " + to;
            }
          }, character, LogCategory.SKILL);

      preventShrink(minus);
      preventShrink(ratingLabel);
      preventShrink(plus);
      preventShrink(bpLabel);
      grid.add(minus, CELL_COL_2 + row);
      grid.add(ratingLabel, CELL_COL_3 + row);
      grid.add(plus, CELL_COL_4 + row);
      grid.add(bpLabel, "cell " + bpColumn + " " + row);
    }

    return row + 1;
  }

  private @NonNull Button buildDecoupleButton(@NonNull String groupName,
      @NonNull Character character) {
    Button decoupleBtn = new Button("Auskoppeln");
    decoupleBtn.getStyleClass().add("btn-decouple");
    // UNLINK statt LINK_SLASH: die gepinnte ikonli-fontawesome6-pack-Version 12.4.0 führt die
    // FA6-Icons noch unter ihren alten FA5-Namen, liefert für "unlink" aber denselben Glyph/Codepoint
    // (U+F127), den FontAwesome 6 unter "link-slash" listet.
    // Icon und Text wie „Einbauen“: selten und folgenreich, ein reines Icon ist schwer zu erkennen (ADR-071).
    decoupleBtn.setGraphic(new FontIcon(FontAwesomeSolid.UNLINK));
    decoupleBtn.setTooltip(new Tooltip("Fertigkeitsgruppe " + groupName + " auskoppeln"));
    decoupleBtn.setOnAction(_ -> {
      Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "", DialogButtons.OK, DialogButtons.CANCEL);
      TabServices.applyDialogStyle(confirm);
      confirm.setTitle("Gruppe auskoppeln");
      confirm.setHeaderText("Skillgruppe \"" + groupName + "\" wirklich auskoppeln?");
      int rating = character.getGroupRating(groupName);
      String costInfo = rating == 0 ? ""
          : character.isKarmaCreation() && !character.isCreated()
              ? "\nAchtung: Die " + groupName + "-Skills werden ab jetzt einzeln mit Karma bepreist (RK S. 45)."
              : "\nAchtung: Die " + groupName + "-Skills werden ab jetzt einzeln bepreist "
                  + "(je " + (rating * 4) + " BP statt " + (rating * 10) + " BP gesamt).";
      confirm.setContentText(
          "Nach dem Auskoppeln können die Skills der Gruppe unabhängig voneinander "
              + "erhöht werden." + costInfo);
      confirm.showAndWait()
          .filter(btn -> btn == DialogButtons.OK)
          .ifPresent(_ -> {
            character.decoupleGroup(groupName);
            rebuildSkillsTab();
          });
    });
    return decoupleBtn;
  }

  /** Fügt die Zeile einer Fertigkeit ein und liefert ihre Zellen (für das Zuklappen der Gruppe). */
  private @NonNull List<Node> addSkillRow(@NonNull MigPane grid, int row, @NonNull Skill skill, boolean coupled,
      @NonNull Character character) {
    if (skill.isExoticTemplate()) {
      return addExoticTemplateRow(grid, row, skill, character);
    }
    Label skillNameLabel = new Label(skill.getName());
    Label attrLabel = new Label(AttributeType.abbreviationOf(skill.getLinkedAttribute()));
    RowControls controls = RowControls.create();
    Button minus = controls.minus();
    Label ratingLabel = controls.valueLabel();
    Button plus = controls.plus();
    Label bpLabel = controls.costLabel();
    Label specLabel = new Label();
    Button specBtn = new Button("Spez.");
    Label poolLabel = DicePoolLabel.create();

    skillNameLabel.getStyleClass().add(coupled ? "attr-name-coupled" : STYLE_ATTR_NAME);
    attrLabel.getStyleClass().add(STYLE_ATTR_ABBR);
    specLabel.getStyleClass().add(STYLE_ATTR_NAME);
    specBtn.getStyleClass().add(STYLE_BTN_SECONDARY);

    boolean career = character.isCreated();

    Runnable specRefresh = () -> {
      String spec = skill.getSpecialization();
      specLabel.setText(spec != null ? spec : "–");
      boolean eligible = character.canSpecializeSkill(skill);
      boolean affordable = character.canAffordSkillSpecialization(spec);
      specBtn.setDisable(!eligible || !affordable);
    };
    skillRefreshers.add(specRefresh);
    specRefresh.run();
    specBtn.setOnAction(_ -> onEditSkillSpecialization(skill, character));

    Runnable poolRefresh = () -> DicePoolLabel.show(poolLabel, character.getSkillDicePool(skill),
        character.getEffectiveSkillRating(skill), skill.getSpecialization());
    skillRefreshers.add(poolRefresh);
    poolRefresh.run();

    if (coupled) {
      if (career) {
        minus.setVisible(false);
      }
      String group = Objects.requireNonNull(skill.getGroupName());
      wiring.wireLocked(controls, character.canDecoupleGroups() ? "Teil der Gruppe %s: erst auskoppeln".formatted(group)
          : "Teil der Gruppe %s: bei der Erschaffung nicht auflösbar (GRW S. 108)".formatted(group));
      Runnable refresh = () -> {
        ratingLabel.setText(String.valueOf(skill.getRating()));
        bpLabel.setText("");
      };
      skillRefreshers.add(refresh);
      refresh.run();
    } else {
      wiring.wire(skillRefreshers, controls,
          career, new RowModel() {
            @Override
            public int value() {
              return skill.getRating();
            }

            @Override
            public int min() {
              return 0;
            }

            @Override
            public int max() {
              return skill.getMaxRating();
            }

            @Override
            public @Nullable String incrementProblem() {
              return character.getSkillRaiseProblem(skill);
            }

            @Override
            public int bpStepCost() {
              return skill.getBpCostPerRating(character.isSkillCostDoubled(skill.getCategory()));
            }

            @Override
            public @NonNull String bpDisplayText() {
              boolean doubled = character.isSkillCostDoubled(skill.getCategory());
              return skill.getRating() == 0 ? "–" : skill.getBpCost(doubled) + " BP";
            }

            @Override
            public int karmaStepCost() {
              return character.getSkillKarmaCost(skill);
            }

            @Override
            public void increment() {
              skill.setRating(skill.getRating() + 1);
            }

            @Override
            public void decrement() {
              skill.setRating(skill.getRating() - 1);
            }

            @Override
            public @NonNull String actionLabel(int from, int to) {
              return skill.getName() + " " + from + " → " + to;
            }
          }, character, LogCategory.SKILL);
    }

    if (skill.getExoticTarget() != null) {
      // Exotische Fertigkeiten haben keine Spezialisierung (GRW S. 148); an ihrer Stelle das Entfernen, nur bei der
      // Erschaffung bzw. im Spielleiter-Modus (sonst deaktiviert mit Grund).
      skillNameLabel.setPadding(new Insets(0, 0, 0, EXOTIC_INDENT));
      Button removeBtn = new Button("Entfernen");
      removeBtn.getStyleClass().add(STYLE_BTN_SECONDARY);
      useIcon(removeBtn, FontAwesomeSolid.TRASH);
      // Der Tab wird bei Quality- und Moduswechsel neu gebaut, daher darf der Grund den Knopf hier sperren.
      String removalProblem = character.getExoticSkillRemovalProblem(skill);
      removeBtn.setDisable(removalProblem != null);
      if (removalProblem != null) {
        removeBtn.setTooltip(new Tooltip(removalProblem));
      }
      removeBtn.setOnAction(_ -> {
        String problem = character.getExoticSkillRemovalProblem(skill);
        if (problem != null) {
          host.services().warn("Exotische Fertigkeit", problem);
          return;
        }
        character.removeExoticSkill(skill);
        build();
        host.onBpChanged();
        host.refreshRows();
      });
      return addCells(grid, row, skillNameLabel, attrLabel, minus, ratingLabel, plus, poolLabel, new Label(),
          removeBtn, bpLabel);
    }
    return addCells(grid, row, skillNameLabel, attrLabel, minus, ratingLabel, plus, poolLabel, specLabel,
        specBtn, bpLabel);
  }

  /** {@code addRowCells} mit den eingefügten Zellen als Ergebnis. */
  private static @NonNull List<Node> addCells(@NonNull MigPane grid, int row, @NonNull Node... cells) {
    addRowCells(grid, row, cells);
    return List.of(cells);
  }

  /**
   * Übersicht der Talentsofts (GRW S. 377, 389): je Soft Fertigkeit, Stufe, Wirkung bzw. Grund und Pool, dazu die
   * Auslastung der Talentleitungen. Der Inhalt wird in jedem Refresh neu gefüllt, weil Kauf und Laden von Softs im Tab
   * Ausrüstung passieren; ohne Softs bleibt der Abschnitt unsichtbar.
   */
  private @NonNull VBox buildSkillsoftSection(@NonNull Character character) {
    VBox section = new VBox(4);
    VBox.setMargin(section, new Insets(0, 0, 12, 0));
    Runnable refresh = () -> {
      section.getChildren().clear();
      List<Gear> softs = character.getSkillsofts();
      section.setVisible(!softs.isEmpty());
      section.setManaged(!softs.isEmpty());
      if (softs.isEmpty()) {
        return;
      }
      Label title = new Label("Talentsofts");
      title.getStyleClass().add(STYLE_SECTION_TITLE);
      Label wires = new Label(character.getSkillwireRating() == 0
          ? "Keine Talentleitungen: Aktionssofts wirken nicht (GRW S. 389)."
          : "Talentleitungen Stufe %d, Aktionssofts geladen %d von %d Stufen (GRW S. 389). Laden im Tab Ausrüstung."
              .formatted(character.getSkillwireRating(), character.getLoadedActivesoftRating(),
                  character.getActivesoftCapacity()));
      wires.getStyleClass().add(STYLE_DETAIL_HINT);
      MigPane grid = new MigPane(MIGPANE_HIDEMODE_3, "[][][center][][center]");
      grid.getStyleClass().add(STYLE_ATTR_GRID);
      addHeaderRow(grid, "Talentsoft", "Für", "Stufe", "Wirkung", "Pool");
      int row = 1;
      for (Gear soft : softs) {
        SkillsoftStatus status = character.getSkillsoftStatus(soft);
        String problem = status.problem();
        Label pool = DicePoolLabel.create();
        DicePoolLabel.show(pool, character.getSkillsoftPool(soft), status.rating(), null);
        addRowCells(grid, row++, styled(soft.getName(), STYLE_ATTR_NAME), styled(soft.getExtra(), STYLE_ATTR_NAME),
            styled(String.valueOf(soft.getRating()), STYLE_ATTR_VALUE),
            styled(problem != null ? problem : "wirkt", STYLE_DETAIL_HINT), pool);
      }
      section.getChildren().addAll(title, wires, withRightFiller(grid));
    };
    skillRefreshers.add(refresh);
    refresh.run();
    return section;
  }

  private static @NonNull Label styled(@NonNull String text, @NonNull String styleClass) {
    Label label = new Label(text);
    label.getStyleClass().add(styleClass);
    return label;
  }

  /**
   * Grundzeile einer Exotischen Fertigkeit: kein eigener Wert (gelernt wird je Waffe bzw. Fahrzeug, GRW S. 148, 155),
   * Pool für Waffen ohne gelernte Instanz und ein Knopf zum Anlegen einer Instanz.
   */
  private @NonNull List<Node> addExoticTemplateRow(@NonNull MigPane grid, int row, @NonNull Skill template,
      @NonNull Character character) {
    Label nameLabel = new Label(template.getName());
    nameLabel.getStyleClass().add(STYLE_ATTR_NAME);
    Label attrLabel = new Label(AttributeType.abbreviationOf(template.getLinkedAttribute()));
    attrLabel.getStyleClass().add(STYLE_ATTR_ABBR);
    Label poolLabel = DicePoolLabel.create();
    Runnable poolRefresh = () -> DicePoolLabel.show(poolLabel, character.getSkillDicePool(template), 0, null);
    skillRefreshers.add(poolRefresh);
    poolRefresh.run();
    Button addBtn = iconTextButton("Hinzufügen", FontAwesomeSolid.PLUS, ExoticSkills.VEHICLE.equals(template.getName())
        ? "Exotische Fertigkeit für ein Fahrzeug lernen" : "Exotische Fertigkeit für eine Waffe lernen");
    addBtn.setOnAction(_ -> onAddExoticSkill(template, character));
    return addCells(grid, row, nameLabel, attrLabel, new Label(), new Label(), new Label(), poolLabel, new Label(),
        addBtn, new Label());
  }

  /**
   * Legt eine Exotik-Instanz an. Im Karrieremodus ist das eine neue Fertigkeit: 4 Karma, Start mit Wert 1 (GRW S. 313,
   * Plan-Annahme A7); die Buchung kommt vor dem Anlegen, damit Rückgängig den Stand ohne Instanz wiederherstellt.
   */
  private void onAddExoticSkill(@NonNull Skill template, @NonNull Character character) {
    try {
      DialogHandle dialog = host.services().openDialog("ExoticSkillAddDialog.fxml", "Exotische Fertigkeit hinzufügen");
      ExoticSkillAddDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setup(character, template.getName());
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(r -> {
        String name = ExoticSkills.instanceName(r.base(), r.target());
        if (character.isCreated()) {
          int cost = character.getSkillKarmaCost(template);
          if (host.services().karmaChargeFailed(character, LogCategory.SKILL, name + " 0 → 1", cost)) {
            return;
          }
          character.addExoticSkill(r.base(), r.target()).setRating(1);
        } else {
          character.addExoticSkill(r.base(), r.target());
        }
        build();
        host.onBpChanged();
        host.refreshRows();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  @SuppressWarnings("ReferenceEquality") // Identität gewollt: welcher der beiden Buttons gewählt ist
  private void onSortToggled(@Nullable Toggle old, @Nullable Toggle newVal) {
    if (newVal == null) {
      // Ein ToggleButton in einer ToggleGroup kann sich durch erneutes Klicken selbst abwählen —
      // die Auswahl muss exklusiv bleiben, daher Rücksprung auf den vorherigen Zustand.
      skillSortToggleGroup.selectToggle(old);
      return;
    }
    if (newVal == sortByAlphabetBtn) {
      skillSortMode = SkillSortMode.ALPHABETICAL;
    } else if (newVal == sortByCategoryBtn) {
      skillSortMode = SkillSortMode.CATEGORY;
    }
    ViewPreferences.user().putBoolean(PREF_SORT_ALPHABETICAL, skillSortMode == SkillSortMode.ALPHABETICAL);
    buildActiveSkills();
    relayoutColumns();
  }

  /**
   * Öffnet den Freitext-Dialog zum Setzen/Ändern der Spezialisierung einer aktiven Fertigkeit (analog
   * {@code KnowledgeSkillSection.buildNativeLanguageRow}). Im Erstellungsmodus wird direkt gesetzt (kostet nur beim
   * erstmaligen Setzen den Fixpreis aus {@link Character#getActiveSkillSpecializationBpCost()}, ein späteres
   * Umbenennen ist kostenlos). Im Karrieremodus kostet jedes Setzen/Ändern erneut Karma (SR4-Grundregelwerk S. 312); ist die Fertigkeit
   * noch Teil einer gekoppelten Fertigkeitsgruppe, wird das Auflösen der Gruppe im selben Bestätigungsdialog mit angekündigt.
   */
  private void onEditSkillSpecialization(@NonNull Skill skill, @NonNull Character character) {
    if (!character.canSpecializeSkill(skill)) {
      return;
    }
    TextInputDialog dialog = new TextInputDialog(
        skill.getSpecialization() != null ? skill.getSpecialization() : "");
    dialog.getDialogPane().getButtonTypes().setAll(DialogButtons.OK, DialogButtons.CANCEL);
    TabServices.applyDialogStyle(dialog);
    dialog.setTitle("Spezialisierung");
    dialog.setHeaderText(skill.getName() + " – Spezialisierung");
    dialog.setContentText("Spezialisierung:");
    dialog.showAndWait().map(String::trim)
        .ifPresent(value -> applySkillSpecialization(skill, character, value.isBlank() ? null : value));
  }

  private void applySkillSpecialization(@NonNull Skill skill, @NonNull Character character,
      @Nullable String newSpec) {
    if (character.isCreated()) {
      applySkillSpecializationInCareerMode(skill, character, newSpec);
    } else {
      applySkillSpecializationInCreationMode(skill, character, newSpec);
    }
  }

  /**
   * Karrieremodus-Zweig von {@link #applySkillSpecialization}: Karma-Bestätigung (kombiniert mit einem Gruppenauflösungs-Hinweis, falls die
   * Fertigkeit noch gekoppelt ist), dann Buchung.
   */
  private void applySkillSpecializationInCareerMode(@NonNull Skill skill,
      @NonNull Character character, @Nullable String newSpec) {
    int karmaCost = character.getSpecializationKarmaCost();
    String groupName = skill.getGroupName();
    String warning = groupName != null && character.isGroupCoupled(groupName)
        ? "Dies löst die Fertigkeitsgruppe \"" + groupName + "\" auf. Die Mitglieder "
        + "behalten ihr aktuelles Rating, können danach aber einzeln gesteigert werden."
        : null;
    String label = skill.getName() + ": Spezialisierung \"" + (newSpec == null ? "–" : newSpec) + "\"";
    if (!host.services().karmaChargeFailed(character, LogCategory.SKILL, label, karmaCost, warning)) {
      character.setSkillSpecialization(skill, newSpec);
      // rebuildSkillsTab() statt host.refreshRows(): eine Gruppenauflösung ändert, wie die
      // betroffenen Zeilen verdrahtet sind (gekoppelt = deaktivierte Rating-Buttons, entkoppelt =
      // einzeln steigerbar) — das lässt sich nicht über die reinen Refresh-Callbacks nachziehen,
      // die Zeilen müssen neu gebaut werden.
      rebuildSkillsTab();
    }
  }

  /**
   * Erstellungsmodus-Zweig von {@link #applySkillSpecialization}: erstmaliges Setzen kostet den Fixpreis aus
   * {@link Character#getActiveSkillSpecializationBpCost()}, ein späteres Umbenennen oder Löschen ist kostenlos.
   */
  private void applySkillSpecializationInCreationMode(@NonNull Skill skill,
      @NonNull Character character, @Nullable String newSpec) {
    boolean affordable = newSpec == null || character.canAffordSkillSpecialization(skill.getSpecialization());
    if (!affordable) {
      return;
    }
    character.setSkillSpecialization(skill, newSpec);
    host.refreshRows();
    host.onBpChanged();
  }

}
