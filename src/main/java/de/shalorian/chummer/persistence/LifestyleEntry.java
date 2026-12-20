package de.shalorian.chummer.persistence;

import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

class LifestyleEntry {

  /** Name des Lebensstils (RK S. 167); fehlt in älteren Dateien, dann „Wohnung“. */
  public @NonNull String name = Lifestyle.DEFAULT_NAME;
  /** Ganz permanent gekauft (GRW S. 312); fehlt in älteren Dateien, dann nein. */
  public boolean permanent;
  /** Kaufpreis des permanenten Lebensstils in ¥. */
  public int purchasePrice;
  /** Permanent gekaufte Kategorien ({@code LifestyleCategory}-Name → Kaufpreis in ¥, RK S. 167), nur erweitert. */
  public @NonNull Map<String, Integer> permanentCategories = new LinkedHashMap<>();

  /** Gratis-Anteil aus dem Spielleiter-Modus (ADR-070); fehlt in älteren Dateien, dann 0. */
  public int gmFreeNuyen;
  /** Gratis übernommener Anteil der Kaufpreise bei der Erschaffung (ADR-089); fehlt in älteren Dateien, dann 0. */
  public int freePurchaseNuyen;

  /** {@code LifestyleLevel}-Enum-Name, z.B. {@code "MIDDLE"}. */
  public @NonNull String level = "STREET";
  /** Im Voraus bezahlte Monate, mindestens 1. */
  public int months = 1;
  /** Ausgesetzte Monate in Folge (GRW S. 312); fehlt in Dateien vor ADR-061. */
  public int missedMonths;
  /** Offene Schulden aus Abstiegen in Nuyen; fehlt in Dateien vor ADR-061. */
  public int debt;
  /** Erweiterter Lebensstil (RK S. 160); fehlt in älteren Dateien, dann einfach. */
  public boolean advanced;
  /** {@code LifestyleCategory}-Name → {@code LifestyleGrade}-Name, nur erweitert. */
  public @NonNull Map<String, String> grades = new LinkedHashMap<>();
  /** Namen der Lebensstilgaben und -handicaps, nur erweitert. */
  public @NonNull List<String> qualities = new ArrayList<>();
  /** Mitbewohner bzw. Abhängige (GRW S. 312, RK S. 167). */
  public int roommates;
  /** Nicht legal bzw. ohne SIN (RK S. 167, Verfügbarkeit); fehlt in Dateien vor ADR-081. */
  public boolean illegal;
  /** Kategorien vor einem Zahlungsverzug (RK S. 168), solange die Schuld offen ist; sonst {@code null}. */
  public @Nullable Map<String, String> gradesBeforeArrears;

  public LifestyleEntry() {
  }

  public LifestyleEntry(@NonNull String level, int months, int missedMonths, int debt) {
    this.level = level;
    this.months = months;
    this.missedMonths = missedMonths;
    this.debt = debt;
  }
}
