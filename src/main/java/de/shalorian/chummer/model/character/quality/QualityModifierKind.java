package de.shalorian.chummer.model.character.quality;

import java.util.Arrays;
import java.util.Locale;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Art einer parametrisierten Gaben-Wirkung ({@link QualityModifier}). In {@code qualities.xml} steht die Art klein
 * geschrieben im Attribut {@code kind}, z.B. {@code kind="skill_rating"}.
 */
public enum QualityModifierKind {
  /** Wert einer aktiven Fertigkeit; Ziel: Fertigkeit, {@code group:<Gruppe>} oder {@code select}. */
  SKILL_RATING,
  /** Wert aller Wissensfertigkeiten einer Kategorie, höchstens 6; Ziel: {@code KnowledgeSkillCategory}-Name. */
  KNOWLEDGE_RATING,
  /** Würfel im Pool einer aktiven Fertigkeit; Ziel wie bei {@link #SKILL_RATING}. */
  SKILL_DICE,
  /** Höchstwert einer aktiven Fertigkeit; Ziel wie bei {@link #SKILL_RATING}, Wert ist das Maximum. */
  SKILL_MAX,
  /** Zusätzliche Kästchen im körperlichen Zustandsmonitor; ohne Ziel. */
  PHYSICAL_BOXES,
  /** Reaktion für Charaktere ohne andere Reaktions- oder Initiativesteigerung; ohne Ziel. */
  REACTION_UNAUGMENTED,
  /** Zusätzliche Muttersprachen; ohne Ziel. */
  NATIVE_LANGUAGES,
  /** Zusätzliche BP, die bei der Erschaffung in Ressourcen fließen dürfen; ohne Ziel. */
  RESOURCE_BP_MAX,
  /** Startgeld außerhalb der Ressourcen in ¥, das als Schuld (plus Zins) zurückgezahlt wird; ohne Ziel. */
  DEBT_NUYEN,
  /** Dauerhaft bezahlter Lebensstil; Ziel: Lebensstilstufe, Wert: Taschengeld in ¥ je Monat. */
  TRUST_FUND,
  /** Anzahl der Gegenstände, die bei der Erschaffung bis Verfügbarkeit 20 gekauft werden dürfen; ohne Ziel. */
  AVAILABILITY_EXCEPTION,
  /** Natürliches Minimum eines Attributs; Ziel: {@code AttributeType}-Name oder {@code select}. */
  ATTRIBUTE_MIN,
  /** Natürliches Maximum eines Attributs, das verstärkte Maximum ändert sich um denselben Wert; Ziel wie oben. */
  ATTRIBUTE_MAX,
  /** Bewegungsweiten Gehen und Laufen in Prozent (z.B. +50, −50); ohne Ziel. */
  MOVEMENT_PERCENT,
  /** Lebensstilkosten in Prozent (z.B. −20); ohne Ziel. */
  LIFESTYLE_COST_PERCENT,
  /**
   * Wechselbalg (RK S. 77–78): GP für metagenetische Gaben, die gewählt werden müssen und bis zu dieser Höhe nicht
   * gegen die 35-GP-Grenze zählen; ohne Ziel.
   */
  CHANGELING_GIFT_BUDGET,
  /** Wechselbalg: GP aus metagenetischen Handicaps, Pflicht und außerhalb der 35-GP-Grenze wie oben; ohne Ziel. */
  CHANGELING_HANDICAP_BUDGET,
  /**
   * Drake (RK S. 80): Änderung eines Attributs in Drake-Gestalt, auch an Minimum und Maximum; Ziel:
   * {@code AttributeType}-Name. Nur angezeigt, nicht auf die metamenschliche Gestalt angewendet.
   */
  DRACOFORM_ATTRIBUTE;

  /** Art zum XML-Namen, oder {@code null} bei unbekanntem Namen. */
  public static @Nullable QualityModifierKind fromXml(@NonNull String name) {
    return Arrays.stream(values()).filter(k -> k.name().equals(name.toUpperCase(Locale.ROOT))).findFirst()
        .orElse(null);
  }
}
