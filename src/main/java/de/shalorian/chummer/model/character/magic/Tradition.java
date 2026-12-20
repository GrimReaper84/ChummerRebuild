package de.shalorian.chummer.model.character.magic;

import de.shalorian.chummer.model.character.attribute.AttributeType;
import org.jspecify.annotations.NonNull;

/**
 * Magische Tradition eines Magier-Charakters. SR4-Grundregelwerk S. 118 nennt Hermetik und
 * Schamanismus als die beiden verbreitetsten Traditionen und bildet damit den GRW-Kern ab —
 * Spieler:innen können laut Regelwerk auch eigene Traditionen entwickeln, dieses erweiterte
 * Subsystem ist bewusst nicht Teil dieser Version (siehe {@code docs/magie_analyse.md}). Den Entzug widersteht man mit
 * Willenskraft plus dem Attribut der Tradition (GRW S. 210); den Würfelpool rechnet
 * {@code Character.getDrainResistancePool()}.
 */
public enum Tradition {
  HERMETIC("Hermetisch", AttributeType.LOG),
  SHAMANIC("Schamanistisch", AttributeType.CHA);

  private final @NonNull String displayName;
  private final @NonNull AttributeType drainAttribute;

  Tradition(@NonNull String displayName, @NonNull AttributeType drainAttribute) {
    this.displayName = displayName;
    this.drainAttribute = drainAttribute;
  }

  /** Attribut neben Willenskraft gegen Entzug: Logik bei Hermetikern, Charisma bei Schamanen (GRW S. 210). */
  public @NonNull AttributeType getDrainAttribute() {
    return drainAttribute;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }

  /** Formel als Kurztext, z.B. „WIL + LOG“. */
  public @NonNull String getDrainFormula() {
    return AttributeType.WIL.getAbbreviation() + " + " + drainAttribute.getAbbreviation();
  }
}
