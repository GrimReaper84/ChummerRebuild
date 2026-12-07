package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleSale;
import de.shalorian.chummer.utils.Numbers;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Dialog „Lebensstil verkaufen“ (GRW S. 312): Kaufpreis, Häkchen „in Eile“, Würfelzahl (2W6, 1W6 in Eile oder ohne
 * SIN-Mensch), ein Wurf zum Bearbeiten und der Erlös (Würfelsumme × 10 % des Kaufpreises). Gilt für den ganzen
 * Lebensstil wie für eine einzelne Kategorie (RK S. 167).
 */
public class LifestyleSaleDialogController {

  @FXML
  private Label priceLabel;
  @FXML
  private CheckBox hurriedBox;
  @FXML
  private Label diceLabel;
  @FXML
  private TextField rollField;
  @FXML
  private Label proceedsLabel;
  @FXML
  private Label errorLabel;

  private @Nullable Stage stage;
  private @Nullable Character character;
  private int price;
  private @Nullable LifestyleSale result;

  public void setStage(@NonNull Stage stage) {
    this.stage = stage;
  }

  /** Belegt den Dialog für einen Verkauf zum Kaufpreis {@code price} vor und würfelt einmal. */
  public void prefill(@NonNull Character character, int price) {
    this.character = character;
    this.price = price;
    priceLabel.setText(Numbers.nuyen(price));
    hurriedBox.selectedProperty().addListener((_, _, _) -> {
      roll();
      update();
    });
    rollField.textProperty().addListener((_, _, _) -> update());
    roll();
    update();
  }

  private int dice() {
    if (character == null) {
      throw new IllegalStateException("prefill fehlt");
    }
    return character.getLifestyleSaleDice(hurriedBox.isSelected());
  }

  private void roll() {
    int sum = 0;
    for (int i = 0; i < dice(); i++) {
      sum += ThreadLocalRandom.current().nextInt(1, 7);
    }
    rollField.setText(String.valueOf(sum));
  }

  /** Würfelsumme aus dem Feld, oder {@code null}, wenn sie mit der Würfelzahl nicht möglich ist. */
  private @Nullable LifestyleSale sale() {
    try {
      return Lifestyle.saleOutcome(price, dice(), Integer.parseInt(rollField.getText().trim()));
    } catch (IllegalArgumentException _) {
      return null;
    }
  }

  private void update() {
    int dice = dice();
    boolean noSin = character != null && character.getLifestyleSaleDice(false) == 1;
    diceLabel.setText(dice + "W6" + (noSin ? " (ohne Handicap SIN-Mensch)" : hurriedBox.isSelected() ? " (in Eile)" : ""));
    LifestyleSale sale = sale();
    proceedsLabel.setText(sale == null ? Numbers.NO_VALUE : Numbers.nuyen(sale.proceeds()));
    errorLabel.setText("");
  }

  @FXML
  private void onRoll() {
    roll();
  }

  @FXML
  private void onOk() {
    LifestyleSale sale = sale();
    if (sale == null) {
      errorLabel.setText("Wurf zwischen %d und %d angeben.".formatted(dice(), dice() * 6));
      return;
    }
    result = sale;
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

  public @NonNull Optional<LifestyleSale> getResult() {
    return Optional.ofNullable(result);
  }
}
