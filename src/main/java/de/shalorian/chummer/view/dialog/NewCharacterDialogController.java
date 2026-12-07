package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.creation.CreationMethod;
import de.shalorian.chummer.model.character.metatype.MetatypeData;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.option.RuleOptions;
import de.shalorian.chummer.model.character.rulebook.RulebookData;
import de.shalorian.chummer.model.character.rulebook.RulebookDataLoader;
import de.shalorian.chummer.model.template.DocumentTemplate;
import de.shalorian.chummer.model.template.Templates;
import de.shalorian.chummer.view.converter.MetatypeListCell;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Dialog „Neu“: ein leerer Charakter (Name, Metatyp), eine leere Schergengruppe (Name) oder ein Dokument aus einer
 * Vorlage der Regelwerke (Archetyp, Schergengruppe; ADR-063). Für einen Charakter fragt er wie ein kleiner Wizard je
 * Zusatzband aus {@code books.xml}, ob damit gespielt wird (Ja/Nein mit Kurzbeschreibung); erst danach erscheint die
 * Metatyp-Auswahl, mit dem Runner-Kompendium einschließlich der Metavarianten (ADR-074). Die Vorlagen-Auswahl gruppiert nach Art, zeigt die Quelle
 * in Klammern und als Tooltip Regelwerk und Seite. Wählt man eine Vorlage, übernimmt das Namensfeld ihren Namen,
 * solange es nicht selbst geändert wurde.
 */
public class NewCharacterDialogController {

  private static final double QUESTION_WIDTH = 360;
  private static final String RUNNER_COMPENDIUM = "RC";

  @FXML
  private ToggleButton characterBtn;
  @FXML
  private ToggleButton groupBtn;
  @FXML
  private ToggleButton templateBtn;
  @FXML
  private TextField nameField;
  @FXML
  private VBox booksBox;
  @FXML
  private Label metatypeLabel;
  @FXML
  private ComboBox<MetatypeData> metatypeBox;
  @FXML
  private Label templateLabel;
  @FXML
  private ComboBox<DocumentTemplate> templateBox;
  @FXML
  private Label templateInfo;
  @FXML
  private VBox creationBox;
  @FXML
  private Button createButton;

  private @Nullable Stage stage;
  private boolean confirmed = false;
  /** Antwort je Zusatzband: Kürzel → gewählter Ja-Knopf; ohne Eintrag noch unbeantwortet. */
  private final Map<String, ToggleGroup> bookAnswers = new LinkedHashMap<>();
  private final BooleanProperty booksAnswered = new SimpleBooleanProperty(true);
  private final CreationMethodSection creation = new CreationMethodSection(this::onCreationMethodChanged);

  public void setStage(@NonNull Stage stage) {
    this.stage = stage;
  }

  @FXML
  public void initialize() {
    installMetatypeCells();
    creationBox.getChildren().add(creation.getNode());
    creation.setKarmaAllowed(false);
    buildBookQuestions();
    fillMetatypes();
    // neue Dokumente haben nur das Grundregelwerk aktiv (ADR-061); Vorlagen anderer Regelwerke erscheinen nicht
    templateBox.getItems().setAll(Templates.available(new RuleOptions()));
    templateBox.setCellFactory(_ -> new TemplateCell());
    templateBox.setButtonCell(new TemplateCell());
    templateBox.valueProperty().addListener((_, before, template) -> {
      templateInfo.setText(template == null ? "" : template.description());
      fitWindow();
      String current = nameField.getText().trim();
      if (template != null && (current.isEmpty() || (before != null && current.equals(before.name())))) {
        nameField.setText(template.name());
      }
    });
    characterBtn.setOnAction(_ -> showKind(characterBtn));
    groupBtn.setOnAction(_ -> showKind(groupBtn));
    templateBtn.setOnAction(_ -> showKind(templateBtn));
    // Beschreibung nur mit gewählter Vorlage: leer brächte sie den Zeilenabstand des Rasters mit
    templateInfo.visibleProperty().bind(templateBtn.selectedProperty().and(templateInfo.textProperty().isNotEmpty()));
    templateInfo.managedProperty().bind(templateInfo.visibleProperty());
    showKind(characterBtn);
    createButton.disableProperty().bind(Bindings.createBooleanBinding(
        () -> nameField.getText().trim().isEmpty() || (templateBtn.isSelected() && templateBox.getValue() == null)
            || (characterBtn.isSelected() && !booksAnswered.get()),
        nameField.textProperty(), templateBox.valueProperty(), templateBtn.selectedProperty(),
        characterBtn.selectedProperty(), booksAnswered));
  }

