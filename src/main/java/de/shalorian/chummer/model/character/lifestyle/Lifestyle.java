package de.shalorian.chummer.model.character.lifestyle;

import de.shalorian.chummer.model.character.equipment.AvailabilityInterval;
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
 * Jeder Charakter hat mindestens einen Lebensstil (Default {@link LifestyleLevel#STREET}, 1 Monat — kostenlos); mit dem
 * Runner-Kompendium auch mehrere, z.B. Wohnung und Unterschlupf (RK S. 167, siehe {@code Equipment}).
 *
 * <p><b>Permanenter Kauf</b> (GRW S. 312): Für das Hundertfache der Monatskosten gehört der Lebensstil dem Charakter,
 * danach fallen keine Monatskosten mehr an. Ab Mittelschicht lässt er sich wieder verkaufen; der Erlös ist die
 * Würfelsumme × 10 % des Kaufpreises (2W6, ohne Handicap SIN-Mensch oder in Eile 1W6). Erweitert lassen sich auch einzelne
 * Kategorien kaufen (RK S. 167): Preis ist ihr Anteil an den LP × Monatskosten × 100, danach kosten nur noch die übrigen
 * LP. Das Buch regelt nicht, wie sich Gekauftes ändern lässt; als Hausregel (ADR-089) kostet ein Ausbau 100 × den Anstieg
 * der Monatskosten, Senken erstattet nichts, und die gemerkten Kaufpreise folgen ({@link LifestyleUpgrade}).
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
  /** Ein permanenter Kauf kostet so viele Monatskosten (GRW S. 312). */
  public static final int PERMANENT_MONTHS = 100;
  /** Erlös je Würfelauge beim Verkauf in Prozent des Kaufpreises (GRW S. 312). */
  public static final int SALE_PERCENT_PER_PIP = 10;
  /** Tage je Monat für den Tagespreis (RK S. 166). */
  private static final int DAYS_PER_MONTH = 30;
  /** Ab so vielen Kategorie-LP enthält der Lebensstil ein Fahrzeug, ab der zweiten Grenze zwei (RK S. 168). */
  private static final int ONE_VEHICLE_POINTS = 20;
  private static final int TWO_VEHICLES_POINTS = 25;
  /** Name eines neuen Charakters für seinen ersten Lebensstil. */
  public static final String DEFAULT_NAME = "Wohnung";

  private static final String FUNDED_LOCK = "Bezahlt der Treuhandfonds (RK S. 107)";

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
  private @NonNull String name = DEFAULT_NAME;
  private boolean permanent;
  /** Beim permanenten Kauf gezahlter Preis; spätere Prozentänderungen ändern ihn nicht (Annahme Plan 5b). */
  private int purchasePrice;
  /** Permanent gekaufte Kategorien mit ihrem Kaufpreis (RK S. 167). */
  private final Map<LifestyleCategory, Integer> permanentCategories = new EnumMap<>(LifestyleCategory.class);
  /**
   * Gratis übernommener Anteil der Kaufpreise bei der Erschaffung (besetzt, erbeutet; ADR-089); zählt nicht ins
   * Restgeld und ist nie größer als die Summe der Kaufpreise.
   */
  private int freePurchaseNuyen;
  /** Nicht legal oder ohne SIN erworben, z.B. ein Unterschlupf (RK S. 167); bestimmt die Verfügbarkeit. */
  private boolean illegal;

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

  /** Name zur Unterscheidung mehrerer Lebensstile, z.B. „Wohnung“ oder „Unterschlupf“. */
  public @NonNull String getName() {
    return name;
  }

  /**
   * Benennt den Lebensstil um.
   *
   * @throws IllegalArgumentException bei leerem Namen
   */
  public void setName(@NonNull String name) {
    if (name.isBlank()) {
      throw new IllegalArgumentException("Ein Lebensstil braucht einen Namen");
    }
    this.name = name.strip();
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
   * (RK S. 160); zurück nach einfach gilt {@link LifestylePoints#levelFor}, Lebensstilgaben und einzeln gekaufte
   * Kategorien entfallen. Den Kaufpreis eines ganz permanenten Lebensstils passt {@link #upgradeOfSimple()} mit
   * {@link #applyUpgrade} an (ADR-089).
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
      permanentCategories.clear();
      clampFreePurchase();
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

  /**
   * Gesamtkosten in Nuyen: permanente Käufe plus Monatskosten × Monate (ein ganz permanenter Lebensstil kostet keine
   * Monate mehr); 0, wenn ein Treuhandfonds zahlt.
   */
  public int getNuyenCost() {
    if (funded) {
      return 0;
    }
    return getPurchasedTotal() + getMonthlyCost() * months;
  }

  /** Summe aller Kaufpreise: ganzer Lebensstil plus einzeln gekaufte Kategorien. */
  public int getPurchasedTotal() {
    return purchasePrice + permanentCategories.values().stream().mapToInt(Integer::intValue).sum();
  }

  /**
   * Monatskosten: einfach nach der Stufe, erweitert nach den Lebensstilpunkten (RK S. 160), jeweils mit
   * {@link #withPercent} (Gaben und Mitbewohner). Ganz permanent gekauft 0 (GRW S. 312); mit permanent gekauften
   * Kategorien zählen nur die übrigen LP (RK S. 167).
   */
  public int getMonthlyCost() {
    if (permanent) {
      return 0;
    }
    return advanced ? withPercent(LifestylePoints.costOf(getRunningPoints())) : monthlyCostOf(level);
  }

  /**
   * LP, die monatlich bezahlt werden: alle außer den permanent gekauften Kategorien; Lebensstilgaben und -handicaps
   * bleiben dabei (Annahme Plan 5b), nie unter 0.
   */
  public int getRunningPoints() {
    if (!advanced || permanentCategories.isEmpty()) {
      return getPoints();
    }
    return pointsOf(runningGrades(grades), qualities);
  }

  /** Diese Kategorien ohne die permanent gekauften (RK S. 167). */
  private @NonNull Map<LifestyleCategory, LifestyleGrade> runningGrades(
      @NonNull Map<LifestyleCategory, LifestyleGrade> all) {
    Map<LifestyleCategory, LifestyleGrade> running = new EnumMap<>(LifestyleCategory.class);
    running.putAll(all);
    permanentCategories.keySet().forEach(running::remove);
    return running;
  }

  /** Monatskosten einer GRW-Stufe mit {@link #withPercent}, für die Vorschau beim Stufenwechsel. */
  public int monthlyCostOf(@NonNull LifestyleLevel target) {
    return withPercent(target.getMonthlyCost());
  }

  /**
   * Monatskosten erweitert mit diesen Kategorien und Lebensstilgaben, für die Vorschau einer Änderung; permanent
   * gekaufte Kategorien zählen nicht mit (RK S. 167).
   */
  public int monthlyCostOf(@NonNull Map<LifestyleCategory, LifestyleGrade> targetGrades,
      @NonNull List<LifestyleQualityData> targetQualities) {
    return withPercent(LifestylePoints.costOf(pointsOf(runningGrades(targetGrades), targetQualities)));
  }

  /**
   * Grundkosten mit den Prozenten aus Gaben (z.B. Ogermagen −20, RK S. 121) und +10 % je Mitbewohner; die Prozente
   * addieren sich (Annahme Plan 5a). Auf ganze ¥ abgerundet.
   */
  private int withPercent(int baseCost) {
    return withPercent(baseCost, roommates);
  }

  private int withPercent(int baseCost, int withRoommates) {
    return baseCost * (100 + costPercent + PERCENT_PER_ROOMMATE * withRoommates) / 100;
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
    if (permanent) {
      throw new IllegalStateException("Ein permanenter Lebensstil kostet keine Monate");
    }
    months++;
    missedMonths = 0;
  }

  /**
   * Wechselt im Karrieremodus auf eine andere Stufe; der erste Monat der neuen Stufe ist bezahlt (Monate = 1), ein
   * Rückstand entfällt damit. Ein permanenter Lebensstil hat keine Monate; sein Kaufpreis folgt
   * {@link #upgradeOfLevel} (den Aufpreis bucht der Aufrufer).
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getUpgradeProblem}
   */
  public void changeLevel(@NonNull LifestyleLevel newLevel) {
    LifestyleUpgrade upgrade = upgradeOfLevel(newLevel);
    requireUpgradable(upgrade);
    level = newLevel;
    applyUpgrade(upgrade);
    if (!permanent) {
      months = MIN_MONTHS;
      missedMonths = 0;
    }
  }

  /**
   * Ändert im Karrieremodus den erweiterten Lebensstil (Kategorien und Lebensstilgaben) wie einen Stufenwechsel: der
   * erste Monat ist bezahlt, ein gemerkter Stand vor einem Verzug entfällt. Gekaufte Teile folgen
   * {@link #upgradeOfAdvanced} (den Aufpreis bucht der Aufrufer); ganz permanent bleiben die Monate.
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getUpgradeProblem}
   */
  public void changeAdvanced(@NonNull Map<LifestyleCategory, LifestyleGrade> newGrades,
      @NonNull List<LifestyleQualityData> newQualities) {
    LifestyleUpgrade upgrade = upgradeOfAdvanced(newGrades, newQualities);
    requireUpgradable(upgrade);
    grades.clear();
    grades.putAll(newGrades);
    qualities.clear();
    qualities.addAll(newQualities);
    applyUpgrade(upgrade);
    if (!permanent) {
      months = MIN_MONTHS;
    }
    gradesBeforeArrears = null;
  }

  /**
   * Setzt die Mitbewohner und lässt gekaufte Teile {@link #upgradeOfRoommates} folgen (den Aufpreis bucht der
   * Aufrufer).
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getUpgradeProblem}
   */
  public void changeRoommates(int newRoommates) {
    LifestyleUpgrade upgrade = upgradeOfRoommates(newRoommates);
    requireUpgradable(upgrade);
    setRoommates(newRoommates);
    applyUpgrade(upgrade);
  }

  /**
   * Was ein nicht voll bezahlter Monat im erweiterten Lebensstil bedeutet (RK S. 168): bezahlte LP nach der Tabelle,
   * unbezahlte LP, Würfel (unbezahlte LP × 2, Vermieter ±2) und die Schuld (Monatskosten − gezahlt).
   */
  public @NonNull LifestyleArrears arrearsOutcome(int paid) {
    int monthly = getMonthlyCost();
    int running = getRunningPoints();
    int base = monthly == 0 ? 0 : (int) ((long) Math.min(paid, monthly) * LifestylePoints.costOf(running) / monthly);
    int paidPoints = Math.min(running, LifestylePoints.paidPoints(base));
    int unpaid = running - paidPoints;
    int dice = unpaid == 0 ? 0 : Math.max(0, unpaid * ARREARS_DICE_PER_POINT
        + qualities.stream().mapToInt(LifestyleQualityData::arrearsDice).sum());
    return new LifestyleArrears(Math.min(paid, monthly), paidPoints, unpaid, dice, Math.max(0, monthly - paid));
  }

  /**
   * Wendet einen nicht voll bezahlten Monat an (RK S. 168): die Kategorien sinken auf die gewählten Stufen, die Schuld
   * wächst. Die bezahlten Monate bleiben wie beim Aussetzen nach GRW S. 312. Der Stand davor wird gemerkt, bis die
   * Schuld bezahlt ist.
   *
   * @throws IllegalArgumentException wenn eine Zielstufe nicht zur Kategorie gehört, höher ist als die jetzige oder die
   *                                  Kategorie permanent gekauft ist (sie gehört dem Charakter und sinkt nicht)
   */
  public void applyArrears(@NonNull LifestyleArrears arrears, @NonNull Map<LifestyleCategory, LifestyleGrade> targets) {
    Map<LifestyleCategory, LifestyleGrade> before = new EnumMap<>(grades);
    targets.forEach((category, target) -> {
      if (!target.isAllowedFor(category) || target.getPoints() > getGrade(category).getPoints()
          || (permanentCategories.containsKey(category) && target != getGrade(category))) {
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
    if (level.getMonthlyCost() == 0 || permanent) {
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

  // --- Permanenter Kauf (GRW S. 312, Teilkauf RK S. 167) ---

  /** Ob der ganze Lebensstil permanent gekauft ist (GRW S. 312). */
  public boolean isPermanent() {
    return permanent;
  }

  /** Preis des ganzen permanenten Kaufs (samt vorher gekaufter Kategorien), sonst 0. */
  public int getPurchasePrice() {
    return purchasePrice;
  }

  /** Ob der Lebensstil ganz oder in einzelnen Kategorien permanent gekauft ist. */
  public boolean isOwned() {
    return permanent || !permanentCategories.isEmpty();
  }

  // --- Ausbau des Gekauften (Hausregel, ADR-089; Preise nach GRW S. 312 und RK S. 167) ---

  /**
   * Monatskosten aller LP samt Prozenten, als wäre nichts gekauft: der Wert, nach dem sich Kauf- und Aufpreise richten
   * (GRW S. 312) und die Verfügbarkeit ihr Intervall (GRW S. 358).
   */
  public int getValueMonthlyCost() {
    return advanced ? withPercent(LifestylePoints.costOf(getPoints())) : monthlyCostOf(level);
  }

  /** Aufpreis und Kaufpreise, wenn der einfache Lebensstil auf {@code target} wechselt. */
  public @NonNull LifestyleUpgrade upgradeOfLevel(@NonNull LifestyleLevel target) {
    return upgrade(withPercent(target.getMonthlyCost()), grades, getPoints());
  }

  /** Aufpreis und Kaufpreise, wenn der erweiterte Lebensstil diese Kategorien und Lebensstilgaben bekommt. */
  public @NonNull LifestyleUpgrade upgradeOfAdvanced(@NonNull Map<LifestyleCategory, LifestyleGrade> targetGrades,
      @NonNull List<LifestyleQualityData> targetQualities) {
    int points = pointsOf(targetGrades, targetQualities);
    return upgrade(withPercent(LifestylePoints.costOf(points)), targetGrades, points);
  }

  /**
   * Aufpreis und Kaufpreise beim Wechsel zurück zum einfachen Lebensstil: Stufe nach {@link LifestylePoints#levelFor}
   * ohne Lebensstilgaben; einzeln gekaufte Kategorien entfallen.
   */
  public @NonNull LifestyleUpgrade upgradeOfSimple() {
    LifestyleUpgrade upgrade = upgrade(withPercent(getLevel().getMonthlyCost()), grades, getPoints());
    return new LifestyleUpgrade(permanent ? upgrade.surcharge() : 0, upgrade.purchasePrice(), Map.of());
  }

  /** Aufpreis und Kaufpreise mit so vielen Mitbewohnern (je +10 %, GRW S. 312). */
  public @NonNull LifestyleUpgrade upgradeOfRoommates(int targetRoommates) {
    int base = advanced ? LifestylePoints.costOf(getPoints()) : level.getMonthlyCost();
    return upgrade(withPercent(base, targetRoommates), grades, getPoints());
  }

  /**
   * Ganz permanent: der Kaufpreis ändert sich um 100 × die Differenz der Wert-Monatskosten (nicht unter 0), bezahlt wird
   * nur ein Anstieg. Einzeln gekaufte Kategorien mit neuer Stufe bekommen ihren Preis nach RK S. 167 aus dem neuen
   * Stand; bezahlt wird, was er steigt.
   */
  private @NonNull LifestyleUpgrade upgrade(int targetValueMonthly, @NonNull Map<LifestyleCategory, LifestyleGrade> targetGrades,
      int targetPoints) {
    int surcharge = 0;
    int price = purchasePrice;
    if (permanent) {
      long delta = ((long) targetValueMonthly - getValueMonthlyCost()) * PERMANENT_MONTHS;
      price = Math.toIntExact(Math.max(0, purchasePrice + delta));
      surcharge = Math.toIntExact(Math.max(0, delta));
    }
    Map<LifestyleCategory, Integer> categories = new EnumMap<>(LifestyleCategory.class);
    for (Map.Entry<LifestyleCategory, Integer> bought : permanentCategories.entrySet()) {
      LifestyleGrade target = targetGrades.get(bought.getKey());
      if (target == null || target == getGrade(bought.getKey())) {
        categories.put(bought.getKey(), bought.getValue());
        continue;
      }
      int newPrice = targetPoints == 0 ? 0 : Math.toIntExact(
          (long) targetValueMonthly * PERMANENT_MONTHS * target.getPoints() / targetPoints);
      categories.put(bought.getKey(), newPrice);
      surcharge += Math.max(0, newPrice - bought.getValue());
    }
    return new LifestyleUpgrade(surcharge, price, categories);
  }

  /**
   * Warum diese Änderung nicht geht, oder {@code null}: Ein Aufpreis ist wie ein Kauf gesperrt, solange ein
   * Treuhandfonds zahlt oder Schulden offen sind (sonst bezahlte er die gesenkten Stufen, RK S. 168).
   */
  public @Nullable String getUpgradeProblem(@NonNull LifestyleUpgrade upgrade) {
    return upgrade.surcharge() > 0 ? purchaseBlocker() : null;
  }

  private void requireUpgradable(@NonNull LifestyleUpgrade upgrade) {
    String problem = getUpgradeProblem(upgrade);
    if (problem != null) {
      throw new IllegalStateException(problem);
    }
  }

  /**
   * Übernimmt die Kaufpreise einer Vorschau, nachdem der Lebensstil geändert ist (bei der Erschaffung ruft die
   * Oberfläche das nach dem jeweiligen Setter).
   */
  public void applyUpgrade(@NonNull LifestyleUpgrade upgrade) {
    int before = getPurchasedTotal();
    if (permanent) {
      purchasePrice = upgrade.purchasePrice();
    }
    if (!permanentCategories.isEmpty()) {
      permanentCategories.putAll(upgrade.categoryPrices());
    }
    int after = getPurchasedTotal();
    if (after < before) {
      // Senken nimmt den Gratis-Anteil anteilig mit, damit bezahlte Teile bezahlt bleiben
      freePurchaseNuyen = Math.toIntExact((long) freePurchaseNuyen * after / before);
    }
    clampFreePurchase();
  }

  /** Gratis übernommener Anteil der Kaufpreise bei der Erschaffung (ADR-089). */
  public int getFreePurchaseNuyen() {
    return freePurchaseNuyen;
  }

  /** Schreibt einen gratis übernommenen Kauf oder Aufpreis gut; begrenzt auf die Summe der Kaufpreise. */
  public void addFreePurchase(int nuyen) {
    restoreFreePurchase(freePurchaseNuyen + nuyen);
  }

  /** Setzt den Gratis-Anteil aus einer Speicherdatei (nicht unter 0, nicht über die Kaufpreise). */
  public void restoreFreePurchase(int nuyen) {
    freePurchaseNuyen = Math.max(0, nuyen);
    clampFreePurchase();
  }

  private void clampFreePurchase() {
    freePurchaseNuyen = Math.min(freePurchaseNuyen, getPurchasedTotal());
  }

  /**
   * Warum sich keine Monate bezahlen, aussetzen oder im Voraus kaufen lassen, oder {@code null}: ein Treuhandfonds zahlt
   * (RK S. 107), oder der Lebensstil ist permanent gekauft und kostet keine Monate mehr (GRW S. 312).
   */
  public @Nullable String getMonthsProblem() {
    if (funded) {
      return FUNDED_LOCK;
    }
    return permanent ? "Permanent gekauft, keine Monatskosten (GRW S. 312)" : null;
  }

  /**
   * Gründe, die jeden permanenten Kauf sperren, oder {@code null}: ein Treuhandfonds zahlt (RK S. 107), oder Schulden
   * bzw. ein Verzug sind offen. Sonst würde der Kauf die gesenkten Stufen bezahlen, und „Schulden tilgen“ brächte die
   * alten kostenlos zurück (RK S. 168).
   */
  private @Nullable String purchaseBlocker() {
    if (funded) {
      return FUNDED_LOCK;
    }
    return debt > 0 || gradesBeforeArrears != null ? "Erst Schulden tilgen (GRW S. 312, RK S. 168)" : null;
  }

  /**
   * Preis des permanenten Kaufs: 100 × die jetzigen Monatskosten (GRW S. 312); sind schon Kategorien gekauft, nur der
   * Rest, denn die Monatskosten rechnen dann nur noch die übrigen LP.
   */
  public int getPermanentPrice() {
    return Math.toIntExact((long) getMonthlyCost() * PERMANENT_MONTHS);
  }

  /** Warum der ganze Lebensstil nicht permanent gekauft werden kann, oder {@code null}. */
  public @Nullable String getPermanentProblem() {
    String blocker = purchaseBlocker();
    if (blocker != null) {
      return blocker;
    }
    if (permanent) {
      return "Bereits permanent gekauft";
    }
    return getMonthlyCost() == 0 ? "Kostet nichts im Monat" : null;
  }

  /**
   * Kauft den ganzen Lebensstil permanent zum {@link #getPermanentPrice()}; gebucht wird beim Aufrufer. Vorher gekaufte
   * Kategorien gehen im Kaufpreis auf, damit ein späterer Verkauf alles erfasst. Rückstand entfällt.
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getPermanentProblem()}
   */
  public void buyPermanent() {
    String problem = getPermanentProblem();
    if (problem != null) {
      throw new IllegalStateException(problem);
    }
    purchasePrice = getPermanentPrice() + getPurchasedTotal();
    permanentCategories.clear();
    permanent = true;
    months = MIN_MONTHS;
    missedMonths = 0;
  }

  /**
   * Nimmt einen permanenten Kauf bei der Erschaffung zurück (dort ist nichts gebucht): wieder monatlich mit einem Monat.
   */
  public void cancelPermanent() {
    permanent = false;
    purchasePrice = 0;
    months = MIN_MONTHS;
    clampFreePurchase();
  }

  /** Warum der ganze Lebensstil nicht verkauft werden kann, oder {@code null}: nur permanent und ab Mittelschicht. */
  public @Nullable String getSaleProblem() {
    if (!permanent) {
      return "Nicht permanent gekauft";
    }
    return getLevel().compareTo(LifestyleLevel.MIDDLE) < 0 ? "Erst ab Mittelschicht verkäuflich (GRW S. 312)" : null;
  }

  /**
   * Erlös eines Verkaufs (GRW S. 312): Würfelsumme × 10 % des Kaufpreises, abgerundet.
   *
   * @param dice Anzahl W6 (2, ohne SIN-Mensch oder in Eile 1)
   * @param roll Würfelsumme
   * @throws IllegalArgumentException bei einer mit dieser Würfelzahl unmöglichen Summe
   */
  public static @NonNull LifestyleSale saleOutcome(int price, int dice, int roll) {
    if (dice < 1 || roll < dice || roll > dice * 6) {
      throw new IllegalArgumentException("Würfelsumme %d ist mit %dW6 nicht möglich".formatted(roll, dice));
    }
    return new LifestyleSale(dice, roll, Math.toIntExact((long) price * roll * SALE_PERCENT_PER_PIP / 100));
  }

  /**
   * Verkauft den ganzen permanenten Lebensstil; gebucht wird beim Aufrufer. Er bleibt als normaler Lebensstil mit einem
   * bezahlten Monat bestehen (das Buch sagt nichts dazu, Annahme Plan 5b).
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getSaleProblem()}
   */
  public void sell() {
    String problem = getSaleProblem();
    if (problem != null) {
      throw new IllegalStateException(problem);
    }
    cancelPermanent();
  }

  /** Permanent gekaufte Kategorien mit ihrem Kaufpreis (RK S. 167). */
  public @NonNull Map<LifestyleCategory, Integer> getPermanentCategories() {
    return Collections.unmodifiableMap(permanentCategories);
  }

  /**
   * Preis einer Kategorie (RK S. 167): ihre LP ÷ alle LP × Monatskosten aller LP × 100, abgerundet. Beispiel: Unterhaltung
   * Oberschicht (4 von 20 LP, 10.000 ¥) kostet 200.000 ¥.
   */
  public int getCategoryPrice(@NonNull LifestyleCategory category) {
    int points = getPoints();
    if (points == 0) {
      return 0;
    }
    long full = (long) withPercent(LifestylePoints.costOf(points)) * PERMANENT_MONTHS;
    return Math.toIntExact(full * getGrade(category).getPoints() / points);
  }

  /** Warum die Kategorie nicht permanent gekauft werden kann, oder {@code null}. */
  public @Nullable String getCategoryPermanentProblem(@NonNull LifestyleCategory category) {
    if (!advanced) {
      return "Nur im erweiterten Lebensstil (RK S. 167)";
    }
    String blocker = purchaseBlocker();
    if (blocker != null) {
      return blocker;
    }
    if (permanent || permanentCategories.containsKey(category)) {
      return "Bereits permanent gekauft";
    }
    return getCategoryPrice(category) == 0 ? "Kostet nichts" : null;
  }

  /**
   * Kauft eine Kategorie permanent zum {@link #getCategoryPrice} (RK S. 167); gebucht wird beim Aufrufer.
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getCategoryPermanentProblem}
   */
  public void buyPermanentCategory(@NonNull LifestyleCategory category) {
    String problem = getCategoryPermanentProblem(category);
    if (problem != null) {
      throw new IllegalStateException(problem);
    }
    permanentCategories.put(category, getCategoryPrice(category));
  }

  /** Nimmt den Kauf einer Kategorie bei der Erschaffung zurück (dort ist nichts gebucht). */
  public void cancelPermanentCategory(@NonNull LifestyleCategory category) {
    permanentCategories.remove(category);
    clampFreePurchase();
  }

  /**
   * Warum die Kategorie nicht verkauft werden kann, oder {@code null}: nur gekaufte, und wie beim ganzen Lebensstil erst
   * ab Mittelschicht (GRW S. 312), hier bezogen auf die Stufe der Kategorie.
   */
  public @Nullable String getCategorySaleProblem(@NonNull LifestyleCategory category) {
    if (!permanentCategories.containsKey(category)) {
      return "Nicht permanent gekauft";
    }
    return getGrade(category).getPoints() < LifestyleGrade.MIDDLE.getPoints()
        ? "Erst ab Mittelschicht verkäuflich (GRW S. 312)" : null;
  }

  /**
   * Verkauft eine permanent gekaufte Kategorie; gebucht wird beim Aufrufer. Danach zählt sie wieder zu den monatlichen
   * LP.
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getCategorySaleProblem}
   */
  public void sellCategory(@NonNull LifestyleCategory category) {
    String problem = getCategorySaleProblem(category);
    if (problem != null) {
      throw new IllegalStateException(problem);
    }
    permanentCategories.remove(category);
    clampFreePurchase();
  }

  /** Stellt den permanenten Kauf aus einer Speicherdatei wieder her (ohne Prüfungen, negative Preise werden zu 0). */
  public void restorePermanent(boolean wholePermanent, int price, @NonNull Map<LifestyleCategory, Integer> categories) {
    permanent = wholePermanent;
    purchasePrice = wholePermanent ? Math.max(0, price) : 0;
    permanentCategories.clear();
    if (advanced && !wholePermanent) {
      categories.forEach((c, p) -> permanentCategories.put(c, Math.max(0, p)));
    }
  }

  /** Gratis-Anteil (Nuyen) aus dem Spielleiter-Modus bei der Erschaffung (ADR-070). */
  public int getGmFreeNuyen() {
    return gmFreeNuyen;
  }

  public void setGmFreeNuyen(int gmFreeNuyen) {
    this.gmFreeNuyen = Math.max(0, gmFreeNuyen);
  }

  // --- Verfügbarkeit, Hotels, Fahrzeuge (RK S. 166–168) ---

  /** Ob der Lebensstil nicht legal oder ohne SIN erworben ist (RK S. 167). */
  public boolean isIllegal() {
    return illegal;
  }

  /** Stuft den Lebensstil als nicht legal bzw. ohne SIN ein; ändert nur die Verfügbarkeit, nicht die Kosten. */
  public void setIllegal(boolean illegal) {
    this.illegal = illegal;
  }

  /**
   * LP der Kategorien ohne Lebensstilgaben: erweitert ihre Summe, einfach die Stufe in allen fünf Kategorien. Sie legen
   * das Niveau fest, die Gaben nur die Zahlung (RK S. 169).
   */
  public int getCategoryPoints() {
    return advanced ? grades.values().stream().mapToInt(LifestyleGrade::getPoints).sum() : getPoints();
  }

  /**
   * Verfügbarkeit (RK S. 167): Ein nicht legaler Lebensstil oder einer ohne SIN hat die Hälfte seiner Kategorie-LP
   * (aufgerundet); jeder LP einer Lebensstilgabe erhöht sie um 1, jeder eines Handicaps senkt sie um 1. Ein legaler
   * Lebensstil ist ohne Gaben jederzeit verfügbar, mit ihnen zählt nur deren Anteil (Nutzerentscheidung 2026-12-08).
   * Nie unter 0; 0 heißt jederzeit verfügbar.
   */
  public int getAvailability() {
    return Math.max(0, getAvailabilityBase() + getQualityPoints());
  }

  /** Grundwert der Verfügbarkeit: halbe Kategorie-LP aufgerundet, wenn nicht legal, sonst 0 (RK S. 167). */
  public int getAvailabilityBase() {
    return illegal ? (getCategoryPoints() + 1) / 2 : 0;
  }

  /** Summe der LP aller Lebensstilgaben und -handicaps (Handicaps negativ). */
  public int getQualityPoints() {
    return qualities.stream().mapToInt(LifestyleQualityData::points).sum();
  }

  /** Intervall der Verfügbarkeitsprobe nach dem Monatspreis aller LP (GRW S. 358, RK S. 167). */
  public @NonNull AvailabilityInterval getAvailabilityInterval() {
    return AvailabilityInterval.of(getValueMonthlyCost());
  }

  /** Preis je Tag zu diesen Monatskosten (RK S. 166: ein Dreißigstel, abgerundet). */
  public static int dailyCostOf(int monthlyCost) {
    return monthlyCost / DAYS_PER_MONTH;
  }

  /**
   * Was der Lebensstil an Fahrzeugen enthält (RK S. 168): ab 20 Kategorie-LP Leasing und Wartung eines normalen
   * Bodenfahrzeugs, ab 25 zwei Fahrzeuge und ein Chauffeur; nur permanent gekauft auch das Fahrzeug selbst. Leer
   * darunter.
   */
  public @NonNull String getVehicleNote() {
    int points = getCategoryPoints();
    if (points < ONE_VEHICLE_POINTS) {
      return "";
    }
    String vehicles = points >= TWO_VEHICLES_POINTS
        ? "Leasing und Wartung von zwei normalen Bodenfahrzeugen samt Chauffeur"
        : "Leasing und Wartung eines normalen Bodenfahrzeugs";
    return vehicles + (permanent ? ", mit dem permanenten Kauf auch die Fahrzeuge selbst" : "") + " (RK S. 168)";
  }

  /** Warum sich eine Hotel-Vorlage nicht anwenden lässt, oder {@code null}: nur erweitert (RK S. 166). */
  public @Nullable String getHotelProblem() {
    return advanced ? null : "Nur im erweiterten Lebensstil (RK S. 166)";
  }

  /**
   * Setzt die vier Kategorien der Hotel-Vorlage (RK S. 166); Unterhaltung und Lebensstilgaben bleiben.
   *
   * @throws IllegalStateException mit dem Grund aus {@link #getHotelProblem()}
   */
  public void applyHotel(@NonNull LifestyleHotel hotel) {
    String problem = getHotelProblem();
    if (problem != null) {
      throw new IllegalStateException(problem);
    }
    grades.putAll(hotel.grades());
  }
}
