package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.magic.Foci;
import de.shalorian.chummer.model.character.magic.Tradition;
import de.shalorian.chummer.model.character.skill.DicePool;
import de.shalorian.chummer.model.character.spirit.SpiritKind;
import de.shalorian.chummer.model.character.spirit.Spirits;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.converter.TraditionStringConverter;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Kopfleiste der Seite Magie wie in der Vorlage, ohne eigene Überschrift (die nennt schon der Rahmen): links Tradition
 * und Entzug (Willenskraft plus Attribut der Tradition mit Würfelzahl, GRW S. 210), rechts Zahl der Zauber, gebundene
 * Geister gegen Charisma und gebundene Foki gegen Magie, darunter eine Trennlinie. Reicht die Breite nicht, rutscht die
 * Zusammenfassung in die nächste Zeile.
 */
final class MagicHeader extends VBox {

  private static final double GAP = 24;

  private final @NonNull Character character;
  private final @NonNull AppText drain = AppText.numberSmall("").withTone(Tone.ACCENT);
  private final @NonNull Tooltip drainDetails = new Tooltip();
  private final @NonNull AppText spells = AppText.numberSmall("");
  private final @NonNull AppText spirits = AppText.numberSmall("");
  private final @NonNull AppText foci = AppText.numberSmall("");
  private final @NonNull HBox tradition;
  private final @NonNull HBox summary;
  /** Schiebt die Zusammenfassung an den rechten Rand, solange beide Teile in eine Zeile passen. */
  private final @NonNull Region spacer = new Region();
  private final @NonNull FlowPane bar;

  /** @param onTraditionChanged zieht nach einem Wechsel der Tradition die übrige Seite nach (Kategorien der Geister) */
  MagicHeader(@NonNull Character character, @NonNull Runnable onTraditionChanged) {
    super(16);
    this.character = character;
    ComboBox<Tradition> choice = new ComboBox<>();
    choice.getItems().setAll(Tradition.values());
    choice.setConverter(new TraditionStringConverter());
    choice.setValue(character.getTradition());
    choice.valueProperty().addListener((_, _, value) -> {
      if (value != null) {
        character.setTradition(value);
        onTraditionChanged.run();
      }
    });
    AppText label = AppText.overline("Tradition");
    label.setLabelFor(choice);
    drain.setTooltip(drainDetails);
    tradition = new HBox(12, label, choice, drain);
    tradition.setAlignment(Pos.CENTER_LEFT);
    summary = new HBox(8, AppText.small("Zauber:"), spells, AppText.small("·"), AppText.small("Geister:"), spirits,
        AppText.small("·"), AppText.small("Foki:"), foci);
    summary.setAlignment(Pos.CENTER_LEFT);
    bar = new FlowPane(GAP, 12, tradition, spacer, summary);
    bar.setAlignment(Pos.CENTER_LEFT);
    bar.widthProperty().addListener((_, _, _) -> placeSummary());
    getChildren().addAll(bar, new Separator());
    refresh();
  }

  /** Zieht Entzug und Zusammenfassung nach. */
  void refresh() {
    DicePool pool = character.getDrainResistancePool();
    drain.setText("Entzug: %s (%s)".formatted(character.getTradition().getDrainFormula(),
        Numbers.integer(pool.dice())));
    drainDetails.setText(pool.breakdown());
    Spirits all = character.getSpirits();
    Foci bound = character.getFoci();
    spells.setText(Numbers.integer(character.getSpells().size()));
    spirits.setText(Numbers.integer(all.countBound(SpiritKind.SPIRIT)) + " / "
        + Numbers.integer(all.getBoundLimit()));
    foci.setText(Numbers.integer(bound.getBound().size()) + " / " + Numbers.integer(bound.getMagic()));
    placeSummary();
  }

  private void placeSummary() {
    double free = bar.getWidth() - tradition.prefWidth(-1) - summary.prefWidth(-1) - 2 * GAP;
    double width = Math.max(0, Math.floor(free));
    spacer.setMinWidth(width);
    spacer.setPrefWidth(width);
  }
}
