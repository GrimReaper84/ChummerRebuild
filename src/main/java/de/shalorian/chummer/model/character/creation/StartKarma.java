package de.shalorian.chummer.model.character.creation;

import org.jspecify.annotations.NonNull;

/**
 * Vorschläge für das Startkarma der Karma-Erschaffung (RK S. 44): 750 für eine typische Kampagne, 500 für einfachere,
 * bis 1.000 für Kampagnen mit teuren Charakteroptionen. Die Spielleitung darf jeden anderen Wert festlegen.
 */
public enum StartKarma {
  EASY(500, "einfach"),
  NORMAL(750, "normal"),
  ADVANCED(1_000, "fortgeschritten");

  /** Kleinstes und größtes frei eingebbares Startkarma (Annahme Plan, kein Buchwert). */
  public static final int MIN = 100;
  public static final int MAX = 5_000;

  private final int karma;
  private final @NonNull String label;

  StartKarma(int karma, @NonNull String label) {
    this.karma = karma;
    this.label = label;
  }

  public int getKarma() {
    return karma;
  }

  /** Kurzbeschreibung für den Dialog, z.B. „normal“. */
  public @NonNull String getLabel() {
    return label;
  }
}
