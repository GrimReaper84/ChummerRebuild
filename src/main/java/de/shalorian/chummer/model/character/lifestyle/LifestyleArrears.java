package de.shalorian.chummer.model.character.lifestyle;

/**
 * Ein nicht voll bezahlter Monat im erweiterten Lebensstil (RK S. 168).
 *
 * @param paid         gezahlter Betrag in ¥ (höchstens die Monatskosten)
 * @param paidPoints   LP, die der Betrag nach der Tabelle deckt (abgerundet)
 * @param unpaidPoints LP, die offen bleiben
 * @param dice         Würfel der Spielleitung: unbezahlte LP × 2, Vermieter ±2, nie unter 0
 * @param debtAdded    neue Schuld: Monatskosten − gezahlt
 */
public record LifestyleArrears(int paid, int paidPoints, int unpaidPoints, int dice, int debtAdded) {
}
