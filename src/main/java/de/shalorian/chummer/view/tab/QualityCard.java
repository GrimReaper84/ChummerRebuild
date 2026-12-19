package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.quality.CharacterQuality;
import de.shalorian.chummer.model.character.quality.QualityData;
import de.shalorian.chummer.model.character.quality.QualitySource;
import de.shalorian.chummer.model.character.quality.QualityType;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.Tone;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte Gaben bzw. Handicaps: je Eintrag Name, Seite und Kurzbeschreibung, Kosten und Entfernen. Bei der Erschaffung
 * nennt der Untertitel, wie viel der Grenze von 35 GP belegt ist (GRW S. 114 und 118, bei der Karma-Erschaffung doppelt,
 * RK S. 45); in der Karriere gibt es keine Grenze und keinen Untertitel. Nicht Entfernbares bleibt mit Grund gesperrt
 * (ADR-069).
 */
final class QualityCard extends Card {

  private static final int NAME_GAP = 6;

  private final @NonNull Character character;
  private final @NonNull QualityType type;
  private final @NonNull QualityActions actions;
  private final @NonNull DataGrid<QualityEntry> grid;

  QualityCard(@NonNull Character character, @NonNull QualityType type, @NonNull QualityActions actions) {
    this.character = character;
    this.type = type;
    this.actions = actions;
    boolean positive = type == QualityType.POSITIVE;
    setKind(CardKind.SECTION);
    setTitle(positive ? "Gaben" : "Handicaps");
    setTrailing(AppButton.add(positive ? "Gabe hinzufügen" : "Handicap hinzufügen", () -> actions.add(type)));
    grid = new DataGrid<>(List.of(
        GridColumn.<QualityEntry>node(positive ? "Gabe" : "Handicap", this::nameCell).growing(),
        new GridColumn<QualityEntry>("Kosten", entry -> AppText.numberSmall(entry.cost()), HPos.RIGHT, false),
        GridColumn.node("", this::removeButton)))
        .withEmptyState(new EmptyState(positive ? "Keine Gaben" : "Keine Handicaps",
            "Hinzufügen über den Knopf oben rechts", null));
    getContent().add(grid);
    refresh();
  }

  /** Zieht Grenze und Zeilen nach, z.B. die Kosten des Feinds, wenn sich Feinde unter Kontakte & Ruf ändern. */
  void refresh() {
    setSubtitle(limitText());
    grid.show(entries());
  }

  private @NonNull String limitText() {
    if (character.isCreated()) {
      return "";
    }
    boolean positive = type == QualityType.POSITIVE;
    int used = positive ? character.getPositiveQualityBP() : character.getNegativeQualityBP();
    int limit = positive ? Character.MAX_POSITIVE_QUALITY_BP : Character.MAX_NEGATIVE_QUALITY_BP;
    String text = Numbers.integer(character.getQualityCreationCost(used)) + " von " + character.qualityPointsText(limit);
    return used > limit ? text + ", Grenze überschritten" : text;
  }

  private @NonNull List<QualityEntry> entries() {
    List<QualityEntry> entries = new ArrayList<>(character.getQualities().stream()
        .filter(quality -> quality.data().type() == type)
        .map(this::entry)
        .toList());
    if (type == QualityType.NEGATIVE && !character.getEnemies().isEmpty()) {
      entries.add(enemyEntry());
    }
    return entries;
  }

  private @NonNull QualityEntry entry(@NonNull CharacterQuality quality) {
    QualityData data = quality.data();
    boolean innate = quality.source() == QualitySource.METATYPE;
    String cost = innate ? Numbers.NO_VALUE : quality.gratis() ? "Gratis" : character.qualityPointsText(Math.abs(data.bp()));
    String blockReason = innate ? "Angeboren durch den Metatyp" : character.getQualityRemovalBlockReason(quality);
    return new QualityEntry(quality.displayName(), innate ? "Metatyp" : null,
        describe(data.pageReference(data.page()), data.note()), cost, quality, blockReason);
  }

  /**
   * Abgeleitete Zeile Feind (RK S. 110): Ihr Wert ergibt sich aus den Feinden unter Kontakte &amp; Ruf und wird dort geändert,
   * deshalb ist Entfernen gesperrt.
   */
  private @NonNull QualityEntry enemyEntry() {
    String rule = "Je Feind Connection plus Feindschaftsstufe, zusammen höchstens %s; +1 Schlechter Ruf je Feind"
        .formatted(character.qualityPointsText(Character.MAX_ENEMY_BONUS));
    return new QualityEntry("Feind", "Kontakte", describe("RK S. 110", rule),
        character.qualityPointsText(character.getEnemyBonus()), null, "Ergibt sich aus den Feinden unter Kontakte & Ruf");
  }

  private static @NonNull String describe(@NonNull String page, @NonNull String note) {
    return Stream.of(page, note).filter(part -> !part.isEmpty()).collect(Collectors.joining(" · "));
  }

  private @NonNull Node nameCell(@NonNull QualityEntry entry) {
    HBox line = new HBox(NAME_GAP, AppText.body(entry.name()));
    line.setAlignment(Pos.CENTER_LEFT);
    if (entry.badge() != null) {
      line.getChildren().add(new Badge(entry.badge(), Tone.NEUTRAL));
    }
    return entry.description().isEmpty() ? line : new VBox(line, AppText.small(entry.description()));
  }

  private @NonNull Node removeButton(@NonNull QualityEntry entry) {
    AppButton button = AppButton.icon(FontAwesomeSolid.TRASH, entry.name() + " entfernen", () -> {
      CharacterQuality quality = entry.quality();
      if (quality != null) {
        actions.remove(quality);
      }
    }).compact();
    if (entry.blockReason() != null) {
      button.block(entry.blockReason());
    }
    return button;
  }
}
