package de.shalorian.chummer.view.tab;

/**
 * Antwort auf einen Kaufdialog: bezahlen, gratis (Karriere: 0 im Protokoll; Erschaffung: zählt nicht gegen das
 * Ressourcengeld, ADR-089) oder abbrechen.
 */
enum SpendChoice {
  PAY,
  FREE,
  CANCEL
}
