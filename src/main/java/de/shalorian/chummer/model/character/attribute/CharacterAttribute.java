package de.shalorian.chummer.model.character.attribute;

import de.shalorian.chummer.model.character.creation.KarmaCreationCosts;
import org.jspecify.annotations.NonNull;

public class CharacterAttribute {

  private static final int BP_PER_POINT = 10;

  private final @NonNull AttributeType type;
  private final int min;
  private final int max;
  /** Maximum-Bonus durch Außergewöhnliches Attribut (GRW S. 115). */
  private int exceptionalBonus;
  /** Metagenetische Änderung des Maximums (RK S. 121/124), verschiebt auch das verstärkte Maximum. */
  private int metageneticMaxBonus;
  private int minBonus;
  private int value;

  public CharacterAttribute(@NonNull AttributeType type, @NonNull AttributeRange range) {
    this.type = type;
    this.min = range.min();
    this.max = range.max();
    this.value = range.min();
  }

  public @NonNull AttributeType getType() {
    return type;
  }

  /** Natürliches Minimum, inklusive Bonus durch Metagenetische Verbesserung (RK S. 121). */
  public int getMin() {
    return min + minBonus;
  }

  /**
   * Setzt die Boni der Grenzen zusammen: Minimum (Metagenetische Verbesserung +1, RK S. 121), Maximum durch
   * Außergewöhnliches Attribut (+1, GRW S. 115) und metagenetisches Maximum (Metagenetische Verbesserung +1,
   * Behindertes Attribut −1, RK S. 121/124). Der Wert verschiebt sich um die Änderung des Minimums, damit die gekauften
   * Punkte und ihre BP gleich bleiben (steigt das Minimum, ist der angehobene Punkt frei; sinkt es, fällt er wieder
   * weg), und bleibt innerhalb der neuen Grenzen.
   */
  public void setBonuses(int minBonus, int exceptionalBonus, int metageneticMaxBonus) {
    int shifted = value + minBonus - this.minBonus;
    this.minBonus = minBonus;
    this.exceptionalBonus = exceptionalBonus;
    this.metageneticMaxBonus = metageneticMaxBonus;
    value = Math.clamp(shifted, getMin(), Math.max(getMin(), getMax()));
  }

  /**
   * Verstärktes Maximum: das 1,5-fache des natürlichen Maximums samt Außergewöhnliches Attribut, abgerundet (GRW
   * S. 91); eine metagenetische Änderung verschiebt es um denselben Wert, statt neu mit 1,5 zu rechnen (RK S. 121/124).
   */
  public int getAugmentedMax() {
    return (max + exceptionalBonus) * 3 / 2 + metageneticMaxBonus;
  }

  /**
   * Natürliches Maximum, inklusive Bonus durch die Gabe Außergewöhnliches Attribut und durch metagenetische Wirkungen
   * (Metagenetische Verbesserung +1, Behindertes Attribut −1, RK S. 121/124).
   */
  public int getMax() {
    return max + exceptionalBonus + metageneticMaxBonus;
  }

  public int getValue() {
    return value;
  }

  public void setValue(int newValue) {
    if (newValue < getMin() || newValue > getMax()) {
      throw new IllegalArgumentException(
          "%s: Wert %d liegt außerhalb [%d/%d]".formatted(type, newValue, getMin(), getMax()));
    }
    this.value = newValue;
  }

  /**
   * BP-Kosten für dieses Attribut (Punkte über Rassenminimum × 10, +15 BP auf Rassenmaximum).
   */
  public int getBpCost() {
    return getBpCostForValue(value);
  }

  /**
   * BP-Kosten, die dieses Attribut bei einem hypothetischen Wert hätte — für eine
   * Budget-Vorschau vor einer tatsächlichen Erhöhung (siehe {@link
   * de.shalorian.chummer.model.character.Character#canRaiseAttributeAtCreation}).
   */
  public int getBpCostForValue(int hypotheticalValue) {
    int cost = (hypotheticalValue - getMin()) * BP_PER_POINT;
    if (hypotheticalValue == getMax() && getMin() != getMax()) {
      cost += 15;
    }
    return cost;
  }

  /** Karma der Karma-Erschaffung für den jetzigen Wert: Summe der neuen Stufen × 5 ab dem Minimum (RK S. 45). */
  public int getKarmaCreationCost() {
    return KarmaCreationCosts.attribute(getMin(), value);
  }

  /**
   * Karma-Kosten um dieses Attribut um 1 zu erhöhen (neuer Wert × 5).
   */
  public int getKarmaCost() {
    return (value + 1) * KarmaCreationCosts.PER_ATTRIBUTE_RATING;
  }
}