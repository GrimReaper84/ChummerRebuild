package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.skill.KnowledgeSkill;
import de.shalorian.chummer.model.character.skill.KnowledgeSkillCategory;
import de.shalorian.chummer.model.character.skill.KnowledgeSuggestionLoader;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.dialog.DialogButtons;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.KnowledgeSkillAddDialogController;
import de.shalorian.chummer.view.grid.RowModel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Subtab „Wissensfertigkeiten &amp; Sprachen“ (ADR-084): Punktepool (INT+LOG)×3, Muttersprache, Tabelle der
 * Wissensfertigkeiten. Wird unabhängig von den aktiven Fertigkeiten aufgebaut.
 */
final class KnowledgeSkillSection {

  private final @NonNull VBox knowledgeSkillsContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> knowledgeSkillRefreshers = new ArrayList<>();
  private @Nullable Character character;

  KnowledgeSkillSection(@NonNull VBox knowledgeSkillsContainer, @NonNull CharacterTabHost host,
      @NonNull IncrementWiring wiring) {
    this.knowledgeSkillsContainer = knowledgeSkillsContainer;
    this.host = host;
    this.wiring = wiring;
  }

  void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Bewertet die +/−-Zeilen der Wissensfertigkeiten neu (Pool, Karma, Caps). */
  void refresh() {
    knowledgeSkillRefreshers.forEach(Runnable::run);
  }

