package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.attribute.CharacterAttribute;
import de.shalorian.chummer.model.character.attribute.SpecialAttribute;
import de.shalorian.chummer.model.character.attribute.SpecialAttributeType;
import de.shalorian.chummer.model.character.quality.CharacterQuality;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Seite „Attribute“: Tabelle der acht Primärattribute, darunter Sonderattribute mit Essenz und die Attributproben
 * ({@link AttributeTestCard}). Die +/−-Zeilen verdrahtet {@link IncrementWiring}.
 */
public final class AttributeTabBuilder {

  private static final int CARD_GAP = 16;
  /** Schmaler passen Bereich, Karmakosten und Stepper eines Sonderattributs nicht mehr in eine Zeile. */
  private static final int CARD_MIN_WIDTH = 350;

  private final @NonNull VBox attributeGridHost;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull CharacterTabHost host;
  private final @NonNull List<Runnable> refreshers = new ArrayList<>();
  private @Nullable Character character;

  public AttributeTabBuilder(@NonNull VBox attributeGridHost, @NonNull IncrementWiring wiring,
      @NonNull CharacterTabHost host) {
    this.attributeGridHost = attributeGridHost;
    this.wiring = wiring;
    this.host = host;
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Bewertet die +/−-Zeilen und die Attributproben neu (Restpunkte, Karma, Grenzen, Schaden). */
  public void refresh() {
    refreshers.forEach(Runnable::run);
  }

  public void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    refreshers.clear();
    AttributeTestCard tests = new AttributeTestCard(ch);
    refreshers.add(tests::refresh);
    attributeGridHost.setSpacing(CARD_GAP);
    attributeGridHost.getChildren().setAll(primaryAttributes(ch),
        new AdaptiveGrid(CARD_MIN_WIDTH, 2, specialAttributes(ch), tests));
    CharacterQuality drake = ch.getDrakeQuality();
    if (drake != null) {
      attributeGridHost.getChildren().add(dracoformHint(ch, drake));
    }
  }

  /** Alle Spalten wachsen, damit im breiten Fenster keine Lücke zwischen Name und Wert entsteht. */
  private @NonNull Node primaryAttributes(@NonNull Character ch) {
    List<GridColumn<AttributeRow>> columns = new ArrayList<>(List.of(
        GridColumn.node("Attribut", AttributeRow::name).growing(),
        GridColumn.node("Wert", AttributeRow::stepper).growing(),
        new GridColumn<>("(Aug)", AttributeRow::augmented, HPos.CENTER, true),
        new GridColumn<>("Bereich", AttributeRow::range, HPos.RIGHT, true)));
    if (wiring.isCostColumnShown()) {
      columns.add(new GridColumn<>(ch.isCreated() || ch.isKarmaCreation() ? "Karma" : "BP-Kosten", AttributeRow::cost,
          HPos.RIGHT, true));
    }
    DataGrid<AttributeRow> grid = new DataGrid<>(columns);
    grid.show(Arrays.stream(AttributeType.values()).map(type -> primaryRow(ch, type)).toList());
    return grid;
  }

  /**
   * Zeile eines Primärattributs. Der Bereich nennt in Klammern das augmentierte Maximum (GRW S. 91), „(Aug)“ den
   * wirksamen Wert, wenn er vom gekauften abweicht.
   */
  private @NonNull AttributeRow primaryRow(@NonNull Character ch, @NonNull AttributeType type) {
    CharacterAttribute attr = ch.getAttribute(type);
    AppText range = AppText.numberSmall("%d / %d (%d)".formatted(attr.getMin(), attr.getMax(),
        ch.getAugmentedMaximum(type)));
    String limitNote = ch.getAttributeLimitNote(type);
    if (!limitNote.isEmpty()) {
      range.setTooltip(new Tooltip(limitNote));
    }
    StackPane augmented = new StackPane();
    Runnable refreshAugmented = () -> augmented.getChildren().setAll(augmentedValue(ch, type));
    refreshers.add(refreshAugmented);
    refreshAugmented.run();
    AppText cost = AppText.numberSmall("");
    return new AttributeRow(new VBox(AppText.body(type.getDisplayName()), AppText.small(type.getAbbreviation())),
        wiredStepper(ch, primaryModel(ch, type, attr), cost), augmented, range, cost);
  }

