package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.technomancer.LivingPersona;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.StatTile;
import org.jspecify.annotations.NonNull;

/**
 * Karte „Lebende Persona“ der Seite Technomancer (ADR-092, GRW S. 279): Firewall, Prozessor, Signal, System,
 * Biofeedback-Filter und VR-Initiative als Kacheln mit Herkunft; der Tooltip nennt die Rechnung und, wo die Resonanz
 * einen Wert begrenzt, die Grenze. Darunter steht im Kopf, dass kein Persona-Attribut über der Resonanz liegt.
 */
final class LivingPersonaCard extends Card {

  private final @NonNull Character character;
  private final @NonNull StatTile firewall = new StatTile("Firewall", "WIL");
  private final @NonNull StatTile processor = new StatTile("Prozessor", "INT");
  private final @NonNull StatTile signal = new StatTile("Signal", "RES / 2");
  private final @NonNull StatTile system = new StatTile("System", "LOG");
  private final @NonNull StatTile biofeedback = new StatTile("Biofeedback", "CHA");
  private final @NonNull StatTile initiative = new StatTile("VR-Initiative", "INT × 2 + 1");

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

  /** Zieht die Werte nach (Attribute, Resonanz, Verletzungen). */
  void refresh() {
    LivingPersona persona = character.getLivingPersona();
    if (persona == null) {
      return;
    }
    int resonance = persona.resonance();
    setSubtitle("Kein Persona-Attribut über Resonanz (%s) · in VR immer heißes Sim (GRW S. 279)"
        .formatted(Numbers.integer(resonance)));
    firewall.show(Numbers.integer(persona.firewall()), capped(AttributeType.WIL, resonance));
    processor.show(Numbers.integer(persona.processor()) + " (VR " + Numbers.integer(persona.vrProcessor()) + ")",
        capped(AttributeType.INT, resonance) + "; in VR 1 mehr, höchstens Resonanz");
    signal.show(Numbers.integer(persona.signal()),
        "Resonanz %s, halbiert und aufgerundet".formatted(Numbers.integer(resonance)));
    system.show(Numbers.integer(persona.system()), capped(AttributeType.LOG, resonance));
    biofeedback.show(Numbers.integer(persona.biofeedbackFilter()), "Charisma %s"
        .formatted(Numbers.integer(character.getAugmentedAttributeValue(AttributeType.CHA))));
    initiative.show(Numbers.integer(character.getMatrixInitiative()) + " / "
            + Numbers.integer(character.getMatrixInitiativePasses()) + " DG",
        "Intuition %s × 2 + 1, mit Verletzungsmodifikator; DG = Initiativedurchgänge"
            .formatted(Numbers.integer(persona.intuition())));
  }

  /** Rechnung eines Persona-Attributs: der Attributwert, bei Überschreitung mit der Grenze durch die Resonanz. */
  private @NonNull String capped(@NonNull AttributeType type, int resonance) {
    int value = character.getAugmentedAttributeValue(type);
    String text = type.getDisplayName() + " " + Numbers.integer(value);
    return value > resonance ? text + ", begrenzt durch Resonanz " + Numbers.integer(resonance) : text;
  }
}
