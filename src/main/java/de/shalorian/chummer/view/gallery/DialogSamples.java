package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.ChangeRow;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.SearchField;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.component.dialog.CatalogDialogLayout;
import de.shalorian.chummer.view.component.dialog.ConfirmDialog;
import de.shalorian.chummer.view.component.dialog.DialogStage;
import de.shalorian.chummer.view.component.dialog.Selection;
import de.shalorian.chummer.view.component.dialog.SelectionDialog;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/** Je ein Knopf pro Basisdialog; die Antwort erscheint darunter. */
final class DialogSamples {

  private final @NonNull AppText answer = AppText.small("Noch kein Dialog geöffnet");

  private DialogSamples() {
  }

  static @NonNull List<Node> sections() {
    DialogSamples samples = new DialogSamples();
    return List.of(GallerySupport.section("Dialoge",
        new VBox(12, GallerySupport.row(samples.buttons()), samples.answer)));
  }

  private Node @NonNull [] buttons() {
    return new Node[] {
        AppButton.secondary("Meldung", () -> {
          AppDialogs.message(owner(), Tone.ERROR, "Datei nicht lesbar", "Die Datei ist kein Charakter.");
          show("geschlossen");
        }),
        AppButton.secondary("Rückfrage", () -> show(AppDialogs.confirm(owner(), "Fertigkeitsgruppe auflösen?",
            "Die Fertigkeiten werden danach einzeln gesteigert.", "Gruppe auflösen"))),
        AppButton.secondary("Löschen", () -> show(AppDialogs.confirmDanger(owner(), "Connection entfernen?",
            "Die Connection wird aus dem Charakterbogen entfernt.", "Entfernen"))),
        AppButton.secondary("Eingabe", () -> show(AppDialogs.input(owner(), "Gruppe benennen",
            "Der Name erscheint in der Ausrüstungsliste.", "Bezeichnung", "Einsatzpaket").orElse("abgebrochen"))),
        AppButton.secondary("Aktionen", () -> show(AppDialogs.choose(owner(), "Änderungen speichern?",
            "Der Charakter hat ungespeicherte Änderungen.", List.of("Verwerfen", "Speichern"), Function.identity())
            .orElse("abgebrochen"))),
        AppButton.secondary("Bestätigung mit Auswirkung", () -> show(impact().show(owner()))),
        AppButton.secondary("Warnung", () -> show(new ConfirmDialog("Trotzdem einbauen?", "Einbauen")
            .warning()
            .withText("Die Verfügbarkeit liegt über dem erlaubten Wert.")
            .show(owner()))),
        AppButton.secondary("Bestätigung mit Option", () -> show(new ConfirmDialog("Muster kaufen?", "Kaufen")
            .withText("Preis: " + Numbers.nuyen(50000) + " aus dem Ressourcengeld.")
            .withOption("Gratis (z.B. besetzt oder erbeutet)", "Zählt nicht gegen das Ressourcengeld.")
            .show(owner()))),
        AppButton.secondary("Einzelauswahl", () -> show(describe(single().show(owner())))),
        AppButton.secondary("Mehrfachauswahl", () -> show(describe(multiple().show(owner())))),
        AppButton.secondary("Katalog", this::openCatalog)};
  }

  private static @NonNull ConfirmDialog impact() {
    return new ConfirmDialog("Muster-Implantat entfernen?", "Implantat entfernen")
        .danger()
        .withOverline("Cyberware")
        .withText("Das Implantat wird aus dem Charakterbogen entfernt.")
        .withSource("GRW S. n")
        .withChange(new ChangeRow("Essenz", Numbers.essence(2.5), Numbers.essence(4.5), Tone.ACCENT))
        .withChange(new ChangeRow("Nuyen", Numbers.nuyen(1400), Numbers.nuyen(12400), Tone.ACCENT))
        .withAcknowledgement("Ich habe die Auswirkung gelesen")
        .withStatus("Lässt sich nicht rückgängig machen");
  }

  private static @NonNull SelectionDialog<String> single() {
    return SelectionDialog.single("Spezialisierung wählen",
            List.of("Halbautomatik", "Revolver", "Taser", "Leichte Pistolen"), Function.identity())
        .withOverline("Fertigkeit · Pistolen")
        .withSubtitle("Vorschlag wählen oder eine eigene Bezeichnung eingeben.")
        .withDescription(name -> "Muster-Beschreibung zu " + name)
        .blockedWhen(name -> "Taser".equals(name) ? "Schon gewählt" : null)
        .withCustomEntry("Oder eigene Spezialisierung", "Bezeichnung eingeben…");
  }

  private static @NonNull SelectionDialog<String> multiple() {
    return SelectionDialog.multiple("Optionen wählen",
            List.of("Sichtvergrößerung", "Restlichtverstärkung", "Infrarotsicht", "Blitzkompensation"),
            Function.identity(), 3)
        .withConfirmLabel("Einbauen");
  }

  private static @NonNull CatalogDialogLayout catalog() {
    CatalogDialogLayout layout = new CatalogDialogLayout();
    layout.setIcon(FontAwesomeSolid.MICROCHIP);
    layout.setTitle("Implantat hinzufügen");
    layout.setSubtitle("Katalog durchsuchen, Grad festlegen und Auswirkung prüfen.");
    ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList("Alle", "Kopfware"));
    category.setValue("Alle");
    layout.getFilters().addAll(new SearchField("Katalog durchsuchen…"), category, new CheckBox("Nur bezahlbar"));
    ListView<String> items = new ListView<>(FXCollections.observableArrayList("Muster-Implantat", "Muster-Auge"));
    items.getSelectionModel().selectFirst();
    items.setPrefHeight(340);
    layout.getList().add(items);
    ComboBox<String> grade = new ComboBox<>(FXCollections.observableArrayList("Standard", "Alphaware"));
    grade.setValue("Standard");
    layout.getDetail().addAll(AppText.section("Muster-Implantat"), new Badge("Verf. 12V", Tone.WARNING),
        AppText.body("Beschreibung in eigenen Worten."), new FormField("Grad", grade),
        new FormField("Stufe", InputSamples.liveStepper()));
    layout.getImpact().addAll(
        new ChangeRow("Nuyen", Numbers.nuyen(12400), Numbers.nuyen(1400), Tone.ACCENT),
        new ChangeRow("Essenz", Numbers.essence(4.5), Numbers.essence(2.5), Tone.ACCENT));
    layout.setStatus("2 Einträge");
    return layout;
  }

  private void openCatalog() {
    CatalogDialogLayout layout = catalog();
    DialogStage stage = new DialogStage(owner(), layout.getTitle(), layout);
    AppButton confirm = AppButton.primary("Hinzufügen", stage::close);
    confirm.setDefaultButton(true);
    layout.getActions().addAll(AppButton.secondary("Abbrechen", stage::close),
        AppButton.add("Hinzufügen und weiter", GallerySupport::nothing), confirm);
    stage.showAndWait();
    show("geschlossen");
  }

  private static @NonNull String describe(@NonNull Optional<Selection<String>> choice) {
    return choice.map(selection -> selection.custom() == null ? String.join(", ", selection.options())
        : "eigener Eintrag „" + selection.custom() + "“").orElse("abgebrochen");
  }

  private @Nullable Window owner() {
    return answer.getScene() == null ? null : answer.getScene().getWindow();
  }

  private void show(boolean confirmed) {
    show(confirmed ? "bestätigt" : "abgebrochen");
  }

  private void show(@NonNull String text) {
    answer.setText("Antwort: " + text);
  }
}