  /** Verstärkter Wert im Akzent, verringerter (Behinderung durch Panzerung) neutral, sonst {@link Numbers#NO_VALUE}. */
  private static @NonNull Node augmentedValue(@NonNull Character ch, @NonNull AttributeType type) {
    int natural = ch.getAttribute(type).getValue();
    int augmented = ch.getAugmentedAttributeValue(type);
    Badge badge = new Badge(Numbers.integer(augmented), augmented > natural ? Tone.ACCENT : Tone.NEUTRAL);
    AppText none = AppText.numberSmall(Numbers.NO_VALUE);
    String note = type == AttributeType.REA ? ch.getUnaugmentedReactionNote() : null;
    if (note != null) {
      badge.setTooltip(new Tooltip(note));
      none.setTooltip(new Tooltip(note));
    }
    return augmented == natural ? none : badge;
  }

  private @NonNull Stepper wiredStepper(@NonNull Character ch, @NonNull RowModel model, @NonNull AppText cost) {
    Stepper stepper = new Stepper();
    wiring.wire(refreshers, stepper.controls(cost), ch.isCreated(), model, ch, LogCategory.ATTRIBUTE);
    Runnable refreshActive = () -> stepper.setActive(model.value() > model.min());
    refreshers.add(refreshActive);
    refreshActive.run();
    return stepper;
  }

  /**
   * Edge immer, Magie bzw. Resonanz nur mit einer Gabe, die sie verleiht ({@link Character#getMagicOrResonance()}),
   * darunter die Essenz.
   */
  private @NonNull Card specialAttributes(@NonNull Character ch) {
    Card card = Card.section("Sonderattribute", specialRow(ch, ch.getEdge()));
    SpecialAttribute magicOrResonance = ch.getMagicOrResonance();
    if (magicOrResonance != null) {
      card.getContent().add(specialRow(ch, magicOrResonance));
    }
    card.getContent().add(AppText.small(essenceText(ch, magicOrResonance)));
    return card;
  }

  /** Nennt auch die Minderung von Magie/Resonanz, weil die Kosten weiter nach dem gekauften Wert gehen. */
  private static @NonNull String essenceText(@NonNull Character ch, @Nullable SpecialAttribute magicOrResonance) {
    String essence = "Essenz " + Numbers.essence(ch.getEssence());
    int penalty = ch.getEssencePenalty();
    return magicOrResonance == null || penalty == 0 ? essence
        : "%s: %s (Wert und Maximum) um %d verringert".formatted(essence, magicOrResonance.getType().getDisplayName(),
            penalty);
  }

  /**
   * Zeile eines Sonderattributs. Magie und Resonanz zeigen Wert und Maximum nach Essenzverlust; Grenzen und Kosten
   * rechnen mit dem gekauften Wert. Beide sind um denselben Betrag verschoben, die Sperre am Maximum passt also zur
   * Anzeige.
   */
  private @NonNull Node specialRow(@NonNull Character ch, @NonNull SpecialAttribute attr) {
    SpecialAttributeType type = attr.getType();
    boolean reducedByEssence = type != SpecialAttributeType.EDGE;
    int displayMax = reducedByEssence ? ch.getEffectiveMagicOrResonanceMax() : attr.getMax();
    AppText cost = AppText.numberSmall("");
    VBox name = new VBox(AppText.body(type.getDisplayName()),
        AppText.small("%s · Bereich %d / %d".formatted(type.getAbbreviation(), attr.getLowerBound(), displayMax)));
    HBox.setHgrow(name, Priority.ALWAYS);
    HBox row = new HBox(12, name, wiredStepper(ch, specialModel(ch, attr, reducedByEssence), cost));
    if (wiring.isCostColumnShown()) {
      cost.setMinWidth(Region.USE_PREF_SIZE);
      row.getChildren().add(1, cost);
    }
    row.setAlignment(Pos.CENTER_LEFT);
    return row;
  }

  /**
   * Attribute der Drake-Gestalt (RK S. 80); folgt über {@link #refresh()} steigenden Attributen. Die Kräfte der
   * Dracoform stehen in der Kurzwirkung der Gabe.
   */
  private @NonNull Banner dracoformHint(@NonNull Character ch, @NonNull CharacterQuality drake) {
    Banner banner = Banner.info("");
    Runnable update = () -> banner.setText("Drake-Gestalt, " + drake.displayName() + ": "
        + ch.getDracoformAttributes().entrySet().stream()
        .map(entry -> entry.getKey().getAbbreviation() + " " + entry.getValue())
        .collect(Collectors.joining(", ")) + ". Implantate wirken in Drake-Gestalt nicht (RK S. 79).");
    refreshers.add(update);
    update.run();
    return banner;
  }

