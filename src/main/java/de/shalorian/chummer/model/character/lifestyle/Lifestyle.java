package de.shalorian.chummer.model.character.lifestyle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Der gekaufte Lebensstil eines Charakters: Stufe und Anzahl im Voraus bezahlter Monate, im Karrieremodus dazu der
 * Rückstand ausgesetzter Monate und offene Schulden (GRW S. 312, nur mit der Regel-Einstellung genutzt).
 * SR4-Grundregelwerk S. 111: ein Lebensstil je Charakter, auf Wunsch mehrere Monate im Voraus bezahlt.
 * Jeder Charakter hat genau einen Lebensstil (Default
 * {@link LifestyleLevel#STREET}, 1 Monat — kostenlos), er wird deshalb nie {@code null}.
 *
 * <p>Mit dem Runner-Kompendium kann er <b>erweitert</b> sein (RK S. 160–172): fünf Kategorien mit Stufen und
 * Lebensstilgaben ergeben Lebensstilpunkte, die über {@link LifestylePoints} die Kosten bestimmen. {@link #getLevel()}
 * liefert dann die entsprechende GRW-Stufe (Startkapital, Bogen). Mitbewohner kosten in beiden Modi +10 % je Person
 * (GRW S. 312, RK S. 167).
 */
public class Lifestyle {

  /** Mindestens ein Monat muss bezahlt sein (eine Unterkunft braucht jeder, GRW S. 111). */
  public static final int MIN_MONTHS = 1;
  /** Aufschlag in Prozent je Mitbewohner bzw. Abhängigem (GRW S. 312, RK S. 167). */
  public static final int PERCENT_PER_ROOMMATE = 10;
  /** Würfel je unbezahltem Lebensstilpunkt beim Zahlungsverzug (RK S. 168). */
  public static final int ARREARS_DICE_PER_POINT = 2;

  /** Gratis-Anteil (Nuyen) aus dem Spielleiter-Modus bei der Erschaffung, ADR-070; zählt nicht ins Restgeld. */
  private int gmFreeNuyen;
  private @NonNull LifestyleLevel level;
  private int months;
  private int missedMonths;
  private int debt;
  /** Vom Treuhandfonds bezahlt (RK S. 107): keine Kosten, Stufe fest; folgt der Gabe, wird nicht gespeichert. */
  private boolean funded;
  /** Kostenänderung in Prozent aus Gaben (z.B. Ogermagen −20, RK S. 121); folgt den Gaben, wird nicht gespeichert. */
  private int costPercent;
  private boolean advanced;
  private final Map<LifestyleCategory, LifestyleGrade> grades = new EnumMap<>(LifestyleCategory.class);
  private final List<LifestyleQualityData> qualities = new ArrayList<>();
  private int roommates;
  /** Kategorien vor einem Zahlungsverzug (RK S. 168); kehren zurück, wenn die Schuld bezahlt ist. */
  private @Nullable Map<LifestyleCategory, LifestyleGrade> gradesBeforeArrears;

  public Lifestyle() {
    this(LifestyleLevel.STREET, MIN_MONTHS);
  }

  /**
   * Lebensstil mit Stufe und Anzahl im Voraus bezahlter Monate.
   *
   * @throws IllegalArgumentException bei weniger als {@value #MIN_MONTHS} Monat
   */
  public Lifestyle(@NonNull LifestyleLevel level, int months) {
    this.level = level;
    setMonths(months);
  }

  /** GRW-Stufe; im erweiterten Modus die höchste Stufe, deren LP die eigenen nicht übersteigen. */
  public @NonNull LifestyleLevel getLevel() {
    return advanced ? LifestylePoints.levelFor(getPoints()) : level;
  }

  /**
   * Setzt die GRW-Stufe. Im erweiterten Modus stehen danach alle Kategorien auf dieser Stufe und die Lebensstilgaben
   * entfallen (so legt etwa der Treuhandfonds seinen Lebensstil fest, RK S. 107).
   */
  public void setLevel(@NonNull LifestyleLevel level) {
    this.level = level;
    if (advanced) {
      setAllGrades(LifestyleGrade.of(level));
      qualities.clear();
    }
  }

  // --- Erweiterter Lebensstil (RK S. 160–172) ---

  public boolean isAdvanced() {
    return advanced;
  }

  /**
   * Wechselt den Modus. Nach erweitert stehen alle Kategorien auf der bisherigen Stufe, was dieselben Kosten ergibt
   * (RK S. 160); zurück nach einfach gilt {@link LifestylePoints#levelFor}, Lebensstilgaben entfallen.
   */
  public void setAdvanced(boolean advanced) {
    if (advanced == this.advanced) {
      return;
    }
    if (advanced) {
      setAllGrades(LifestyleGrade.of(level));
    } else {
      level = getLevel();
      grades.clear();
      qualities.clear();
      gradesBeforeArrears = null;
    }
    this.advanced = advanced;
  }

  private void setAllGrades(@NonNull LifestyleGrade grade) {
    for (LifestyleCategory category : LifestyleCategory.values()) {
      grades.put(category, grade);
    }
  }

  /** Stufen aller Kategorien (eine veränderbare Kopie, etwa als Entwurf einer Änderung). */
  public @NonNull Map<LifestyleCategory, LifestyleGrade> getGrades() {
    Map<LifestyleCategory, LifestyleGrade> copy = new EnumMap<>(LifestyleCategory.class);
    for (LifestyleCategory category : LifestyleCategory.values()) {
      copy.put(category, getGrade(category));
    }
    return copy;
  }

  /** Stufe einer Kategorie; im einfachen Modus die der GRW-Stufe entsprechende. */
  public @NonNull LifestyleGrade getGrade(@NonNull LifestyleCategory category) {
    LifestyleGrade grade = grades.get(category);
    return grade != null ? grade : LifestyleGrade.of(level);
  }

  /**
   * Setzt die Stufe einer Kategorie (nur erweitert).
   *
   * @throws IllegalArgumentException wenn die Kategorie die Stufe nicht kennt
   * @throws IllegalStateException    im einfachen Modus
   */
  public void setGrade(@NonNull LifestyleCategory category, @NonNull LifestyleGrade grade) {
    if (!advanced) {
      throw new IllegalStateException("Kategorien gibt es nur im erweiterten Lebensstil");
    }
    if (!grade.isAllowedFor(category)) {
      throw new IllegalArgumentException(category.getDisplayName() + " kennt die Stufe " + grade.getDisplayName()
          + " nicht");
    }
    grades.put(category, grade);
  }

  public @NonNull List<LifestyleQualityData> getQualities() {
    return Collections.unmodifiableList(qualities);
  }

  /**
   * Warum {@code data} nicht hinzukommen kann, oder {@code null}: nur erweitert, nicht doppelt, eine Stufe bzw.
   * Variante je Gruppe, Ausschlüsse in beide Richtungen.
   */
  public @Nullable String getQualityProblem(@NonNull LifestyleQualityData data) {
    return advanced ? qualityProblem(qualities, data) : "Nur im erweiterten Lebensstil (RK S. 169)";
  }

  /** Warum {@code data} nicht zu {@code existing} passt (doppelt, Gruppe, Ausschluss), oder {@code null}. */
  public static @Nullable String qualityProblem(@NonNull List<LifestyleQualityData> existing,
      @NonNull LifestyleQualityData data) {
    for (LifestyleQualityData q : existing) {
      if (q.name().equals(data.name())) {
        return "Bereits gewählt";
      }
      if (data.group() != null && data.group().equals(q.group())) {
        return "Nur eine Stufe bzw. Variante von „%s“".formatted(data.group());
      }
      if (data.excludes().contains(q.name()) || q.excludes().contains(data.name())) {
        return "Nicht zusammen mit " + q.name();
      }
    }
    return null;
  }

  /**
   * Fügt eine Lebensstilgabe bzw. ein -handicap hinzu.
   *
   * @throws IllegalArgumentException mit dem Grund aus {@link #getQualityProblem}
   */
  public void addQuality(@NonNull LifestyleQualityData data) {
    String problem = getQualityProblem(data);
    if (problem != null) {
      throw new IllegalArgumentException(problem);
    }
    qualities.add(data);
  }

  public void removeQuality(@NonNull LifestyleQualityData data) {
    qualities.remove(data);
  }

  /**
   * Lebensstilpunkte: Kategorien plus Gaben minus Handicaps, nie unter 0 (RK S. 160, 169); im einfachen Modus die
   * entsprechende Summe der Stufe (alle fünf Kategorien gleich).
   */
  public int getPoints() {
    return advanced ? pointsOf(grades, qualities)
        : LifestyleGrade.of(level).getPoints() * LifestyleCategory.values().length;
  }

  /** LP dieser Kategorien und Lebensstilgaben, nie unter 0 (RK S. 160, 169). */
  public static int pointsOf(@NonNull Map<LifestyleCategory, LifestyleGrade> grades,
      @NonNull List<LifestyleQualityData> qualities) {
    int sum = grades.values().stream().mapToInt(LifestyleGrade::getPoints).sum()
        + qualities.stream().mapToInt(LifestyleQualityData::points).sum();
    return Math.max(0, sum);
  }

  /** Mitbewohner bzw. Abhängige, die mitversorgt werden. */
  public int getRoommates() {
    return roommates;
  }

  public void setRoommates(int roommates) {
    if (roommates < 0) {
      throw new IllegalArgumentException("Mitbewohner können nicht negativ sein");
    }
    this.roommates = roommates;
  }

  public int getMonths() {
    return months;
  }

  /**
   * Setzt die Anzahl im Voraus bezahlter Monate.
   *
   * @throws IllegalArgumentException bei weniger als {@value #MIN_MONTHS} Monat
   */
  public void setMonths(int months) {
    if (months < MIN_MONTHS) {
      throw new IllegalArgumentException(
          "Lebensstil muss für mindestens %d Monat bezahlt werden".formatted(MIN_MONTHS));
    }
    this.months = months;
  }

  /** Gesamtkosten in Nuyen: Monatskosten × Monate; 0, wenn ein Treuhandfonds zahlt. */
  public int getNuyenCost() {
    return funded ? 0 : getMonthlyCost() * months;
  }

  /**
   * Monatskosten: einfach nach der Stufe, erweitert nach den Lebensstilpunkten (RK S. 160), jeweils mit
   * {@link #withPercent} (Gaben und Mitbewohner).
   */
  public int getMonthlyCost() {
    return advanced ? withPercent(LifestylePoints.costOf(getPoints())) : monthlyCostOf(level);
  }

  /** Monatskosten einer GRW-Stufe mit {@link #withPercent}, für die Vorschau beim Stufenwechsel. */
  public int monthlyCostOf(@NonNull LifestyleLevel target) {
    return withPercent(target.getMonthlyCost());
  }

  /** Monatskosten erweitert mit diesen Kategorien und Lebensstilgaben, für die Vorschau einer Änderung. */
  public int monthlyCostOf(@NonNull Map<LifestyleCategory, LifestyleGrade> targetGrades,
      @NonNull List<LifestyleQualityData> targetQualities) {
    return withPercent(LifestylePoints.costOf(pointsOf(targetGrades, targetQualities)));
  }

  /**
   * Grundkosten mit den Prozenten aus Gaben (z.B. Ogermagen −20, RK S. 121) und +10 % je Mitbewohner; die Prozente
   * addieren sich (Annahme Plan 5a). Auf ganze ¥ abgerundet.
   */
  private int withPercent(int baseCost) {
    return baseCost * (100 + costPercent + PERCENT_PER_ROOMMATE * roommates) / 100;
  }

  /** Setzt die Kostenänderung in Prozent; nur aus den Gaben des Charakters abgeleitet. */
  public void setCostPercent(int costPercent) {
    this.costPercent = costPercent;
  }

  /** Ob ein Treuhandfonds den Lebensstil dauerhaft bezahlt (RK S. 107). */
  public boolean isFunded() {
    return funded;
  }

  /** Setzt, ob ein Treuhandfonds zahlt; nur aus den Gaben des Charakters abgeleitet. */
  public void setFunded(boolean funded) {
    this.funded = funded;
  }

  /**
   * Bezahlt einen weiteren Monat (Karrieremodus, GRW S. 310). Gebucht wird beim Aufrufer. Eine Zahlung hebt den
   * Rückstand ausgesetzter Monate auf (S. 312); offene Schulden bleiben.
   */
  public void payMonth() {
    months++;
    missedMonths = 0;
  }

  /**
   * Wechselt im Karrieremodus auf eine andere Stufe; der erste Monat der neuen Stufe ist bezahlt (Monate = 1), ein
   * Rückstand entfällt damit.
   */
  public void changeLevel(@NonNull LifestyleLevel newLevel) {
    level = newLevel;
    months = MIN_MONTHS;
    missedMonths = 0;
  }

  /**
   * Ändert im Karrieremodus den erweiterten Lebensstil (Kategorien und Lebensstilgaben) wie einen Stufenwechsel: der
   * erste Monat ist bezahlt, ein gemerkter Stand vor einem Verzug entfällt.
   */
  public void changeAdvanced(@NonNull Map<LifestyleCategory, LifestyleGrade> newGrades,
      @NonNull List<LifestyleQualityData> newQualities) {
    grades.clear();
    grades.putAll(newGrades);
    qualities.clear();
    qualities.addAll(newQualities);
    months = MIN_MONTHS;
    gradesBeforeArrears = null;
  }

  /**
   * Was ein nicht voll bezahlter Monat im erweiterten Lebensstil bedeutet (RK S. 168): bezahlte LP nach der Tabelle,
   * unbezahlte LP, Würfel (unbezahlte LP × 2, Vermieter ±2) und die Schuld (Monatskosten − gezahlt).
   */
  public @NonNull LifestyleArrears arrearsOutcome(int paid) {
    int monthly = getMonthlyCost();
    int base = monthly == 0 ? 0 : (int) ((long) Math.min(paid, monthly) * LifestylePoints.costOf(getPoints()) / monthly);
    int paidPoints = Math.min(getPoints(), LifestylePoints.paidPoints(base));
    int unpaid = getPoints() - paidPoints;
    int dice = unpaid == 0 ? 0 : Math.max(0, unpaid * ARREARS_DICE_PER_POINT
        + qualities.stream().mapToInt(LifestyleQualityData::arrearsDice).sum());
    return new LifestyleArrears(Math.min(paid, monthly), paidPoints, unpaid, dice, Math.max(0, monthly - paid));
  }

  /**
   * Wendet einen nicht voll bezahlten Monat an (RK S. 168): die Kategorien sinken auf die gewählten Stufen, die Schuld
   * wächst. Die bezahlten Monate bleiben wie beim Aussetzen nach GRW S. 312. Der Stand davor wird gemerkt, bis die
   * Schuld bezahlt ist.
   *
   * @throws IllegalArgumentException wenn eine Zielstufe nicht zur Kategorie gehört oder höher ist als die jetzige
   */
  public void applyArrears(@NonNull LifestyleArrears arrears, @NonNull Map<LifestyleCategory, LifestyleGrade> targets) {
    Map<LifestyleCategory, LifestyleGrade> before = new EnumMap<>(grades);
    targets.forEach((category, target) -> {
      if (!target.isAllowedFor(category) || target.getPoints() > getGrade(category).getPoints()) {
        throw new IllegalArgumentException(category.getDisplayName() + " kann nicht auf " + target.getDisplayName()
            + " sinken");
      }
    });
    grades.putAll(targets);
    if (gradesBeforeArrears == null) {
      gradesBeforeArrears = before;
    }
    debt += arrears.debtAdded();
  }

  /** LP, die das Senken der Kategorien auf diese Zielstufen kostet. */
  public int pointsLostBy(@NonNull Map<LifestyleCategory, LifestyleGrade> targets) {
    int lost = 0;
    for (Map.Entry<LifestyleCategory, LifestyleGrade> e : targets.entrySet()) {
      lost += Math.max(0, getGrade(e.getKey()).getPoints() - e.getValue().getPoints());
    }
    return lost;
  }

  /** Kategorien vor dem ersten Verzug seit der letzten Tilgung, oder {@code null}. */
  public @Nullable Map<LifestyleCategory, LifestyleGrade> getGradesBeforeArrears() {
    return gradesBeforeArrears == null ? null : Collections.unmodifiableMap(gradesBeforeArrears);
  }

  /**
   * Was ein ausgesetzter Monat mit diesem Wurf bewirken würde, ohne etwas zu ändern (GRW S. 312): Der Rückstand wächst
   * um eins. Ist der Wurf eines Würfels höchstens so hoch wie die Zahl der ausgesetzten Monate in Folge, sinkt der
   * Lebensstil um eine Stufe, und der Charakter schuldet die Kosten eines Monats der früheren Stufe. So kann die
   * Oberfläche das Ergebnis buchen, bevor sie es mit {@link #skipMonth(int)} anwendet.
   *
   * @param roll Augenzahl des Würfels (1–6)
   * @throws IllegalArgumentException bei einem Wurf außerhalb 1–6
   * @throws IllegalStateException    auf einer kostenlosen Stufe, die nichts auszusetzen hat und nicht sinken kann
   */
  public @NonNull MissedPaymentResult skipOutcome(int roll) {
    if (roll < 1 || roll > 6) {
      throw new IllegalArgumentException("Wurf muss zwischen 1 und 6 liegen: " + roll);
    }
    if (level.getMonthlyCost() == 0) {
      throw new IllegalStateException("Ein kostenloser Lebensstil kann nicht ausgesetzt werden");
    }
    int missed = missedMonths + 1;
    if (roll > missed) {
      return new MissedPaymentResult(roll, missed, false, 0, level);
    }
    return new MissedPaymentResult(roll, missed, true, getMonthlyCost(), level.lower());
  }

  /**
   * Setzt einen Monat aus und wendet {@link #skipOutcome(int)} an. Nach einem Abstieg beginnt der Rückstand neu
   * (Nutzerentscheidung 2026-11-18); die bezahlten Monate bleiben unverändert.
   */
  public @NonNull MissedPaymentResult skipMonth(int roll) {
    MissedPaymentResult result = skipOutcome(roll);
    level = result.level();
    debt += result.debtAdded();
    missedMonths = result.downgraded() ? 0 : result.missedMonths();
    return result;
  }

  /** Ausgesetzte Monate in Folge seit der letzten Zahlung. */
  public int getMissedMonths() {
    return missedMonths;
  }

  /** Offene Schulden aus Abstiegen in Nuyen. */
  public int getDebt() {
    return debt;
  }

  /** Stellt Rückstand und Schulden aus einer Speicherdatei wieder her (negative Werte werden zu 0). */
  public void restoreArrears(int missedMonths, int debt) {
    this.missedMonths = Math.max(0, missedMonths);
    this.debt = Math.max(0, debt);
  }

  /**
   * Tilgt die offenen Schulden; gebucht wird beim Aufrufer. Im erweiterten Lebensstil kehren dabei die Kategorien von
   * vor dem Verzug zurück (RK S. 168).
   */
  public void payDebt() {
    debt = 0;
    if (gradesBeforeArrears != null) {
      grades.putAll(gradesBeforeArrears);
      gradesBeforeArrears = null;
    }
  }

  /** Stellt den erweiterten Teil aus einer Speicherdatei wieder her (ohne Prüfungen). */
  public void restoreAdvanced(@NonNull Map<LifestyleCategory, LifestyleGrade> savedGrades,
      @NonNull List<LifestyleQualityData> savedQualities,
      @Nullable Map<LifestyleCategory, LifestyleGrade> savedBeforeArrears) {
    advanced = true;
    setAllGrades(LifestyleGrade.of(level));
    savedGrades.forEach((c, g) -> {
      if (g.isAllowedFor(c)) {
        grades.put(c, g);
      }
    });
    qualities.clear();
    qualities.addAll(savedQualities);
    gradesBeforeArrears = savedBeforeArrears == null ? null : new EnumMap<>(savedBeforeArrears);
  }

  /** Gratis-Anteil (Nuyen) aus dem Spielleiter-Modus bei der Erschaffung (ADR-070). */
  public int getGmFreeNuyen() {
    return gmFreeNuyen;
  }

  public void setGmFreeNuyen(int gmFreeNuyen) {
    this.gmFreeNuyen = Math.max(0, gmFreeNuyen);
  }
}
