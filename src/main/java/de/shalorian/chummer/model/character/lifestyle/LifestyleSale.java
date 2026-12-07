package de.shalorian.chummer.model.character.lifestyle;

/**
 * Ergebnis des Verkaufs eines permanenten Lebensstils bzw. einer Kategorie (GRW S. 312, RK S. 167).
 *
 * @param dice     Anzahl W6 (2, ohne SIN-Mensch oder in Eile 1)
 * @param roll     Würfelsumme
 * @param proceeds Erlös in ¥: Würfelsumme × 10 % des Kaufpreises
 */
public record LifestyleSale(int dice, int roll, int proceeds) {
}