  private static @NonNull RowModel specialModel(@NonNull Character character, @NonNull SpecialAttribute attr,
      boolean reducedByEssence) {
    return new RowModel() {
      @Override
      public int value() {
        return attr.getValue();
      }

      @Override
      public @NonNull String valueDisplayText() {
        return String.valueOf(reducedByEssence
            ? character.getEffectiveMagicOrResonanceValue()
            : attr.getValue());
      }

      @Override
      public int min() {
        return attr.getLowerBound();
      }

      @Override
      public int max() {
        return attr.getMax();
      }

      @Override
      public int bpStepCost() {
        return 10;
      }

      @Override
      public @NonNull String bpDisplayText() {
        return attr.getBpCost() + " BP";
      }

      @Override
      public int karmaStepCost() {
        return attr.getKarmaCost();
      }

      @Override
      public @Nullable String incrementProblem() {
        // Edge, Magie und Resonanz zählen bei der Karma-Erschaffung in die Attributgrenze (RK S. 45)
        return character.getAttributeKarmaCapProblem(attr.getKarmaCost());
      }

      @Override
      public void increment() {
        attr.setValue(attr.getValue() + 1);
      }

      @Override
      public void decrement() {
        attr.setValue(attr.getValue() - 1);
      }

      @Override
      public @NonNull String actionLabel(int from, int to) {
        return attr.getType().getDisplayName() + " " + from + " → " + to;
      }
    };
  }

  private @NonNull RowModel primaryModel(@NonNull Character character, @NonNull AttributeType type,
      @NonNull CharacterAttribute attr) {
    return new RowModel() {
      @Override
      public int value() {
        return attr.getValue();
      }

      @Override
      public int min() {
        return attr.getMin();
      }

      @Override
      public int max() {
        return attr.getMax();
      }

      @Override
      public @Nullable String incrementProblem() {
        return character.getAttributeRaiseProblem(type);
      }

      @Override
      public int bpStepCost() {
        return 10;
      }

      @Override
      public @NonNull String bpDisplayText() {
        return attr.getBpCost() + " BP";
      }

      @Override
      public int karmaStepCost() {
        return character.getAttributeKarmaCost(type);
      }

      @Override
      public int karmaCreationStepCost() {
        return attr.getKarmaCost(); // RK S. 45: neue Stufe × 5, ohne Adeptenkräfte
      }

      @Override
      public void increment() {
        changeValue(character, attr, 1);
      }

      @Override
      public void decrement() {
        changeValue(character, attr, -1);
      }

      @Override
      public @NonNull String actionLabel(int from, int to) {
        return type.getDisplayName() + " " + from + " → " + to;
      }
    };
  }

  /**
   * Ändert den Wert um {@code delta}. Intuition und Logik bestimmen die freien Wissenspunkte (GRW S. 109): Ändert sich
   * dadurch, was die Wissensfertigkeiten an BP kosten, erklärt ein kurzer Hinweis, warum mehr oder weniger als 10 BP
   * gebucht werden.
   */
  private void changeValue(@NonNull Character character, @NonNull CharacterAttribute attr, int delta) {
    int knowledgeBefore = character.getKnowledgeSkillOverflowBP();
    attr.setValue(attr.getValue() + delta);
    // BP zählen nur bei der Erschaffung; im Spielleiter-Modus wird nichts gebucht; die Karma-Erschaffung kennt den
    // Wissenspool nur als Option, ihre Kosten stehen direkt an den Wissensfertigkeiten
    if (character.isCreated() || character.isGmMode() || character.isKarmaCreation()) {
      return;
    }
    int knowledgeChange = character.getKnowledgeSkillOverflowBP() - knowledgeBefore;
    if (knowledgeChange > 0) {
      host.services().warn("Freie Wissenspunkte", "Die Wissensfertigkeiten kosten jetzt %d BP mehr."
          .formatted(knowledgeChange));
    } else if (knowledgeChange < 0) {
      host.services().warn("Freie Wissenspunkte", "Die Wissensfertigkeiten kosten jetzt %d BP weniger."
          .formatted(-knowledgeChange));
    }
  }
}
