package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.grid.GridSupport.iconTextButton;
import static de.shalorian.chummer.view.grid.GridSupport.useIcon;
import static de.shalorian.chummer.view.grid.StyleClasses.STYLE_BTN_SECONDARY;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.LifestyleSaleDialogController;
import java.io.IOException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import org.tbee.javafx.scene.layout.MigPane;

/**
 * Permanenter Kauf im Lebensstil-Bereich (ADR-078): der ganze Lebensstil (GRW S. 312) und im erweiterten Modus einzelne
 * Kategorien (RK S. 167). Bei der Erschaffung zählt der Kauf gegen das Ressourcengeld und lässt sich zurücknehmen; in der
 * Karriere wird er gebucht und lässt sich ab Mittelschicht mit Würfeln verkaufen.
 */
final class LifestylePermanentSection {

  private final @NonNull CharacterTabHost host;
  private final @NonNull Lifestyle lifestyle;
  private final @NonNull Runnable onChanged;

  /**
   * @param lifestyle der angezeigte Lebensstil
   * @param onChanged baut den Lebensstil-Bereich neu und meldet geänderte Kosten
   */
  LifestylePermanentSection(@NonNull CharacterTabHost host, @NonNull Lifestyle lifestyle, @NonNull Runnable onChanged) {
    this.host = host;
    this.lifestyle = lifestyle;
    this.onChanged = onChanged;
  }

  /** Zeile „Permanent:“ mit Kauf, Rücknahme bzw. Verkauf des ganzen Lebensstils; nächste freie Zeile. */
  int addPermanentRow(@NonNull MigPane grid, int row, @NonNull Character character) {
    HBox box = new HBox(8);
    box.setAlignment(Pos.CENTER_LEFT);
    if (lifestyle.isPermanent()) {
      box.getChildren().add(new Label("gekauft für " + Numbers.nuyen(lifestyle.getPurchasePrice())));
      box.getChildren().add(character.isCreated()
          ? saleButton(character, "Verkaufen", "Lebensstil „%s“".formatted(lifestyle.getName()),
              lifestyle.getPurchasePrice(), lifestyle.getSaleProblem(), lifestyle::sell)
          : cancelButton("Kauf zurücknehmen", lifestyle::cancelPermanent));
    } else {
      int price = lifestyle.getPermanentPrice();
      Button buy = iconTextButton("Permanent kaufen", FontAwesomeSolid.KEY,
          "100 Monatskosten: %s; danach keine Monatskosten mehr (GRW S. 312)".formatted(Numbers.nuyen(price)));
      String problem = lifestyle.getPermanentProblem();
      if (problem != null) {
        block(buy, problem);
      } else {
        buy.setOnAction(_ -> buy(character, "Lebensstil „%s“ permanent gekauft".formatted(lifestyle.getName()), price,
            lifestyle::buyPermanent));
      }
      box.getChildren().add(buy);
    }
    StreetGearTabBuilder.addLifestyleRow(grid, row, "Permanent:", box);
    return row + 1;
  }

  /**
   * Knopf hinter einer Kategorie (nur erweitert, RK S. 167): kaufen mit Preis im Tooltip; gekauft ein Schloss mit Preis
   * und Rücknahme (Erschaffung) bzw. Verkauf (Karriere).
   */
  @NonNull Node categoryControl(@NonNull Character character, @NonNull LifestyleCategory category) {
    Integer bought = lifestyle.getPermanentCategories().get(category);
    if (bought != null) {
      Label lock = new Label();
      lock.setGraphic(new FontIcon(FontAwesomeSolid.LOCK));
      lock.setTooltip(new Tooltip("Permanent gekauft für %s (RK S. 167)".formatted(Numbers.nuyen(bought))));
      Button action = character.isCreated()
          ? saleButton(character, null, "%s (%s)".formatted(category.getDisplayName(), lifestyle.getName()), bought,
              lifestyle.getCategorySaleProblem(category), () -> lifestyle.sellCategory(category))
          : cancelButton(null, () -> lifestyle.cancelPermanentCategory(category));
      HBox box = new HBox(6, lock, action);
      box.setAlignment(Pos.CENTER_LEFT);
      return box;
    }
    int price = lifestyle.getCategoryPrice(category);
    Button buy = new Button("Permanent kaufen");
    buy.getStyleClass().add(STYLE_BTN_SECONDARY);
    useIcon(buy, FontAwesomeSolid.KEY);
    buy.setTooltip(new Tooltip("Permanent kaufen: %s; danach zählen ihre LP nicht mehr zu den Monatskosten (RK S. 167)"
        .formatted(Numbers.nuyen(price))));
    String problem = lifestyle.getCategoryPermanentProblem(category);
    if (problem != null) {
      block(buy, problem);
    } else {
      buy.setOnAction(_ -> buy(character, "Lebensstil „%s“: %s permanent gekauft".formatted(lifestyle.getName(),
          category.getDisplayName()), price, () -> lifestyle.buyPermanentCategory(category)));
    }
    return buy;
  }

