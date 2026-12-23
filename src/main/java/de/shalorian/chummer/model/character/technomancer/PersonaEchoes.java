package de.shalorian.chummer.model.character.technomancer;

import org.jspecify.annotations.NonNull;

/**
 * Boni der Echos auf die Lebende Persona (GRW S. 284), je Wert die Zahl der Wahlen: Firewall-Upgrade, Prozess-
 * beschleunigung, System-Upgrade, Neurofilter.
 */
public record PersonaEchoes(int firewall, int processor, int system, int biofeedback) {

  /** Ohne Echos. */
  public static final @NonNull PersonaEchoes NONE = new PersonaEchoes(0, 0, 0, 0);

  /** Ob mindestens ein Echo einen Persona-Wert hebt. */
  public boolean any() {
    return firewall + processor + system + biofeedback > 0;
  }
}
