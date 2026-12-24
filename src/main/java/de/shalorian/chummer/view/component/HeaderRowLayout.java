package de.shalorian.chummer.view.component;

/** Rechnung hinter {@link HeaderRow}: ob linker und rechter Teil einer Kopfleiste in eine Zeile passen. */
final class HeaderRowLayout {

  private HeaderRowLayout() {
  }

  /**
   * Ob beide Teile mit Abstand nebeneinander passen; mit nur einem Teil immer.
   *
   * @param width    verfügbare Breite
   * @param leading  Wunschbreite des linken Teils, {@code 0} ohne linken Teil
   * @param trailing Wunschbreite des rechten Teils, {@code 0} ohne rechten Teil
   * @param gap      Mindestabstand zwischen beiden
   */
  static boolean oneLine(double width, double leading, double trailing, double gap) {
    if (leading <= 0 || trailing <= 0) {
      return true;
    }
    return leading + gap + trailing <= width;
  }
}
