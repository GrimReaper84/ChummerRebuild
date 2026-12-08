package de.shalorian.chummer.model.character.quality;

import org.jspecify.annotations.NonNull;

/**
 * Eine Wirkung einer Gabe oder eines Handicaps mit Ziel und Zahl, z.B. Katzenhaft: Infiltration +1. In
 * {@code qualities.xml} innerhalb von {@code <bonus>} als
 * {@code <modifier kind="skill_rating" target="Infiltration" value="1"/>}.
 *
 * @param kind   was die Wirkung verändert
 * @param target worauf sie wirkt: Name einer Fertigkeit, {@code group:<Gruppe>}, {@link #SELECT} für die Auswahl
 *               beim Kauf, ein Kategorie- oder Stufenname; leer bei Wirkungen ohne Ziel
 * @param value  Zahl der Wirkung (Bonus, Maximum, Betrag)
 */
public record QualityModifier(@NonNull QualityModifierKind kind, @NonNull String target, int value) {

  /** Ziel, das für die beim Kauf gewählte Fertigkeit steht. */
  public static final String SELECT = "select";

  /** Präfix für Ziele, die alle Fertigkeiten einer Gruppe meinen, z.B. {@code group:Natur}. */
  public static final String GROUP_PREFIX = "group:";

  /** Präfix für Ziele, die alle Fertigkeiten einer {@code SkillCategory} meinen, z.B. {@code category:COMBAT}. */
  public static final String CATEGORY_PREFIX = "category:";
}
