package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.SearchField;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.StepperState;
import de.shalorian.chummer.view.grid.IntegerSpinner;
import de.shalorian.chummer.view.tab.IncrementWiring;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.jspecify.annotations.NonNull;

/** Muster der Eingabe-Bausteine: Stepper, Felder, Suche und die Standard-Controls im neuen Stil. */
final class InputSamples {

  private InputSamples() {
  }

  static @NonNull List<Node> sections() {
    return List.of(
        GallerySupport.section("Stepper (bedienbar, aktiv, gesperrt mit Grund, „−“ mit eigenem Grund, ungültig)",
            GallerySupport.row(liveStepper(), stepper(StepperState.of(5, 0, 6)),
            stepper(new StepperState(3, 0, 6, "Nicht genug Karma (8 nötig, 5 vorhanden)")),
            stepper(new StepperState(10, 10, Integer.MAX_VALUE, null, "Mindestens eine Packung bleibt")),
            stepper(StepperState.of(8, 0, 6)))),
        GallerySupport.section("Stepper mit Kosten (IncrementWiring)", wiredStepper()),
        GallerySupport.section("Felder", GallerySupport.row(fields())),
        GallerySupport.section("Weitere Eingaben", GallerySupport.row(otherInputs())));
  }

  static @NonNull Stepper liveStepper() {
    Stepper stepper = new Stepper();
    AtomicInteger value = new AtomicInteger();
    stepper.setOnIncrease(() -> stepper.show(StepperState.of(value.incrementAndGet(), 0, 6)));
    stepper.setOnDecrease(() -> stepper.show(StepperState.of(value.decrementAndGet(), 0, 6)));
    stepper.show(StepperState.of(0, 0, 6));
    return stepper;
  }

  private static @NonNull Node wiredStepper() {
    SampleTabHost host = new SampleTabHost();
    Stepper stepper = new Stepper();
    AppText cost = AppText.numberSmall("");
    new IncrementWiring(host).wire(host.rows(), stepper.controls(cost), false, new SampleRating(),
        new Character("Muster", MetatypeDataLoader.find("Mensch")), LogCategory.SKILL);
    return GallerySupport.row(AppText.body("Pistolen"), stepper, cost);
  }

  private static @NonNull Node stepper(@NonNull StepperState state) {
    Stepper stepper = new Stepper();
    stepper.show(state);
    return stepper;
  }

  private static Node @NonNull [] fields() {
    FormField name = new FormField("Name", new TextField("Switch"));
    FormField location = new FormField("Einbauort", prompt("z.B. linker Cyberarm"));
    location.setHint("Freiwillig, erscheint auf dem Bogen");
    FormField missing = new FormField("Bezeichnung", new TextField());
    missing.setError("Die Bezeichnung fehlt.");
    ComboBox<String> grades = new ComboBox<>(FXCollections.observableArrayList("Standard", "Alphaware"));
    grades.setValue("Standard");
    FormField grade = new FormField("Grad", grades);
    FormField amount = new FormField("Menge", IntegerSpinner.create(1, 99, 1));
    FormField notes = new FormField("Notizen", new TextArea("Mehrzeiliger Text"));
    notes.setPrefSize(260, 90);
    return new Node[] {name, location, missing, grade, amount, notes};
  }

  private static @NonNull TextField prompt(@NonNull String text) {
    TextField field = new TextField();
    field.setPromptText(text);
    return field;
  }

  private static Node @NonNull [] otherInputs() {
    CheckBox checked = new CheckBox("Nur bezahlbar");
    checked.setSelected(true);
    RadioButton radio = new RadioButton("Einzelauswahl");
    radio.setSelected(true);
    SearchField filled = new SearchField();
    filled.setText("Reflex");
    return new Node[] {new SearchField("Katalog durchsuchen…"), filled, checked, new CheckBox("Gratis"), radio,
        new RadioButton("Nicht gewählt")};
  }
}
