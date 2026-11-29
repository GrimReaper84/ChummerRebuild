package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleArrears;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.converter.LifestyleGradeStringConverter;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Dialog „Monat nicht voll bezahlt“ für den erweiterten Lebensstil (RK S. 168): gezahlter Betrag, daraus bezahlte und
 * unbezahlte LP und die Würfel der Spielleitung, ein Wurf (Erfolge editierbar) und je Kategorie die neue Stufe; jeder
 * Erfolg kostet 1 LP.
 */
public class LifestyleArrearsDialogController {

  private static final int SUCCESS_MIN = 5;
  private static final double LABEL_WIDTH = 120;

  @FXML
  private TextField paidField;
  @FXML
  private Label calculationLabel;
  @FXML
  private TextField successesField;
  @FXML
  private VBox categoryBox;
  @FXML
  private Label errorLabel;

  private final Map<LifestyleCategory, ComboBox<LifestyleGrade>> targetBoxes = new EnumMap<>(LifestyleCategory.class);
  private @Nullable Stage stage;
  private @Nullable Character character;
  private @Nullable LifestyleArrearsResult result;

  public void setStage(@NonNull Stage stage) {
    this.stage = stage;
  }

  /** Baut die Kategorien des Lebensstils von {@code character} und rechnet für 0 ¥. */
  public void prefill(@NonNull Character character) {
    this.character = character;
    Lifestyle lifestyle = character.getEquipment().getLifestyle();
    for (LifestyleCategory category : LifestyleCategory.values()) {
      LifestyleGrade grade = lifestyle.getGrade(category);
      ComboBox<LifestyleGrade> box = new ComboBox<>();
      box.getItems().setAll(LifestyleGrade.forCategory(category).stream()
          .filter(g -> g.getPoints() < grade.getPoints() || g == grade).toList());
      box.setConverter(new LifestyleGradeStringConverter());
      box.setValue(grade);
      box.setDisable(box.getItems().size() == 1);
      box.valueProperty().addListener((_, _, _) -> errorLabel.setText(""));
      targetBoxes.put(category, box);
      Label name = new Label(category.getDisplayName() + ":");
      name.setMinWidth(LABEL_WIDTH);
      HBox line = new HBox(8, name, box);
      line.setAlignment(Pos.CENTER_LEFT);
      categoryBox.getChildren().add(line);
    }
    paidField.setText("0");
    paidField.textProperty().addListener((_, _, _) -> updateCalculation());
    successesField.setText("0");
    updateCalculation();
  }

  private int paid() {
    try {
      return Math.max(0, Integer.parseInt(paidField.getText().trim()));
    } catch (NumberFormatException _) {
      return 0;
    }
  }

  private @NonNull LifestyleArrears arrears() {
    return requireCharacter().getEquipment().getLifestyle().arrearsOutcome(paid());
  }

  private @NonNull Character requireCharacter() {
    if (character == null) {
      throw new IllegalStateException("prefill fehlt");
    }
    return character;
  }

  private void updateCalculation() {
    LifestyleArrears a = arrears();
    calculationLabel.setText("Bezahlt %s: %d LP gedeckt, %d LP offen → %d Würfel; Schuld %s.".formatted(
        Numbers.nuyen(a.paid()), a.paidPoints(), a.unpaidPoints(), a.dice(), Numbers.nuyen(a.debtAdded())));
    errorLabel.setText("");
  }

  @FXML
  private void onRoll() {
    int dice = arrears().dice();
    int successes = 0;
    for (int i = 0; i < dice; i++) {
      if (ThreadLocalRandom.current().nextInt(1, 7) >= SUCCESS_MIN) {
        successes++;
      }
    }
    successesField.setText(String.valueOf(successes));
  }

  @FXML
  private void onOk() {
    int successes;
    try {
      successes = Integer.parseInt(successesField.getText().trim());
    } catch (NumberFormatException _) {
      errorLabel.setText("Erfolge als Zahl angeben.");
      return;
    }
    LifestyleArrears a = arrears();
    if (a.unpaidPoints() == 0) {
      errorLabel.setText("Der Betrag deckt alle LP; dafür „Monat bezahlen“ nutzen.");
      return;
    }
    if (successes < 0 || successes > a.dice()) {
      errorLabel.setText("Erfolge zwischen 0 und %d angeben.".formatted(a.dice()));
      return;
    }
    Lifestyle lifestyle = requireCharacter().getEquipment().getLifestyle();
    Map<LifestyleCategory, LifestyleGrade> targets = new EnumMap<>(LifestyleCategory.class);
    targetBoxes.forEach((category, box) -> {
      LifestyleGrade target = box.getValue();
      if (target != null && target != lifestyle.getGrade(category)) {
        targets.put(category, target);
      }
    });
    String problem = requireCharacter().getArrearsLoweringProblem(successes, targets);
    if (problem != null) {
      errorLabel.setText(problem + ".");
      return;
    }
    result = new LifestyleArrearsResult(a, successes, targets);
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

  public @NonNull Optional<LifestyleArrearsResult> getResult() {
    return Optional.ofNullable(result);
  }
}