  /**
   * Kauft: bei der Erschaffung nach Rückfrage mit Preis (zählt gegen das Ressourcengeld), in der Karriere über die
   * Buchung vor der Änderung (Rückgängig, ADR-058).
   */
  private void buy(@NonNull Character character, @NonNull String label, int price, @NonNull Runnable apply) {
    if (character.isCreated()) {
      if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, price)) {
        return;
      }
    } else if (!host.services().confirmYesNo("Lebensstil", label.replace("gekauft", "kaufen") + "?",
        "Preis: %s aus dem Ressourcengeld.".formatted(Numbers.nuyen(price)))) {
      return;
    }
    apply.run();
    onChanged.run();
  }

  /**
   * Knopf mit Icon: mit Text für die Zeile „Permanent:“ ({@code iconTextButton}), ohne Text kompakt hinter einer
   * Kategorie ({@code useIcon}, der Tooltip ersetzt den Text).
   */
  private static @NonNull Button actionButton(@Nullable String text, @NonNull Ikon icon, @NonNull String tooltip) {
    if (text != null) {
      return iconTextButton(text, icon, tooltip);
    }
    Button button = new Button(tooltip);
    button.getStyleClass().add(STYLE_BTN_SECONDARY);
    useIcon(button, icon);
    return button;
  }

  private @NonNull Button cancelButton(@Nullable String text, @NonNull Runnable cancel) {
    Button button = actionButton(text, FontAwesomeSolid.UNDO, "Kauf zurücknehmen (bei der Erschaffung ohne Kosten)");
    button.setOnAction(_ -> {
      cancel.run();
      onChanged.run();
    });
    return button;
  }

  /**
   * Verkaufen (Karriere, GRW S. 312): Dialog mit Würfeln; der Erlös wird vor der Änderung gebucht (Rückgängig).
   *
   * @param text    Beschriftung, {@code null} für einen Icon-Knopf in einer Zeile
   * @param problem Grund gegen den Verkauf (sperrt den Knopf) oder {@code null}
   */
  private @NonNull Button saleButton(@NonNull Character character, @Nullable String text, @NonNull String what,
      int price, @Nullable String problem, @NonNull Runnable sell) {
    Button button = actionButton(text, FontAwesomeSolid.HAND_HOLDING_USD,
        "Verkaufen: Würfelsumme × 10 %% von %s (GRW S. 312)".formatted(Numbers.nuyen(price)));
    if (problem != null) {
      block(button, problem);
    } else {
      button.setOnAction(_ -> openSaleDialog(character, what, price, sell));
    }
    return button;
  }

  private void openSaleDialog(@NonNull Character character, @NonNull String what, int price, @NonNull Runnable sell) {
    try {
      DialogHandle dialog = host.services().openDialog("LifestyleSaleDialog.fxml", what + " verkaufen");
      LifestyleSaleDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.prefill(character, price);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(sale -> {
        host.services().bookNuyen(character, LogCategory.SALE, "%s verkauft (%dW6, Wurf %d)".formatted(what,
            sale.dice(), sale.roll()), sale.proceeds());
        sell.run();
        onChanged.run();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void block(@NonNull Button button, @NonNull String reason) {
    host.services().block(button, "Lebensstil", reason);
  }
}
