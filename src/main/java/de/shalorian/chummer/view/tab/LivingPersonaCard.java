package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.initiation.PersonaBonus;
import de.shalorian.chummer.model.character.technomancer.LivingPersona;
import de.shalorian.chummer.model.character.technomancer.PersonaEchoes;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.StatTile;
import org.jspecify.annotations.NonNull;

/**
 * Karte „Lebende Persona“ der Seite Technomancer (ADR-092, GRW S. 279): Firewall, Prozessor, Signal, System,
 * Biofeedback-Filter und VR-Initiative als Kacheln mit Herkunft; der Tooltip nennt die Rechnung und, wo die Resonanz
 * einen Wert begrenzt, die Grenze. Darunter steht im Kopf, dass kein Persona-Attribut über der Resonanz liegt. Hebt
 * ein Echo einen Wert (S. 284), heißt die Herkunft „… + Echo“ und der Tooltip nennt das Echo; Echos kommen nach der
 * Grenze dazu (ADR-094).
 */
final class LivingPersonaCard extends Card {

  private static final String WIL = "WIL";
  private static final String INT = "INT";
  private static final String LOG = "LOG";
  private static final String CHA = "CHA";
  private static final String VR_INITIATIVE = "INT × 2 + 1";

  private final @NonNull Character character;
  private final @NonNull StatTile firewall = new StatTile("Firewall", WIL);
  private final @NonNull StatTile processor = new StatTile("Prozessor", INT);
  private final @NonNull StatTile signal = new StatTile("Signal", "RES / 2");
  private final @NonNull StatTile system = new StatTile("System", LOG);
  private final @NonNull StatTile biofeedback = new StatTile("Biofeedback", CHA);
  private final @NonNull StatTile initiative = new StatTile("VR-Initiative", VR_INITIATIVE);

  LivingPersonaCard(@NonNull Character character) {
    this.character = character;
    setKind(CardKind.SECTION);
    setTitle("Lebende Persona");
    AdaptiveGrid tiles = new AdaptiveGrid(160, 6, firewall, processor, signal, system, biofeedback, initiative);
    // alle sechs in einer Reihe oder 2 × 3, nie eine halb leere Zeile
    tiles.setColumnStep(3);
    getContent().add(tiles);
    refresh();
  }

  /** Zieht die Werte nach (Attribute, Resonanz, Verletzungen, Echos). */
  void refresh() {
    LivingPersona persona = character.getLivingPersona();
    if (persona == null) {
      return;
    }
    int resonance = persona.resonance();
    PersonaEchoes echoes = persona.echoes();
    setSubtitle("Kein Persona-Attribut über Resonanz (%s)%s · in VR immer heißes Sim (GRW S. 279)"
        .formatted(Numbers.integer(resonance), echoes.any() ? ", Echos kommen dazu" : ""));
    firewall.setOrigin(origin(WIL, echoes.firewall()));
    firewall.show(Numbers.integer(persona.firewall()),
        withEcho(capped(AttributeType.WIL, resonance), echoes.firewall(), PersonaBonus.FIREWALL));
    processor.setOrigin(origin(INT, echoes.processor()));
    processor.show(Numbers.integer(persona.processor()) + " (VR " + Numbers.integer(persona.vrProcessor()) + ")",
        withEcho(capped(AttributeType.INT, resonance) + "; in VR 1 mehr, höchstens Resonanz", echoes.processor(),
            PersonaBonus.PROCESSOR));
    signal.show(Numbers.integer(persona.signal()),
        "Resonanz %s, halbiert und aufgerundet".formatted(Numbers.integer(resonance)));
    system.setOrigin(origin(LOG, echoes.system()));
    system.show(Numbers.integer(persona.system()),
        withEcho(capped(AttributeType.LOG, resonance), echoes.system(), PersonaBonus.SYSTEM));
    biofeedback.setOrigin(origin(CHA, echoes.biofeedback()));
    biofeedback.show(Numbers.integer(persona.biofeedbackFilter()), withEcho("Charisma %s"
        .formatted(Numbers.integer(character.getAugmentedAttributeValue(AttributeType.CHA))), echoes.biofeedback(),
        PersonaBonus.BIOFEEDBACK));
    initiative.setOrigin(origin(VR_INITIATIVE, echoes.processor()));
    initiative.show(Numbers.integer(character.getMatrixInitiative()) + " / "
            + Numbers.integer(character.getMatrixInitiativePasses()) + " DG",
        withEcho("Intuition %s × 2 + 1, mit Verletzungsmodifikator; DG = Initiativedurchgänge"
            .formatted(Numbers.integer(persona.intuition())), echoes.processor(), PersonaBonus.PROCESSOR)
            + (echoes.processor() > 0 ? " und 1 Durchgang mehr" : ""));
  }

  /** Herkunft „… + Echo“, wenn ein Echo den Wert hebt (GRW S. 284), sonst die Grundherkunft. */
  private static @NonNull String origin(@NonNull String base, int echo) {
    return echo > 0 ? base + " + Echo" : base;
  }

  /** Hängt „; Firewall-Upgrade 2×: +2“ an die Rechnung, wenn das Echo gelernt ist. */
  private static @NonNull String withEcho(@NonNull String details, int echo, @NonNull PersonaBonus bonus) {
    if (echo == 0) {
      return details;
    }
    String times = echo > 1 ? " " + Numbers.integer(echo) + "×" : "";
    return "%s; %s%s: %s".formatted(details, bonus.getEchoName(), times, Numbers.signed(echo));
  }

  /** Rechnung eines Persona-Attributs: der Attributwert, bei Überschreitung mit der Grenze durch die Resonanz. */
  private @NonNull String capped(@NonNull AttributeType type, int resonance) {
    int value = character.getAugmentedAttributeValue(type);
    String text = type.getDisplayName() + " " + Numbers.integer(value);
    return value > resonance ? text + ", begrenzt durch Resonanz " + Numbers.integer(resonance) : text;
  }
}