  /** Je Zusatzband eine Karte mit Frage, Kurzbeschreibung und Ja/Nein; noch keine Antwort vorgewählt. */
  private void buildBookQuestions() {
    for (RulebookData book : RulebookDataLoader.getAll()) {
      if (book.core()) {
        continue;
      }
      Label title = new Label("Mit %s spielen?".formatted(book.name()));
      title.getStyleClass().add("card-title");
      Label description = new Label(book.description());
      description.setWrapText(true);
      description.setMaxWidth(QUESTION_WIDTH);
      description.getStyleClass().add("key-caption");
      ToggleGroup answer = new ToggleGroup();
      ToggleButton yes = answerButton("Ja", true, answer);
      ToggleButton no = answerButton("Nein", false, answer);
      // eine gegebene Antwort lässt sich wechseln, aber nicht durch erneuten Klick wieder aufheben
      answer.selectedToggleProperty().addListener((_, before, now) -> {
        if (now == null && before != null) {
          answer.selectToggle(before);
          return;
        }
        onBookAnswered();
      });
      VBox card = new VBox(8, title, description, new HBox(8, yes, no));
      card.getStyleClass().add("card");
      booksBox.getChildren().add(card);
      bookAnswers.put(book.code(), answer);
    }
    if (!bookAnswers.isEmpty()) {
      Label pending = new Label("Bitte zuerst die Frage beantworten, dann folgt die Wahl des Metatyps.");
      pending.getStyleClass().add("key-caption");
      pending.visibleProperty().bind(booksAnswered.not());
      pending.managedProperty().bind(pending.visibleProperty());
      booksBox.getChildren().add(pending);
    }
    booksAnswered.set(bookAnswers.isEmpty());
  }

  private static @NonNull ToggleButton answerButton(@NonNull String text, boolean value, @NonNull ToggleGroup group) {
    ToggleButton button = new ToggleButton(text);
    button.getStyleClass().add("toggle-button");
    button.setUserData(value);
    button.setToggleGroup(group);
    return button;
  }

  private void onBookAnswered() {
    booksAnswered.set(bookAnswers.values().stream().allMatch(g -> g.getSelectedToggle() != null));
    creation.setKarmaAllowed(getEnabledBooks().contains(RUNNER_COMPENDIUM));
    fillMetatypes();
    showKind(characterBtn);
  }

  /** Metatypen der gewählten Regelwerke; die bisherige Wahl bleibt, sonst ihr Grundmetatyp. */
  private void fillMetatypes() {
    RuleOptions options = new RuleOptions();
    getEnabledBooks().forEach(code -> options.setBookEnabled(code, true));
    MetatypeData current = metatypeBox.getValue();
    List<MetatypeData> available = MetatypeDataLoader.getAllMetatypes().stream().filter(options::allows).toList();
    metatypeBox.getItems().setAll(available);
    metatypeBox.setValue(current == null ? MetatypeDataLoader.find("Mensch")
        : available.contains(current) ? current : MetatypeDataLoader.find(current.baseName()));
  }

  /** Kürzel der Zusatzbände, für die „Ja“ gewählt ist. */
  public @NonNull Set<String> getEnabledBooks() {
    Set<String> codes = new LinkedHashSet<>();
    bookAnswers.forEach((code, group) -> {
      if (group.getSelectedToggle() != null && Boolean.TRUE.equals(group.getSelectedToggle().getUserData())) {
        codes.add(code);
      }
    });
    return codes;
  }

  private void showKind(@NonNull ToggleButton chosen) {
    for (ToggleButton button : List.of(characterBtn, groupBtn, templateBtn)) {
      button.setSelected(button.equals(chosen));
    }
    show(List.of(booksBox), chosen.equals(characterBtn) && !bookAnswers.isEmpty());
    show(List.of(metatypeLabel, metatypeBox, creationBox), chosen.equals(characterBtn) && booksAnswered.get());
    show(List.of(templateLabel, templateBox), chosen.equals(templateBtn));
    fitWindow();
  }

  /** Metatyp-Kosten in der Einheit der gewählten Erschaffungsart, z.B. „Elf  (30 Karma)“ (ADR-079). */
  private void installMetatypeCells() {
    MetatypeListCell.install(metatypeBox, () -> creation.getMethod().getUnit());
  }

  private void onCreationMethodChanged() {
    installMetatypeCells();
    fitWindow();
  }

  /** Passt das Fenster an den Inhalt an, sonst schiebt eine längere Beschreibung die Buttons aus dem Dialog. */
  private void fitWindow() {
    if (stage != null) {
      Platform.runLater(stage::sizeToScene);
    }
  }

  private static void show(@NonNull List<Node> nodes, boolean visible) {
    for (Node node : nodes) {
      node.setVisible(visible);
      node.setManaged(visible);
    }
  }

  @FXML
  private void onCreate() {
    confirmed = true;
    if (stage != null) {
      stage.close();
    }
  }

  @FXML
  private void onCancel() {
    if (stage != null) {
      stage.close();
    }
  }

  public boolean isConfirmed() {
    return confirmed;
  }

  /** Ob eine leere Schergengruppe angelegt werden soll. */
  public boolean isNpcGroup() {
    return groupBtn.isSelected();
  }

  public @NonNull String getCharacterName() {
    return nameField.getText().trim();
  }

  public @NonNull MetatypeData getSelectedMetatype() {
    return metatypeBox.getValue();
  }

  /** Gewählte Erschaffungsart des neuen Charakters (ADR-079). */
  public @NonNull CreationMethod getCreationMethod() {
    return creation.getMethod();
  }

  /** Gewähltes Startkarma; nur bei {@link CreationMethod#KARMA} von Bedeutung. */
  public int getStartKarma() {
    return creation.getStartKarma();
  }

  /** Gewählte Vorlage, wenn „Vorlagen“ aktiv ist, sonst {@code null}. */
  public @Nullable DocumentTemplate getSelectedTemplate() {
    return templateBtn.isSelected() ? templateBox.getValue() : null;
  }
}
