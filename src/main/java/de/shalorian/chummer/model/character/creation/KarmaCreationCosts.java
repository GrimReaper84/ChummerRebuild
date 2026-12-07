package de.shalorian.chummer.model.character.creation;

/**
 * Kosten der Karma-Erschaffung nach der Tabelle des Runner-Kompendiums (S. 45, am Seitenbild geprüft). Die Werte
 * entsprechen der Steigerung in der Karriere, deshalb sind sie auch die einzige Quelle der Karrierekosten: Gesamtkosten einer Stufe sind die Summe der Schritte bis dorthin, also
 * z.B. Aktionsfertigkeit 5 = 4 + 2 × (2 + 3 + 4 + 5) = 32 (Beispiel RK S. 47). Nur reine Formeln, die Anwendung auf
 * einen Charakter steht in {@code Character}.
 */
public final class KarmaCreationCosts {

  /** Karma je neuer Attributstufe (neue Stufe × 5). */
  public static final int PER_ATTRIBUTE_RATING = 5;
  public static final int NEW_ACTIVE_SKILL = 4;
  public static final int PER_ACTIVE_SKILL_RATING = 2;
  public static final int NEW_SKILL_GROUP = 10;
  public static final int PER_SKILL_GROUP_RATING = 5;
  public static final int NEW_KNOWLEDGE_SKILL = 2;
  public static final int PER_KNOWLEDGE_SKILL_RATING = 1;
  public static final int SPECIALIZATION = 2;
  public static final int SPELL = 5;
  public static final int NEW_COMPLEX_FORM = 2;
  public static final int PER_COMPLEX_FORM_RATING = 1;
  /** Karma je Punkt Connectionstufe bzw. Loyalität (RK S. 46). */
  public static final int PER_CONTACT_POINT = 2;
  /** Karma je GP einer Gabe bzw. je GP Bonus eines Handicaps (RK S. 45). */
  public static final int PER_QUALITY_GP = 2;
  /** Karma je Dienst eines gebundenen Geistes bzw. registrierten Sprites (RK S. 46). */
  public static final int PER_SERVICE = 2;
  /** Nuyen je in Ressourcen getauschtem Karma (RK S. 45). */
  public static final int NUYEN_PER_KARMA = 2_500;
  /** Höchstens in Nuyen getauschtes Karma; Reiche Eltern erhöht um das Doppelte ihres GP-Werts (RK S. 45, 107). */
  public static final int MAX_NUYEN_KARMA = 100;
  /** Höchstens so viel Restkarma geht nach Ermessen der Spielleitung ins Spiel (RK S. 46). */
  public static final int MAX_CARRY_OVER = 5;

  private KarmaCreationCosts() {
  }

  /** Summe 2 + 3 + … + {@code rating}, also die Steigerungen über Stufe 1 (0 bei Stufe ≤ 1). */
  private static int stepsAboveOne(int rating) {
    return rating <= 1 ? 0 : rating * (rating + 1) / 2 - 1;
  }

  /** Attribut vom Minimum {@code min} auf {@code value}: Summe der neuen Stufen × 5. */
  public static int attribute(int min, int value) {
    int sum = 0;
    for (int rating = min + 1; rating <= value; rating++) {
      sum += rating * PER_ATTRIBUTE_RATING;
    }
    return sum;
  }

  /** Fertigkeitsgruppe auf {@code rating}: neu 10, dann neue Stufe × 5 (Hexereigruppe 3 = 35). */
  public static int skillGroup(int rating) {
    return rating <= 0 ? 0 : NEW_SKILL_GROUP + PER_SKILL_GROUP_RATING * stepsAboveOne(rating);
  }

  /** Komplexe Form auf {@code rating}: neu 2, dann neue Stufe × 1. */
  public static int complexForm(int rating) {
    return rating <= 0 ? 0 : NEW_COMPLEX_FORM + PER_COMPLEX_FORM_RATING * stepsAboveOne(rating);
  }

  /**
   * Höchstens für Attribute (einschließlich Edge, Magie und Resonanz) ausgebbares Karma: das halbe Startkarma,
   * aufgerundet, plus das Doppelte der GP des Metatyps (RK S. 45). Beispiel: 750 Karma, Mensch → 375.
   */
  public static int attributeCap(int startKarma, int metatypeGp) {
    return (startKarma + 1) / 2 + 2 * metatypeGp;
  }

  /** Restkarma, das ins Spiel geht: höchstens {@value #MAX_CARRY_OVER}, nie negativ (RK S. 46). */
  public static int carryOver(int remaining) {
    return Math.clamp(remaining, 0, MAX_CARRY_OVER);
  }
}
