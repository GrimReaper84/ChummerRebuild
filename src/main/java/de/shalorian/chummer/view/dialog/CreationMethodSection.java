package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.creation.CreationMethod;
import de.shalorian.chummer.model.character.creation.StartKarma;
import de.shalorian.chummer.utils.Numbers;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Teil des Dialogs „Neu“ für Charaktere (ADR-079): Erschaffungsart Generierungspunkte (GRW) oder Karma (RK) und bei
 * Karma das Startkarma, vorgeschlagen 500 (einfach), 750 (normal, vorausgewählt) und 1.000 (fortgeschritten) oder eine
 * eigene Zahl (RK S. 44). Karma gibt es nur, wenn das Runner-Kompendium gewählt ist; sonst ist der Knopf mit Grund
 * gesperrt.
 */
final class CreationMethodSection {

  private static final String KARMA_NEEDS_BOOK = "Nur mit dem Runner-Kompendium (RK S. 44)";
  private static final double LABEL_WIDTH = 100;
  private static final int CUSTOM_STEP = 50;
  private static final double SPINNER_WIDTH = 100;

  private final ToggleButton bpButton = new ToggleButton(CreationMethod.BP.getDisplayName());
  private final ToggleButton karmaButton = new ToggleButton(CreationMethod.KARMA.getDisplayName());
  private final ToggleGroup karmaChoice = new ToggleGroup();
  private final ToggleButton customButton = new ToggleButton("Eigene");
  private final Spinner<Integer> customSpinner = new Spinner<>(StartKarma.MIN, StartKarma.MAX,
      StartKarma.NORMAL.getKarma(), CUSTOM_STEP);
  private final Tooltip methodTip = new Tooltip();
  private final HBox karmaRow;
  private final VBox root;

  CreationMethodSection(@NonNull Runnable onLayoutChanged) {
    ToggleGroup method = new ToggleGroup();
    bpButton.setToggleGroup(method);
    karmaButton.setToggleGroup(method);
    bpButton.setSelected(true);
    keepSelection(method);
    HBox methodWrapper = new HBox(karmaButton);
    Tooltip.install(methodWrapper, methodTip);
    HBox methodRow = row("Erschaffung:", new HBox(8, bpButton, methodWrapper));

    HBox choices = new HBox(8);
    choices.setAlignment(Pos.CENTER_LEFT);
    for (StartKarma preset : StartKarma.values()) {
      ToggleButton button = new ToggleButton("%s (%s)".formatted(Numbers.integer(preset.getKarma()),
          preset.getLabel()));
      button.setUserData(preset.getKarma());
      button.setToggleGroup(karmaChoice);
      button.setSelected(preset == StartKarma.NORMAL);
      choices.getChildren().add(button);
    }
    customButton.setToggleGroup(karmaChoice);
    keepSelection(karmaChoice);
    customSpinner.setEditable(true);
    customSpinner.setPrefWidth(SPINNER_WIDTH);
    customSpinner.getEditor().setTextFormatter(new TextFormatter<String>(change ->
        change.getControlNewText().matches("\\d{0,4}") ? change : null));
    customSpinner.disableProperty().bind(customButton.selectedProperty().not());
    choices.getChildren().addAll(customButton, customSpinner);
    karmaRow = row("Startkarma:", choices);
    Tooltip.install(karmaRow, new Tooltip("Typisch 750; einfachere Kampagnen 500, teure Rassen bis 1.000 (RK S. 44)"));
    karmaRow.visibleProperty().bind(karmaButton.selectedProperty());
    karmaRow.managedProperty().bind(karmaRow.visibleProperty());
    karmaButton.selectedProperty().addListener((_, _, _) -> onLayoutChanged.run());

    root = new VBox(10, methodRow, karmaRow);
  }

  /** Ein gewählter Knopf lässt sich wechseln, aber nicht durch erneuten Klick abwählen. */
  private static void keepSelection(@NonNull ToggleGroup group) {
    group.selectedToggleProperty().addListener((_, before, now) -> {
      if (now == null && before != null) {
        group.selectToggle(before);
      }
    });
  }

  private static @NonNull HBox row(@NonNull String caption, @NonNull Node content) {
    Label label = new Label(caption);
    label.getStyleClass().add("field-label");
    label.setMinWidth(LABEL_WIDTH);
    HBox row = new HBox(14, label, content);
    row.setAlignment(Pos.CENTER_LEFT);
    return row;
  }

  @NonNull Node getNode() {
    return root;
  }

  /** Gibt Karma frei bzw. sperrt es mit Grund (ohne Runner-Kompendium); gesperrt fällt die Wahl auf BP zurück. */
  void setKarmaAllowed(boolean allowed) {
    karmaButton.setDisable(!allowed);
    if (!allowed) {
      bpButton.setSelected(true);
    }
    methodTip.setText(allowed ? "Charaktererschaffung durch Karma (RK S. 44–47)" : KARMA_NEEDS_BOOK);
  }

  @NonNull CreationMethod getMethod() {
    return karmaButton.isSelected() ? CreationMethod.KARMA : CreationMethod.BP;
  }

  /** Gewähltes Startkarma; bei „Eigene“ der Wert des Zahlenfelds. */
  int getStartKarma() {
    if (customButton.isSelected()) {
      // der Editor übernimmt Getipptes erst beim Verlassen; deshalb den Text lesen
      String text = customSpinner.getEditor().getText();
      return text.isEmpty() ? StartKarma.MIN : Math.clamp(Integer.parseInt(text), StartKarma.MIN, StartKarma.MAX);
    }
    return karmaChoice.getSelectedToggle() != null && karmaChoice.getSelectedToggle().getUserData() instanceof Integer k
        ? k : StartKarma.NORMAL.getKarma();
  }
}
