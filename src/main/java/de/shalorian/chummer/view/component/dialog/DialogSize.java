package de.shalorian.chummer.view.component.dialog;

/** Breite eines Dialogs; die Höhe folgt dem Inhalt. */
public enum DialogSize {

  /** Kurze Meldung, Rückfrage oder eine einzelne Eingabe. */
  S(450),
  /** Bestätigung mit Auswirkungen. */
  M(510),
  /** Auswahl aus einer Liste. */
  L(670),
  /** Formular mit mehreren Bereichen. */
  XL(900),
  /** Katalog mit Liste und Einzelheiten. */
  XXL(1020);

  private final double width;

  DialogSize(double width) {
    this.width = width;
  }

  public double getWidth() {
    return width;
  }
}