  void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    knowledgeSkillRefreshers.clear();
    knowledgeSkillsContainer.setSpacing(12);
    List<KnowledgeSkillRow> rows = ch.getKnowledgeSkills().stream().filter(skill -> !skill.isNativeLanguage())
        .map(skill -> row(ch, skill)).toList();
    DataGrid<KnowledgeSkillRow> grid = new DataGrid<>(columns(ch)).withEmptyState(
        new EmptyState("Noch keine Wissensfertigkeiten", "Wissens- und Sprachfertigkeiten erscheinen hier.", null));
    grid.show(rows);
    knowledgeSkillsContainer.getChildren().setAll(header(ch), grid);
  }

  /** Muttersprachen, bei der Erschaffung die verbrauchten Punkte, und der Knopf zum Hinzufügen; bricht um. */
  private @NonNull Node header(@NonNull Character ch) {
    FlowPane header = new FlowPane(16, 8);
    header.setRowValignment(VPos.CENTER);
    header.getChildren().add(language("Muttersprache", ch::getNativeLanguage, () -> onEditNativeLanguage(ch)));
    // Der Bereich wird bei Änderungen der Gaben neu gebaut, deshalb genügt die Prüfung beim Aufbau.
    if (ch.getMaxNativeLanguages() > 1) {
      header.getChildren().add(language("Zweite Muttersprache", ch::getSecondNativeLanguage,
          () -> onEditSecondNativeLanguage(ch)));
    }
    if (!ch.isCreated()) {
      AppText points = AppText.small("");
      Runnable refresh = () -> points.setText(ch.isKarmaCreation() ? karmaKnowledgeText(ch) : poolText(ch));
      knowledgeSkillRefreshers.add(refresh);
      refresh.run();
      header.getChildren().add(points);
    }
    header.getChildren().add(AppButton.add("Wissensfertigkeit hinzufügen", this::onAddKnowledgeSkill));
    return header;
  }

  /** Eine Muttersprache mit Knopf zum Ändern; kostenlos und ohne Wert ({@link KnowledgeSkill#isNativeLanguage()}). */
  private @NonNull Node language(@NonNull String caption, @NonNull Supplier<@Nullable KnowledgeSkill> language,
      @NonNull Runnable onEdit) {
    AppText text = AppText.body("");
    Runnable refresh = () -> {
      KnowledgeSkill skill = language.get();
      text.setText(caption + ": " + (skill != null ? skill.getName() + " (M)" : Numbers.NO_VALUE));
    };
    knowledgeSkillRefreshers.add(refresh);
    refresh.run();
    // EDIT ist der ältere Name desselben Zeichens, das FontAwesome 6 „pen-to-square“ nennt.
    HBox box = new HBox(8, text, AppButton.secondary("Ändern", onEdit).withIcon(FontAwesomeSolid.EDIT)
        .withHint(caption + " ändern").compact());
    box.setAlignment(Pos.CENTER_LEFT);
    return box;
  }

  private void onEditNativeLanguage(@NonNull Character ch) {
    KnowledgeSkill current = ch.getNativeLanguage();
    suggestionDialog("Muttersprache", "Muttersprache des Charakters", "Sprache:",
        current != null ? current.getName() : "", KnowledgeSuggestionLoader.names(KnowledgeSkillCategory.LANGUAGE))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .ifPresent(name -> {
          ch.setNativeLanguage(name);
          host.refreshRows();
        });
  }

  /** Zweite Muttersprache (Zweisprachig, RK S. 108); eine leere Eingabe löscht sie. */
  private void onEditSecondNativeLanguage(@NonNull Character ch) {
    if (ch.getNativeLanguage() == null) {
      host.services().warn("Zweite Muttersprache", "Zuerst die Muttersprache festlegen.");
      return;
    }
    KnowledgeSkill current = ch.getSecondNativeLanguage();
    suggestionDialog("Zweite Muttersprache", "Zweite Muttersprache des Charakters", "Sprache:",
        current != null ? current.getName() : "", KnowledgeSuggestionLoader.names(KnowledgeSkillCategory.LANGUAGE))
        .map(String::trim)
        .ifPresent(name -> {
          ch.setSecondNativeLanguage(name.isEmpty() ? null : name);
          host.refreshRows();
        });
  }

  private @NonNull List<GridColumn<KnowledgeSkillRow>> columns(@NonNull Character ch) {
    List<GridColumn<KnowledgeSkillRow>> columns = new ArrayList<>(List.of(
        GridColumn.node("Fertigkeit", KnowledgeSkillRow::name).growing(),
        GridColumn.node("Wert", KnowledgeSkillRow::value).growing(),
        new GridColumn<>("Pool", KnowledgeSkillRow::pool, HPos.CENTER, true),
        GridColumn.node("Spez.", KnowledgeSkillRow::specialization).growing()));
    if (wiring.isCostColumnShown()) {
      columns.add(new GridColumn<>(ch.isCreated() || ch.isKarmaCreation() ? "Karma" : "BP", KnowledgeSkillRow::cost,
          HPos.RIGHT, true));
    }
    columns.add(GridColumn.node("", KnowledgeSkillRow::remove));
    return columns;
  }

  private @NonNull KnowledgeSkillRow row(@NonNull Character character, @NonNull KnowledgeSkill skill) {
    AppText cost = AppText.numberSmall("");
    cost.setMinWidth(Region.USE_PREF_SIZE);
    Label pool = DicePoolLabel.create();
    SpecializationButton specialization =
        new SpecializationButton(() -> onEditKnowledgeSkillSpecialization(skill, character));
    Runnable refresh = () -> {
      DicePoolLabel.show(pool, character.getKnowledgeSkillDicePool(skill),
          character.getEffectiveKnowledgeSkillRating(skill), skill.getSpecialization());
      specialization.show(skill.getSpecialization(), character.getKnowledgeSkillSpecializationProblem(skill));
    };
    knowledgeSkillRefreshers.add(refresh);
    refresh.run();
    KnowledgeSkillCategory category = skill.getCategory();
    VBox name = new VBox(AppText.body(skill.getName()),
        AppText.small(category.getLinkedAttribute().getAbbreviation() + " · " + category.getDisplayName()));
    AppButton remove = AppButton.icon(FontAwesomeSolid.TRASH, "Entfernen", () -> {
      character.removeKnowledgeSkill(skill.getName());
      build();
      host.onBpChanged();
      host.refreshRows();
    }).compact();
    return new KnowledgeSkillRow(name,
        wiring.stepper(knowledgeSkillRefreshers, model(character, skill), character, LogCategory.SKILL, cost),
        pool, specialization, cost, remove);
  }

  private static @NonNull RowModel model(@NonNull Character character, @NonNull KnowledgeSkill skill) {
    return new RowModel() {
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
        return KnowledgeSkill.MAX_RATING;
      }

      @Override
      public @Nullable String incrementProblem() {
        return character.getKnowledgeSkillRaiseProblem(skill);
      }

      @Override
      public int bpStepCost() {
        return character.getKnowledgeSkillIncrementBP(skill);
      }

      @Override
      public @NonNull String bpDisplayText() {
        if (skill.getRating() >= KnowledgeSkill.MAX_RATING) {
          return "–";
        }
        int stepCost = character.getKnowledgeSkillIncrementBP(skill);
        return stepCost == 0 ? "frei" : stepCost + " BP";
      }

      @Override
      public int karmaStepCost() {
        return character.getKnowledgeSkillKarmaCost(skill);
      }

      @Override
      public int karmaCreationStepCost() {
        return character.getKnowledgeSkillKarmaCreationStep(skill);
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
    };
  }

  private void onAddKnowledgeSkill() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    try {
      DialogHandle dialog = host.services()
          .openDialog("KnowledgeSkillAddDialog.fxml", "Wissensfertigkeit hinzufügen");
      KnowledgeSkillAddDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(ch);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(r -> {
        ch.addKnowledgeSkill(r.name(), r.category());
        build();
        host.onBpChanged();
        host.refreshRows();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /**
   * Öffnet den Freitext-Dialog zum Setzen/Ändern der Spezialisierung einer Wissensfertigkeit. Im Erstellungsmodus zählt eine neue Spezialisierung als
   * +1 Punkt zum Wissensfertigkeitspunkte- Pool ({@link Character#getKnowledgeSkillSpecializationBP()}); im Karrieremodus kostet jedes Setzen/Ändern
   * erneut Karma (SR4-Grundregelwerk S. 312). Wissensfertigkeiten haben keine Gruppen, daher entfällt der Gruppenauflösungs-Hinweis aus
   * {@link SkillActions#editSpecialization}.
   */
  private void onEditKnowledgeSkillSpecialization(@NonNull KnowledgeSkill skill,
      @NonNull Character character) {
    suggestionDialog("Spezialisierung", skill.getName() + " – Spezialisierung", "Spezialisierung:",
        skill.getSpecialization() != null ? skill.getSpecialization() : "",
        KnowledgeSuggestionLoader.specializations(skill.getName(), skill.getCategory()))
        .map(String::trim)
        .ifPresent(value -> applyKnowledgeSkillSpecialization(skill, character,
            value.isBlank() ? null : value));
  }

  /**
   * Eingabedialog mit editierbarer Vorschlagsliste (GRW S. 155/156, ADR-059); Freitext bleibt möglich. Leer bei
   * Abbruch.
   */
  private static @NonNull Optional<String> suggestionDialog(@NonNull String title, @NonNull String header,
      @NonNull String caption, @NonNull String current, @NonNull List<String> suggestions) {
    ComboBox<String> box = new ComboBox<>();
    box.setEditable(true);
    box.getItems().setAll(suggestions);
    box.getEditor().setText(current);
    box.setPrefWidth(260);
    Dialog<String> dialog = new Dialog<>();
    dialog.getDialogPane().setContent(new HBox(10, new Label(caption), box));
    dialog.getDialogPane().getButtonTypes().addAll(DialogButtons.OK, DialogButtons.CANCEL);
    dialog.setResultConverter(button -> button == DialogButtons.OK ? box.getEditor().getText() : null);
    TabServices.applyDialogStyle(dialog);
    dialog.setTitle(title);
    dialog.setHeaderText(header);
    return dialog.showAndWait();
  }

  private void applyKnowledgeSkillSpecializationInCareerMode(@NonNull KnowledgeSkill skill,
      @NonNull Character character, @Nullable String newSpec) {
    int karmaCost = character.getSpecializationKarmaCost();
    String label = skill.getName() + ": Spezialisierung \"" + (newSpec == null ? "–" : newSpec) + "\"";
    if (!host.services().karmaChargeFailed(character, LogCategory.SKILL, label, karmaCost)) {
      character.setKnowledgeSkillSpecialization(skill, newSpec);
      host.refreshRows();
    }
  }

  /**
   * Erstellungsmodus-Zweig von {@link #applyKnowledgeSkillSpecialization}: erstmaliges Setzen kostet ggf. BP, falls es den
   * Wissensfertigkeitspunkte-Pool überschreitet (siehe {@link Character#getKnowledgeSkillSpecializationBP()}), ein späteres Umbenennen oder Löschen
   * ist kostenlos.
   */
  private void applyKnowledgeSkillSpecializationInCreationMode(@NonNull KnowledgeSkill skill,
      @NonNull Character character, @Nullable String newSpec) {
    character.setKnowledgeSkillSpecialization(skill, newSpec);
    host.refreshRows();
    host.onBpChanged();
  }

  private void applyKnowledgeSkillSpecialization(@NonNull KnowledgeSkill skill,
      @NonNull Character character, @Nullable String newSpec) {
    if (character.isCreated()) {
      applyKnowledgeSkillSpecializationInCareerMode(skill, character, newSpec);
    } else {
      applyKnowledgeSkillSpecializationInCreationMode(skill, character, newSpec);
    }
  }

  private static @NonNull String poolText(@NonNull Character ch) {
    int overflow = ch.getKnowledgeSkillOverflowBP();
    return ch.getKnowledgeSkillPointsUsed() + " / " + ch.getKnowledgeSkillPointPool() + " Punkte"
        + (overflow > 0 ? " (" + overflow + " BP über Pool)" : "");
  }

  /**
   * Kopfzeile bei der Karma-Erschaffung: die Summe in Karma; mit der Regel-Einstellung freie Wissenspunkte zusätzlich
   * deren Pool ((INT + LOG) × 3), sonst der Hinweis, dass nur die Muttersprache kostenlos ist (RK S. 45).
   */
  private static @NonNull String karmaKnowledgeText(@NonNull Character ch) {
    String karma = ch.getKnowledgeSkillKarmaAtCreation() + " Karma";
    return ch.getRuleOptions().isFreeKnowledgeAtKarmaCreation()
        ? karma + ", freie Punkte (INT + LOG) × 3 = " + ch.getKnowledgeSkillPointPool()
        : karma + ", nur die Muttersprache kostenlos (RK S. 45)";
  }
}
