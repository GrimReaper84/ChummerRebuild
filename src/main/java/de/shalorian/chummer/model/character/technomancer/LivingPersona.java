package de.shalorian.chummer.model.character.technomancer;

import org.jspecify.annotations.NonNull;

/**
 * Lebende Persona eines Technomancers (GRW S. 279, Tabelle am Bild geprüft): Firewall = Willenskraft, Prozessor =
 * Intuition (in VR +1), Signal = halbe Resonanz aufgerundet, System = Logik; keines dieser vier Persona-Attribute liegt
 * über der Resonanz (Beispiel S. 279: Resonanz 3, Willenskraft 5 → Firewall 3). Der Biofeedback-Filter entspricht dem
 * Charisma; die Grenze durch die Resonanz gilt laut Tabelle nur für die vier Persona-Attribute. Echos (S. 284) kommen
 * nach der Grenze dazu: Das Buch nennt für sie keine, mit Grenze wäre ein Echo bei Attribut ≥ Resonanz wirkungslos
 * (Auslegung, ADR-094).
 *
 * @param processor Prozessor außerhalb von VR; in VR um 1 höher ({@link #vrProcessor()})
 * @param intuition wirksame Intuition, Grundlage der VR-Initiative
 * @param echoes    Boni der Echos, in Firewall, Prozessor, System und Biofeedback-Filter schon enthalten
 */
public record LivingPersona(int firewall, int processor, int signal, int system, int biofeedbackFilter,
                            int resonance, int intuition, @NonNull PersonaEchoes echoes) {

  /** Persona aus den wirksamen Attributwerten, der wirksamen Resonanz und den Echos. */
  public static @NonNull LivingPersona of(int willpower, int intuition, int logic, int charisma, int resonance,
      @NonNull PersonaEchoes echoes) {
    return new LivingPersona(Math.min(willpower, resonance) + echoes.firewall(),
        Math.min(intuition, resonance) + echoes.processor(), (resonance + 1) / 2,
        Math.min(logic, resonance) + echoes.system(), charisma + echoes.biofeedback(), resonance, intuition, echoes);
  }

  /**
   * VR-Matrixinitiative ohne Verletzungsmodifikator: (Intuition × 2) + 1 (S. 279), plus Prozessbeschleunigung (S. 284).
   * Die Tabelle nennt sie getrennt von den Persona-Attributen, die Resonanzgrenze gilt für sie deshalb nicht.
   */
  public int matrixInitiative() {
    return intuition * 2 + 1 + echoes.processor();
  }

  /** Prozessor in VR: Intuition + 1, höchstens Resonanz, plus Prozessbeschleunigung. */
  public int vrProcessor() {
    return Math.min(intuition + 1, resonance) + echoes.processor();
  }
}
