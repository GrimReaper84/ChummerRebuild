package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.cyberware.BodyLocation;
import de.shalorian.chummer.model.character.cyberware.Cyberware;
import de.shalorian.chummer.model.character.cyberware.EquipmentKind;
import de.shalorian.chummer.model.character.cyberware.LimbAttributes;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Banner;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Seite „Cyber- &amp; Bioware“ wie die Vorlage (ADR-095): Kopfleiste mit Essenz, getrennten Verlusten und Kosten,
 * Hinweise als Banner (Essenz bei der Erschaffung auf 0 oder darunter, Stelle mit mehreren angeschlossenen Gliedern),
 * dann die Karten Cyberware, Bioware und Cybergliedmaßen (GRW S. 389–391). Karten mit Einträgen stehen in voller Breite
 * untereinander; aufeinanderfolgende leere Karten teilen sich eine Zeile. Jede Änderung baut die Seite neu und meldet
 * sie über {@link CharacterTabHost#onImplantsChanged()}, weil Essenz, MAG/RES und Restgeld davon abhängen.
 */
public final class CyberwareTabBuilder {

  private static final int CARD_GAP = 16;
  /** Breite, unter der leere Karten untereinander rutschen. */
  private static final double EMPTY_CARD_MIN_WIDTH = 280;

  private final @NonNull VBox cyberwareContainer;
  private final @NonNull CharacterTabHost host;
  private @Nullable Character character;

  public CyberwareTabBuilder(@NonNull VBox cyberwareContainer, @NonNull CharacterTabHost host) {
    this.cyberwareContainer = cyberwareContainer;
    this.host = host;
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Baut die Seite komplett neu, auch bei jeder Implantat-Änderung. */
  public void build() {
    if (character == null) {
      return;
    }
    ImplantActions actions = new ImplantActions(host, character, this::changed);
    ImplantLines lines = new ImplantLines(character, actions);
    List<Node> children = new ArrayList<>();
    children.add(new CyberwareHeader(character));
    children.addAll(banners(character));
    children.addAll(arrange(List.of(
        kindCard(character, EquipmentKind.CYBERWARE, actions, lines),
        kindCard(character, EquipmentKind.BIOWARE, actions, lines),
        limbCard(character, actions, lines))));
    cyberwareContainer.setSpacing(CARD_GAP);
    cyberwareContainer.getChildren().setAll(children);
  }

  /** „KON 8 · STR 9 · GES 4“; auch für die Status-Übersicht. */
  static @NonNull String limbValuesText(@NonNull LimbAttributes values) {
    return "%s\u00A0%d · %s\u00A0%d · %s\u00A0%d".formatted(AttributeType.BOD.getAbbreviation(), values.body(),
        AttributeType.STR.getAbbreviation(), values.strength(), AttributeType.AGI.getAbbreviation(), values.agility());
  }

  /** Hinweise, solange der Zustand besteht; der Status-Bereich warnt zusätzlich. */
  private static @NonNull List<Node> banners(@NonNull Character ch) {
    List<Node> banners = new ArrayList<>();
    if (ch.isEssenceBelowCreationMinimum()) {
      banners.add(Banner.warning("Bei der Charaktererschaffung darf die Essenz nicht auf 0 oder darunter fallen."));
    }
    List<BodyLocation> crowded = ch.getImplants().getOverOccupiedLocations();
    if (!crowded.isEmpty()) {
      // keine Sperre: spätere Regelwerke (Surge) erlauben zusätzliche Gliedmaßen
      banners.add(Banner.warning("Mehr als ein Glied angeschlossen: "
          + String.join(", ", crowded.stream().map(BodyLocation::getDisplayName).toList())));
    }
    return banners;
  }

  /** Karten mit Einträgen einzeln; aufeinanderfolgende leere Karten gemeinsam in einem Raster. */
  private static @NonNull List<Node> arrange(@NonNull List<ImplantCard> cards) {
    List<Node> result = new ArrayList<>();
    List<ImplantCard> emptyRun = new ArrayList<>();
    for (ImplantCard card : cards) {
      if (card.isEmpty()) {
        emptyRun.add(card);
        continue;
      }
      flush(result, emptyRun);
      result.add(card);
    }
    flush(result, emptyRun);
    return result;
  }

  private static void flush(@NonNull List<Node> result, @NonNull List<ImplantCard> emptyRun) {
    if (emptyRun.size() == 1) {
      result.add(emptyRun.getFirst());
    } else if (emptyRun.size() > 1) {
      result.add(new AdaptiveGrid(EMPTY_CARD_MIN_WIDTH, emptyRun.size(), emptyRun.toArray(Node[]::new)));
    }
    emptyRun.clear();
  }

  private static @NonNull ImplantCard kindCard(@NonNull Character ch, @NonNull EquipmentKind kind,
      @NonNull ImplantActions actions, @NonNull ImplantLines lines) {
    List<Cyberware> implants = ch.getEquipment().getCyberware().stream()
        .filter(c -> c.getKind() == kind && c.getLocation() == null)
        .toList();
    String name = kind.getDisplayName();
    return new ImplantCard(name, count(implants.size(), "Implantat", "Implantate"), name + " hinzufügen",
        () -> actions.addImplant(kind),
        "Keine " + name + " eingebaut", "Implantate kosten Essenz und Nuyen.", null,
        lines.implants(implants));
  }

  private static @NonNull ImplantCard limbCard(@NonNull Character ch, @NonNull ImplantActions actions,
      @NonNull ImplantLines lines) {
    List<Cyberware> limbs = ch.getImplants().getLimbs();
    return new ImplantCard("Cybergliedmaßen", count(limbs.size(), "Glied", "Glieder"), "Cyberglied hinzufügen",
        actions::addLimb,
        "Keine Cybergliedmaßen eingebaut", "Glieder ersetzen Arme, Beine, Torso oder Schädel.",
        averages(ch), lines.limbs(limbs));
  }

  /**
   * „Durchschnitt KON 4 · STR 4 · GES 2“, mit der Summe der Gliedpanzerung, wenn vorhanden; {@code null} ohne
   * angeschlossene Glieder.
   */
  private static @Nullable Node averages(@NonNull Character ch) {
    if (ch.getImplants().getAttachedLimbs().isEmpty()) {
      return null;
    }
    String text = "Durchschnitt " + limbValuesText(ch.getImplants().getLimbAverages());
    int armor = ch.getImplants().getLimbArmor();
    AppText averages = AppText.small(armor == 0 ? text : text + " · Gliedpanzerung " + Numbers.signed(armor));
    averages.setTooltip(new Tooltip("Abgerundeter Durchschnitt über beide Arme, beide Beine und den Torso, für "
        + "Aktionen des ganzen Körpers (GRW S. 389/390); Proben mit einem bestimmten Glied nutzen dessen Werte"));
    return averages;
  }

  /** „1 Implantat“, „4 Implantate“; leer bei 0. */
  private static @NonNull String count(int count, @NonNull String singular, @NonNull String plural) {
    if (count == 0) {
      return "";
    }
    return Numbers.integer(count) + " " + (count == 1 ? singular : plural);
  }

  /**
   * Zieht alle essenzabhängigen Anzeigen nach einer Implantat-Änderung nach: die Seite selbst, das Attribut-Grid
   * (Essenz, wirksame Magie/Resonanz) und die übrigen Zeilen.
   */
  private void changed() {
    build();
    host.onImplantsChanged();
  }
}
