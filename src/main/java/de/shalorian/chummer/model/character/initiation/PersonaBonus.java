package de.shalorian.chummer.model.character.initiation;

import org.jspecify.annotations.NonNull;

/**
 * Wert der Lebenden Persona, den ein Echo je Wahl um 1 hebt (GRW S. 284): Firewall-Upgrade, Prozessbeschleunigung,
 * System-Upgrade und Neurofilter. Code wie in {@code <personabonus>} von {@code metamagic.xml}.
 */
public enum PersonaBonus {
  FIREWALL("firewall"),
  PROCESSOR("processor"),
  SYSTEM("system"),
  BIOFEEDBACK("biofeedback");

  private final @NonNull String code;

  PersonaBonus(@NonNull String code) {
    this.code = code;
  }

  /** Name des Echos, das diesen Wert hebt, aus dem Katalog (z.B. „Firewall-Upgrade“). */
  public @NonNull String getEchoName() {
    return TechniqueDataLoader.getAllTechniques().values().stream()
        .filter(technique -> technique.personaBonus() == this)
        .map(TechniqueData::name)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("Kein Echo für " + code));
  }

  /**
   * Bonus zum Code in {@code <personabonus>}.
   *
   * @throws IllegalArgumentException bei unbekanntem Code
   */
  public static @NonNull PersonaBonus fromCode(@NonNull String code) {
    for (PersonaBonus bonus : values()) {
      if (bonus.code.equals(code)) {
        return bonus;
      }
    }
    throw new IllegalArgumentException("Unbekannter Persona-Bonus: " + code);
  }
}
