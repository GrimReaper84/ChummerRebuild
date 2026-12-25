package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.App;
import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.LogEntry;
import de.shalorian.chummer.model.character.equipment.Equipment;
import de.shalorian.chummer.model.character.option.RuleOptions;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.ChangeRow;
import de.shalorian.chummer.view.component.Notices;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.component.dialog.ConfirmDialog;
import de.shalorian.chummer.view.dialog.CatalogSelectDialogController;
import de.shalorian.chummer.view.dialog.DialogButtons;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.grid.GridSupport;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.css.PseudoClass;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Gemeinsame Dienste aller Tabs des Charakterbogens: Dialoge im App-Stil, Hinweise, Ja/Nein-Abfragen und die
 * Karrieremodus-Abbuchung von Karma bzw. Nuyen samt Bestätigung und Log-Eintrag. Erreichbar über
 * {@link CharacterTabHost#services()}.
 */
public final class TabServices {

  private static final int DIALOG_ICON_SIZE = 28;
  private static final PseudoClass BLOCKED = PseudoClass.getPseudoClass("blocked");

  private final @NonNull Supplier<Window> owner;
  private final @NonNull Runnable onLogChanged;
  private final @NonNull Supplier<@Nullable RuleOptions> ruleOptions;
  private final @NonNull UndoHistory undoHistory = new UndoHistory();

  /**
   * @param owner        liefert das Fenster des Charakterbogens; wird erst beim Öffnen eines Dialogs abgefragt,
   *                     weil die Szene bei der Initialisierung noch nicht steht
   * @param onLogChanged wird nach jeder Abbuchung aufgerufen (Log- und Guthabenanzeige nachziehen)
   * @param ruleOptions  Regel-Einstellungen des offenen Charakters ({@code null} ohne Charakter); Auswahldialoge
   *                     blenden damit Einträge aus abgeschalteten Regelwerken aus
   */
  public TabServices(@NonNull Supplier<Window> owner, @NonNull Runnable onLogChanged,
      @NonNull Supplier<@Nullable RuleOptions> ruleOptions) {
    this.owner = owner;
    this.onLogChanged = onLogChanged;
    this.ruleOptions = ruleOptions;
  }

  /**
   * Lädt ein Dialog-FXML und richtet die zugehörige modale Stage (Titel, Modality, Stylesheet) ein. Der Aufrufer
   * holt sich den Controller über {@code dialog.loader().getController()}, verdrahtet ihn und ruft
   * {@code dialog.stage().showAndWait()} auf.
   */
  public @NonNull DialogHandle openDialog(@NonNull String fxmlName, @NonNull String title)
      throws IOException {
    FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(App.class.getResource(fxmlName)));
    Parent root = loader.load();
    RuleOptions options = ruleOptions.get();
    // zentral, damit kein Auswahldialog den Regelwerk-Filter vergisst (ADR-061)
    if (options != null && loader.getController() instanceof CatalogSelectDialogController<?> catalog) {
      catalog.setRuleOptions(options);
    }

    Stage dialogStage = new Stage();
    dialogStage.setTitle(title);
    dialogStage.initModality(Modality.WINDOW_MODAL);
    dialogStage.initOwner(owner.get());
    dialogStage.setResizable(false);
    Scene scene = new Scene(root);
    scene.getStylesheets()
        .add(Objects.requireNonNull(App.class.getResource("style.css")).toExternalForm());
    dialogStage.setScene(scene);

    return new DialogHandle(loader, dialogStage);
  }

  /**
   * Passt einen {@link Alert} oder {@link TextInputDialog} an die App an: hängt {@code style.css} an (sonst rendert die
   * {@code DialogPane} im Standard-Theme „Modena“) und ersetzt das eingebaute Java-Symbol durch ein Font-Awesome-Icon in
   * der Akzentfarbe: Stift für Eingaben, Fragezeichen für Rückfragen, Dreieck für Warnungen, Kreis für Fehler und
   * Hinweise.
   */
  public static void applyDialogStyle(@NonNull Dialog<?> dialog) {
    dialog.getDialogPane().getStylesheets()
        .add(Objects.requireNonNull(App.class.getResource("style.css")).toExternalForm());
    dialog.setGraphic(dialogIconNode(dialogIcon(dialog)));
  }

  /** Font-Awesome-Icon in der Akzentfarbe für den Kopf eines Dialogs. */
  private static @NonNull FontIcon dialogIconNode(@NonNull Ikon ikon) {
    FontIcon icon = new FontIcon(ikon);
    icon.setIconSize(DIALOG_ICON_SIZE);
    icon.getStyleClass().add("dialog-icon");
    return icon;
  }

  private static @NonNull Ikon dialogIcon(@NonNull Dialog<?> dialog) {
    if (!(dialog instanceof Alert alert)) {
      return FontAwesomeSolid.PEN;
    }
    return switch (alert.getAlertType()) {
      case CONFIRMATION -> FontAwesomeSolid.QUESTION_CIRCLE;
      case WARNING -> FontAwesomeSolid.EXCLAMATION_TRIANGLE;
      case ERROR -> FontAwesomeSolid.EXCLAMATION_CIRCLE;
      case INFORMATION, NONE -> FontAwesomeSolid.INFO_CIRCLE;
    };
  }

  /** Setzt Stil, Icon und Besitzerfenster eines Alerts bzw. Eingabedialogs. */
  private void prepare(@NonNull Dialog<?> dialog) {
    applyDialogStyle(dialog);
    dialog.initOwner(owner.get());
  }

  public void showDialogLoadError() {
    Notices.error(owner.get(), "Fehler", "Der Dialog konnte nicht geöffnet werden.");
  }

  /** Das Fenster des Charakterbogens, z.B. als Besitzer der Dialoge aus {@code view.component.dialog}. */
  public @NonNull Window owner() {
    return owner.get();
  }

  /** Erfolgsmeldung unten rechts, z.B. nach einem Export; auch ohne offenen Charakter nutzbar. */
  public static void inform(@NonNull Window owner, @NonNull String title, @NonNull String text) {
    Notices.inform(owner, title, text);
  }

  /**
   * Sperrt {@code button} sichtbar ({@code :blocked}, nicht {@code setDisable}, damit der Tooltip bleibt) mit dem Grund
   * als Tooltip; ein Klick nennt ihn als Hinweis mit dem Titel {@code title} (Projektregel „Gesperrt immer mit Grund“).
   */
  public void block(@NonNull Button button, @NonNull String title, @NonNull String reason) {
    button.pseudoClassStateChanged(BLOCKED, true);
    button.setTooltip(new Tooltip(reason));
    button.setOnAction(_ -> warn(title, reason + "."));
  }

  /**
   * Rückfrage vor einem Kauf bei der Erschaffung (zählt gegen das Ressourcengeld) mit dem Haken „Gratis“ für besetzte
   * oder erbeutete Unterkünfte (ADR-089). Im Spielleiter-Modus ohne Rückfrage bezahlt: dessen Gratis-Anteile
   * (ADR-070) übernehmen das.
   *
   * @param title   Frage, z.B. „Lebensstil ausbauen?“
   * @param confirm Knopftext, z.B. „Ausbauen“
   * @param change  Zeile „vorher → nachher“, z.B. der Kaufpreis
   */
  public @NonNull SpendChoice confirmCreationPurchase(@NonNull Character c, @NonNull String title,
      @NonNull String confirm, int price, @NonNull ChangeRow change) {
    if (c.isGmMode()) {
      return SpendChoice.PAY;
    }
    ConfirmDialog dialog = new ConfirmDialog(title, confirm)
        .withText("Preis: %s aus dem Ressourcengeld.".formatted(Numbers.nuyen(price)))
        .withChange(change)
        .withOption("Gratis (z.B. besetzt oder erbeutet)", "Zählt nicht gegen das Ressourcengeld.");
    if (!dialog.show(owner())) {
      return SpendChoice.CANCEL;
    }
    return dialog.isOptionSelected() ? SpendChoice.FREE : SpendChoice.PAY;
  }

  /** Weicher Hinweis unten rechts (Projektregeln Abschnitt 8). */
  public void warn(@NonNull String title, @NonNull String text) {
    Notices.warn(owner.get(), title, text);
  }

  /** Ja/Nein-Dialog im App-Stil; {@code true} nur bei "Ja". */
  public boolean confirmYesNo(@NonNull String title, @NonNull String header,
      @NonNull String content) {
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, content, DialogButtons.YES, DialogButtons.NO);
    prepare(confirm);
    confirm.setTitle(title);
    confirm.setHeaderText(header);
    return confirm.showAndWait().filter(btn -> btn == DialogButtons.YES).isPresent();
  }

  /**
   * Knopf „Verkaufen“ für eine Werkzeugleiste (nur Karrieremodus sichtbar, GRW S. 358): aktiv, solange {@code selection}
   * einen verkaufbaren Gegenstand liefert; nach dem Verkauf entfernt {@code removeAndRebuild} ihn und baut neu auf.
   *
   * @param selectionChanged Auswahl, bei deren Änderung der Knopf neu prüft
   * @param selection        der gewählte verkaufbare Gegenstand, sonst {@code null}
   */
  public <T> @NonNull Button sellButton(@NonNull Character c, @NonNull String tooltip,
      @NonNull ObservableValue<?> selectionChanged, @NonNull Supplier<@Nullable T> selection,
      @NonNull Function<T, String> name, @NonNull ToIntFunction<T> price, @NonNull Consumer<T> removeAndRebuild) {
    Button button = GridSupport.iconTextButton("Verkaufen", FontAwesomeSolid.HAND_HOLDING_USD, tooltip);
    button.setVisible(c.isCreated());
    button.setManaged(c.isCreated());
    button.disableProperty().bind(Bindings.createBooleanBinding(() -> selection.get() == null, selectionChanged));
    button.setOnAction(_ -> {
      T item = selection.get();
      if (item != null && sell(c, name.apply(item), price.applyAsInt(item))) {
        removeAndRebuild.accept(item);
      }
    });
    return button;
  }

  /**
   * Verkauf im Karrieremodus (GRW S. 358): fragt den Erlös in einem Zahlenfeld ab (nur ganze Nuyen ab 0), vorbelegt mit
   * {@value Equipment#SALE_PERCENT} % des Originalpreises, und bucht ihn als Verkauf ins Nuyen-Log. Den Gegenstand
   * entfernt der Aufrufer danach.
   *
   * @return true, wenn verkauft (gebucht) wurde
   */
  public boolean sell(@NonNull Character c, @NonNull String itemName, int originalPrice) {
    Spinner<Integer> proceeds = new Spinner<>(0, Integer.MAX_VALUE, Equipment.saleBasePrice(originalPrice), 10);
    proceeds.setEditable(true);
    TextField editor = proceeds.getEditor();
    editor.setTextFormatter(new TextFormatter<String>(change ->
        change.getControlNewText().matches("\\d{0,9}") ? change : null));
    Label hint = new Label("Grundpreis %d %% des Originalpreises; den Erlös bestimmt die Probe auf Verhandlung + "
        .formatted(Equipment.SALE_PERCENT) + "Charisma (GRW S. 358).");
    hint.setWrapText(true);
    Dialog<Integer> dialog = new Dialog<>();
    prepare(dialog);
    dialog.setTitle("Verkaufen");
    dialog.setHeaderText(itemName + " verkaufen (Originalpreis " + SpendCurrency.NUYEN.formatAmount(originalPrice)
        + ")");
    dialog.getDialogPane().setContent(new VBox(8, new Label("Erlös in ¥:"), proceeds, hint));
    dialog.getDialogPane().getButtonTypes().setAll(DialogButtons.OK, DialogButtons.CANCEL);
    // Der Editor übernimmt Getipptes erst beim Bestätigen; deshalb den Text lesen, nicht den Wert des Spinners.
    dialog.setResultConverter(button -> button != DialogButtons.OK ? null
        : editor.getText().isEmpty() ? 0 : Integer.parseInt(editor.getText()));
    Optional<Integer> answer = dialog.showAndWait();
    if (answer.isEmpty()) {
      return false;
    }
    bookNuyen(c, LogCategory.SALE, itemName + " verkauft", answer.get());
    return true;
  }

  /** Verlauf für „Rückgängig“ (nur diese Sitzung). */
  public @NonNull UndoHistory undoHistory() {
    return undoHistory;
  }

  /**
   * Bucht Karma mit heutigem Datum, siehe {@link #book(Character, SpendCurrency, LogEntry)}.
   *
   * @param amount Betrag mit Vorzeichen (Ausgabe negativ)
   */
  public void bookKarma(@NonNull Character c, @NonNull LogCategory category, @NonNull String label, int amount) {
    bookKarma(c, new LogEntry(label, amount, LocalDate.now(ZoneId.systemDefault()), category));
  }

  /** Bucht einen fertigen Karma-Eintrag (z.B. aus dem Dialog für manuelle Einträge). */
  public void bookKarma(@NonNull Character c, @NonNull LogEntry entry) {
    book(c, SpendCurrency.KARMA, entry);
  }

  /** Wie {@link #bookKarma(Character, LogCategory, String, int)} für Nuyen. */
  public void bookNuyen(@NonNull Character c, @NonNull LogCategory category, @NonNull String label, int amount) {
    bookNuyen(c, new LogEntry(label, amount, LocalDate.now(ZoneId.systemDefault()), category));
  }

  /** Bucht einen fertigen Nuyen-Eintrag. */
  public void bookNuyen(@NonNull Character c, @NonNull LogEntry entry) {
    book(c, SpendCurrency.NUYEN, entry);
  }

  /**
   * Einzige Stelle, an der Karma bzw. Nuyen gebucht wird: merkt den Stand vor der Buchung für Rückgängig, hängt den
   * Eintrag an und lässt Log und Guthaben nachziehen. Aufrufer buchen, BEVOR sie den Charakter ändern.
   */
  private void book(@NonNull Character c, @NonNull SpendCurrency currency, @NonNull LogEntry entry) {
    undoHistory.record(c, entry, currency);
    if (currency == SpendCurrency.KARMA) {
      c.addKarmaEntry(entry);
    } else {
      c.addNuyenEntry(entry);
    }
    onLogChanged.run();
  }

  /**
   * Bucht einen Karrieremodus-Kauf vom Karma-Guthaben ab (Guthabenprüfung, Bestätigung, Log-Eintrag).
   *
   * @return true, wenn NICHT gebucht wurde — der Aufrufer bricht dann den Kauf ab
   */
  public boolean karmaChargeFailed(@NonNull Character c, @NonNull LogCategory category, @NonNull String label,
      int karmaCost) {
    return karmaChargeFailed(c, category, label, karmaCost, null);
  }

  /**
   * Wie {@link #karmaChargeFailed(Character, LogCategory, String, int)} mit einem Zusatzhinweis (z.B. „löst die Gruppe
   * auf“), der vor dem Kostentext steht; ein Dialog statt zweier.
   */
  public boolean karmaChargeFailed(@NonNull Character c, @NonNull LogCategory category, @NonNull String label,
      int karmaCost, @Nullable String extraWarning) {
    return chargeFailed(c, SpendCurrency.KARMA, category, label, karmaCost, c.getKarmaTotal(), extraWarning);
  }

  /**
   * Gegenstück zu {@link #karmaChargeFailed} für Nuyen-Käufe im Karrieremodus (Cyberware, Rüstung; Muster des
   * C#-Originals: Guthabenprüfung, Log-Eintrag, sonst Abbruch mit Hinweis).
   *
   * @return true, wenn NICHT gebucht wurde — der Aufrufer bricht dann den Kauf ab
   */
  public boolean nuyenChargeFailed(@NonNull Character c, @NonNull String label, int nuyenCost) {
    return nuyenChargeFailed(c, LogCategory.PURCHASE, label, nuyenCost);
  }

  /**
   * Kauf auf einer Ausrüstungsseite (Cyberware, Waffen, Rüstung, Ausrüstung, Fahrzeuge): bei der Erschaffung zählt
   * der Preis nur gegen das Ressourcengeld, im Karrieremodus wird er nach Bestätigung als „Kauf: {@code label}“
   * abgebucht.
   *
   * @return true, wenn der Kauf abgebrochen wurde
   */
  public boolean purchaseFailed(@NonNull Character c, @NonNull String label, int nuyenCost) {
    return c.isCreated() && nuyenChargeFailed(c, "Kauf: " + label, nuyenCost);
  }

  /**
   * Rückfrage vor dem Entfernen von Gekauftem; im Karrieremodus mit dem Hinweis, dass bezahlte Nuyen verloren sind
   * (Verkaufen ist der Weg mit Erlös).
   *
   * @param text  was entfernt wird, als Satz mit Punkt
   * @param label Beschriftung des Bestätigungsknopfs, z.B. „Entfernen“
   */
  public boolean confirmRemoval(@NonNull Character c, @NonNull String title, @NonNull String text,
      @NonNull String label) {
    return AppDialogs.confirmDanger(owner(), title,
        c.isCreated() ? text + " Bezahlte Nuyen werden nicht erstattet." : text, label);
  }

  /** Wie {@link #nuyenChargeFailed(Character, String, int)}, mit eigener Art (z.B. Lebensstil). */
  public boolean nuyenChargeFailed(@NonNull Character c, @NonNull LogCategory category, @NonNull String label,
      int nuyenCost) {
    return chargeFailed(c, SpendCurrency.NUYEN, category, label, nuyenCost, c.getNuyenTotal(), null);
  }

  /**
   * Gemeinsamer Ablauf aller Karrieremodus-Käufe: Bestätigung einholen und einen negativen Log-Eintrag buchen. Im Dialog
   * lässt sich der Kauf gratis buchen (z.B. Belohnung des Spielleiters): dann ein Eintrag mit 0 und demselben Text,
   * damit das Protokoll zeigt, was dazukam, und Rückgängig greift (ADR-071). Bei zu wenig Guthaben geht nur gratis.
   * Im Spielleiter-Modus (ADR-060) ohne Dialog immer mit 0 gebucht; nur ein Zusatzhinweis wird noch bestätigt.
   *
   * @return true, wenn NICHT gekauft werden soll (abgebrochen)
   */
  private boolean chargeFailed(@NonNull Character c, @NonNull SpendCurrency currency, @NonNull LogCategory category,
      @NonNull String label, int cost, int available, @Nullable String extraWarning) {
    int amount;
    if (c.isGmMode()) {
      if (extraWarning != null && !confirmYesNo("Spielleiter-Modus", label, extraWarning)) {
        return true;
      }
      amount = 0;
    } else {
      SpendChoice choice = confirmSpend(currency, label, cost, available, extraWarning);
      if (choice == SpendChoice.CANCEL) {
        return true;
      }
      amount = choice == SpendChoice.FREE ? 0 : -cost;
    }
    book(c, currency, new LogEntry(label, amount, LocalDate.now(ZoneId.systemDefault()), category));
    return false;
  }

  /**
   * Bestätigungsdialog für einen Karrieremodus-Kauf mit dem Haken „Gratis“; {@code extraWarning} wird dem Kostentext
   * vorangestellt. Reicht das Guthaben nicht, ist „OK“ erst mit dem Haken frei.
   */
  private @NonNull SpendChoice confirmSpend(@NonNull SpendCurrency currency, @NonNull String label, int cost,
      int available, @Nullable String extraWarning) {
    boolean affordable = available >= cost;
    String prefix = extraWarning == null ? "" : extraWarning + "\n\n";
    String paidText = prefix + (affordable
        ? currency.formatAmount(cost) + " ausgeben?\n\n" + currency.formatRemaining(available - cost)
        : "Nicht genug " + currency.getDisplayName() + " (benötigt " + currency.formatAmount(cost) + ").");
    String freeText = prefix + "Wird mit " + currency.formatAmount(0) + " im Protokoll gebucht.";
    Label text = new Label(paidText);
    text.setWrapText(true);
    CheckBox free = new CheckBox("Gratis (z.B. Belohnung des Spielleiters)");
    free.selectedProperty().addListener((_, _, on) -> text.setText(on ? freeText : paidText));
    Dialog<SpendChoice> dialog = new Dialog<>();
    prepare(dialog);
    dialog.setGraphic(dialogIconNode(FontAwesomeSolid.QUESTION_CIRCLE));
    dialog.setTitle(currency.getDisplayName() + " ausgeben");
    dialog.setHeaderText(label);
    dialog.getDialogPane().setContent(new VBox(12, text, free));
    dialog.getDialogPane().getButtonTypes().setAll(DialogButtons.OK, DialogButtons.CANCEL);
    if (!affordable) {
      dialog.getDialogPane().lookupButton(DialogButtons.OK).disableProperty().bind(free.selectedProperty().not());
    }
    dialog.setResultConverter(button -> button != DialogButtons.OK ? SpendChoice.CANCEL
        : free.isSelected() ? SpendChoice.FREE : SpendChoice.PAY);
    return dialog.showAndWait().orElse(SpendChoice.CANCEL);
  }
}
