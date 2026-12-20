package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import de.shalorian.chummer.model.character.lifestyle.LifestyleHotel;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityData;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityDataLoader;
import de.shalorian.chummer.model.character.lifestyle.LifestyleUpgrade;
import de.shalorian.chummer.model.character.lifestyle.MissedPaymentResult;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.ChangeRow;
import de.shalorian.chummer.view.component.Tone;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.component.dialog.Selection;
import de.shalorian.chummer.view.component.dialog.SelectionDialog;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.LifestyleArrearsDialogController;
import de.shalorian.chummer.view.dialog.LifestyleSaleDialogController;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Function;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Aktionen der Seite „Lebensstil“ mit Rückfragen und Buchungen. Bei der Erschaffung wirkt alles sofort und zählt gegen
 * das Ressourcengeld; in der Karriere wird vor der Änderung gebucht, damit Rückgängig greift (ADR-058). Nach jeder
 * Änderung baut {@code onChanged} die Seite neu und meldet die geänderten Kosten.
 */
final class LifestyleActions {

  private static final String TITLE = "Lebensstil";

  private final @NonNull Character character;
  private final @NonNull CharacterTabHost host;
  private final @NonNull Consumer<Lifestyle> select;
  private final @NonNull Runnable onChanged;

  /**
   * @param select    wählt einen Lebensstil auf der Seite aus und baut sie neu
   * @param onChanged baut die Seite neu und meldet geänderte Kosten
   */
  LifestyleActions(@NonNull Character character, @NonNull CharacterTabHost host, @NonNull Consumer<Lifestyle> select,
      @NonNull Runnable onChanged) {
    this.character = character;
    this.host = host;
    this.select = select;
    this.onChanged = onChanged;
  }

  // ── Mehrere Lebensstile (RK S. 167) ──────────────────────

  void add() {
    askName("Lebensstil anlegen", "Ein weiterer Lebensstil, z.B. ein Unterschlupf (RK S. 167).", "Unterschlupf")
        .ifPresent(name -> {
          bookCareerNote("Lebensstil „%s“ angelegt".formatted(name));
          Lifestyle added = character.addLifestyle(name);
          host.onNuyenSpentChanged();
          select.accept(added);
        });
  }

  void rename(@NonNull Lifestyle lifestyle) {
    askName("Lebensstil umbenennen", "Neuer Name für „%s“.".formatted(lifestyle.getName()), lifestyle.getName())
        .ifPresent(name -> {
          bookCareerNote("Lebensstil „%s“ umbenannt in „%s“".formatted(lifestyle.getName(), name));
          lifestyle.setName(name);
          onChanged.run();
        });
  }

  void makeMain(@NonNull Lifestyle lifestyle) {
    bookCareerNote("Lebensstil „%s“ ist jetzt der Hauptlebensstil".formatted(lifestyle.getName()));
    character.setMainLifestyle(lifestyle);
    onChanged.run();
  }

  /**
   * Gibt einen weiteren Lebensstil auf. Bei der Erschaffung fließt sein Preis ins Ressourcengeld zurück; in der Karriere
   * verfallen bezahlte Monate, und ein permanent gekaufter geht ohne Erlös verloren, deshalb nennt die Rückfrage das.
   */
  void remove(@NonNull Lifestyle lifestyle) {
    boolean owned = lifestyle.isPermanent() || !lifestyle.getPermanentCategories().isEmpty();
    String detail;
    if (!character.isCreated()) {
      detail = "Seine Kosten fließen ins Ressourcengeld zurück.";
    } else if (owned) {
      detail = "Er ist permanent gekauft und geht ohne Erlös verloren; „Verkaufen“ bringt Geld.";
    } else {
      detail = "Bezahlte Monate verfallen.";
    }
    if (!host.services().confirmYesNo(TITLE, "Lebensstil „%s“ entfernen?".formatted(lifestyle.getName()), detail)) {
      return;
    }
    bookCareerNote("Lebensstil „%s“ aufgegeben".formatted(lifestyle.getName()));
    character.removeLifestyle(lifestyle);
    onChanged.run();
  }

  private @NonNull Optional<String> askName(@NonNull String title, @NonNull String text, @NonNull String initial) {
    return AppDialogs.input(host.services().owner(), title, text, "Name", initial);
  }

  // ── Erschaffung ───────────────────────────────────────────

  /**
   * Wechselt zwischen einfachem und erweitertem Lebensstil. Zurück zum einfachen fragt nach, wenn Gaben oder einzeln
   * gekaufte Kategorien entfallen; ein ganz permanenter Kaufpreis folgt dem neuen Wert (ADR-089).
   */
  void setAdvanced(@NonNull Lifestyle lifestyle, boolean advanced) {
    if (advanced == lifestyle.isAdvanced()) {
      return;
    }
    if (advanced) {
      lifestyle.setAdvanced(true);
      onChanged.run();
      return;
    }
    List<String> lost = new ArrayList<>();
    if (!lifestyle.getQualities().isEmpty()) {
      lost.add("Die Lebensstilgaben und -handicaps entfallen.");
    }
    if (!lifestyle.getPermanentCategories().isEmpty()) {
      lost.add("Die einzeln gekauften Kategorien entfallen samt Kaufpreis.");
    }
    if (!lost.isEmpty() && !host.services().confirmYesNo(TITLE, "Zurück zum einfachen Lebensstil?",
        String.join(" ", lost))) {
      onChanged.run();
      return;
    }
    rebuy(lifestyle, lifestyle.upgradeOfSimple(), () -> lifestyle.setAdvanced(false));
  }

  void setLevel(@NonNull Lifestyle lifestyle, @NonNull LifestyleLevel level) {
    if (level != lifestyle.getLevel()) {
      rebuy(lifestyle, lifestyle.upgradeOfLevel(level), () -> lifestyle.setLevel(level));
    }
  }

  void changeMonths(@NonNull Lifestyle lifestyle, int delta) {
    int months = lifestyle.getMonths() + delta;
    if (months >= Lifestyle.MIN_MONTHS) {
      lifestyle.setMonths(months);
      onChanged.run();
    }
  }

  void setGrade(@NonNull Lifestyle lifestyle, @NonNull LifestyleCategory category, @NonNull LifestyleGrade grade) {
    if (grade != lifestyle.getGrade(category)) {
      Map<LifestyleCategory, LifestyleGrade> grades = lifestyle.getGrades();
      grades.put(category, grade);
      rebuy(lifestyle, lifestyle.upgradeOfAdvanced(grades, lifestyle.getQualities()),
          () -> lifestyle.setGrade(category, grade));
    }
  }

  void applyHotel(@NonNull Lifestyle lifestyle, @NonNull LifestyleHotel hotel) {
    Map<LifestyleCategory, LifestyleGrade> grades = lifestyle.getGrades();
    grades.putAll(hotel.grades());
    rebuy(lifestyle, lifestyle.upgradeOfAdvanced(grades, lifestyle.getQualities()), () -> lifestyle.applyHotel(hotel));
  }

  void removeQuality(@NonNull Lifestyle lifestyle, @NonNull LifestyleQualityData quality) {
    List<LifestyleQualityData> qualities = new ArrayList<>(lifestyle.getQualities());
    qualities.remove(quality);
    rebuy(lifestyle, lifestyle.upgradeOfAdvanced(lifestyle.getGrades(), qualities),
        () -> lifestyle.removeQuality(quality));
  }

  /**
   * Erschaffung: wendet eine Änderung an und lässt gekaufte Teile folgen (ADR-089). Kostet sie einen Aufpreis, fragt
   * erst die Kaufrückfrage mit dem Haken „Gratis“; Abbrechen baut die Seite neu, damit die Auswahl zurückspringt.
   */
  private void rebuy(@NonNull Lifestyle lifestyle, @NonNull LifestyleUpgrade upgrade, @NonNull Runnable change) {
    String problem = lifestyle.getUpgradeProblem(upgrade);
    if (problem != null) {
      host.services().warn(TITLE, problem);
      onChanged.run();
      return;
    }
    SpendChoice choice = SpendChoice.PAY;
    if (upgrade.surcharge() > 0) {
      choice = host.services().confirmCreationPurchase(character, "Lebensstil „%s“ ausbauen?".formatted(lifestyle.getName()),
          "Ausbauen", upgrade.surcharge(), new ChangeRow("Kaufpreis", Numbers.nuyen(lifestyle.getPurchasedTotal()),
              Numbers.nuyen(upgrade.purchasedTotal()), Tone.ACCENT));
      if (choice == SpendChoice.CANCEL) {
        onChanged.run();
        return;
      }
    }
    change.run();
    lifestyle.applyUpgrade(upgrade);
    if (choice == SpendChoice.FREE) {
      lifestyle.addFreePurchase(upgrade.surcharge());
    }
    onChanged.run();
  }

  void setIllegal(@NonNull Lifestyle lifestyle, boolean illegal) {
    if (illegal != lifestyle.isIllegal()) {
      lifestyle.setIllegal(illegal);
      onChanged.run();
    }
  }

  /** Wirkt sofort (Erschaffung) bzw. auf den Entwurf, dessen Anzeige {@code afterDraft} nachzieht (Karriere). */
  void chooseQuality(@NonNull Lifestyle lifestyle, @Nullable LifestyleDraft draft, @NonNull Runnable afterDraft) {
    Function<LifestyleQualityData, @Nullable String> problem = draft != null ? draft::qualityProblem
        : lifestyle::getQualityProblem;
    Optional<Selection<LifestyleQualityData>> choice = SelectionDialog.single("Lebensstilgabe wählen",
            LifestyleQualityDataLoader.getAll().values().stream()
                .sorted(Comparator.comparing(LifestyleQualityData::name)).toList(),
            LifestyleActions::qualityText)
        .withDescription(q -> q.pageReference(q.page()) + " · " + q.note())
        .blockedWhen(problem)
        .withConfirmLabel("Hinzufügen")
        .show(host.services().owner());
    choice.flatMap(selection -> selection.options().stream().findFirst()).ifPresent(quality -> {
      if (draft != null) {
        draft.addQuality(quality);
        afterDraft.run();
      } else {
        List<LifestyleQualityData> qualities = new ArrayList<>(lifestyle.getQualities());
        qualities.add(quality);
        rebuy(lifestyle, lifestyle.upgradeOfAdvanced(lifestyle.getGrades(), qualities),
            () -> lifestyle.addQuality(quality));
      }
    });
  }

  // ── Karriere: Zahlung (GRW S. 310–312, RK S. 168) ────────

  /** Bucht die Monatskosten und zählt einen Monat dazu. */
  void payMonth(@NonNull Lifestyle lifestyle) {
    String label = "Lebensstil " + label(lifestyle)
        + (lifestyle.isAdvanced() ? lifestyle.getPoints() + " LP" : lifestyle.getLevel().getDisplayName())
        + " (Monat " + (lifestyle.getMonths() + 1) + ")" + interestText();
    if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, lifestyle.getMonthlyCost())) {
      character.payLifestyleMonth(lifestyle);
      onChanged.run();
    }
  }

  /**
   * Neue Stufe des einfachen Lebensstils; bucht ihren ersten Monat, eine kostenlose Stufe ohne Betrag. Ein permanenter
   * Lebensstil bucht stattdessen den Aufpreis bzw. beim Senken einen Eintrag ohne Betrag (ADR-089).
   */
  void changeLevel(@NonNull Lifestyle lifestyle, @NonNull LifestyleLevel target) {
    if (lifestyle.isPermanent()) {
      LifestyleUpgrade upgrade = lifestyle.upgradeOfLevel(target);
      String label = "Lebensstil %s%s → %s, permanent %s".formatted(label(lifestyle),
          lifestyle.getLevel().getDisplayName(), target.getDisplayName(),
          upgrade.surcharge() > 0 ? "ausgebaut" : "gesenkt") + interestText();
      if (chargeUpgrade(lifestyle, upgrade, label)) {
        character.changeLifestyleLevel(lifestyle, target);
        onChanged.run();
      }
      return;
    }
    int cost = lifestyle.monthlyCostOf(target);
    String label = "Lebensstil " + label(lifestyle) + target.getDisplayName() + " (1. Monat)" + interestText();
    if (cost == 0) {
      if (character.getQualityDebtInterest() > 0) {
        host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
      }
    } else if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, cost)) {
      return;
    }
    character.changeLifestyleLevel(lifestyle, target);
    onChanged.run();
  }

  /** Bucht den ersten Monat des geänderten erweiterten Lebensstils und übernimmt den Entwurf. */
  void changeAdvanced(@NonNull Lifestyle lifestyle, @NonNull LifestyleDraft draft) {
    if (draft.isUnchanged()) {
      host.services().warn(TITLE, "Noch nichts geändert.");
      return;
    }
    LifestyleUpgrade upgrade = draft.upgrade();
    String problem = lifestyle.getUpgradeProblem(upgrade);
    if (problem != null) {
      host.services().warn(TITLE, problem);
      return;
    }
    int cost = draft.monthlyCost() + upgrade.surcharge();
    String label = "Lebensstil geändert, %s LP%s%s".formatted(Numbers.integer(draft.points()),
        lifestyle.isPermanent() ? "" : " (1. Monat)",
        upgrade.surcharge() > 0 ? ", Aufpreis " + Numbers.nuyen(upgrade.surcharge()) : "");
    if (cost == 0) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
    } else if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, cost)) {
      return;
    }
    character.changeLifestyleAdvanced(lifestyle, draft.grades(), draft.qualities());
    onChanged.run();
  }

  /**
   * Setzt die Mitbewohner. In der Karriere ändert das die Kosten ab dem nächsten Monat; ein Log-Eintrag hält die
   * Änderung fest, auf Gekauftem mit dem Aufpreis (ADR-089). Bei der Erschaffung wie jede Änderung über
   * {@link #rebuy}.
   */
  void changeRoommates(@NonNull Lifestyle lifestyle, int delta) {
    int roommates = lifestyle.getRoommates() + delta;
    if (roommates < 0) {
      return;
    }
    LifestyleUpgrade upgrade = lifestyle.upgradeOfRoommates(roommates);
    if (!character.isCreated()) {
      rebuy(lifestyle, upgrade, () -> lifestyle.setRoommates(roommates));
      return;
    }
    String label = "Lebensstil %sMitbewohner %d → %d".formatted(label(lifestyle), lifestyle.getRoommates(), roommates)
        + (upgrade.surcharge() > 0 ? ", Aufpreis für Gekauftes" : "");
    if (chargeUpgrade(lifestyle, upgrade, label)) {
      lifestyle.changeRoommates(roommates);
      onChanged.run();
    }
  }

  /** Karriere: stellt einen einfachen Lebensstil ohne Kosten auf erweitert um (RK S. 160, Hausregel ADR-089). */
  void switchToAdvanced(@NonNull Lifestyle lifestyle) {
    if (!AppDialogs.confirm(host.services().owner(), "Auf erweitert umstellen?",
        "Die fünf Kategorien übernehmen die Stufe %s, die Kosten bleiben gleich. Zurück zum einfachen Lebensstil geht in"
            .formatted(lifestyle.getLevel().getDisplayName()) + " der Karriere nicht.", "Umstellen")) {
      return;
    }
    bookCareerNote("Lebensstil %sauf erweitert umgestellt".formatted(label(lifestyle)));
    character.switchLifestyleToAdvanced(lifestyle);
    onChanged.run();
  }

  /**
   * Karriere: bucht den Aufpreis einer Änderung (Kaufdialog mit Haken „Gratis“) bzw. ohne Aufpreis einen Eintrag ohne
   * Betrag; {@code false}, wenn abgebrochen oder gesperrt.
   */
  private boolean chargeUpgrade(@NonNull Lifestyle lifestyle, @NonNull LifestyleUpgrade upgrade,
      @NonNull String label) {
    String problem = lifestyle.getUpgradeProblem(upgrade);
    if (problem != null) {
      host.services().warn(TITLE, problem);
      return false;
    }
    if (upgrade.surcharge() == 0) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
      return true;
    }
    return !host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, upgrade.surcharge());
  }

  /**
   * Setzt einen Monat aus (GRW S. 312): würfelt einen W6, bucht einen Eintrag ohne Betrag (vor der Änderung) und meldet
   * das Ergebnis.
   */
  void skipMonth(@NonNull Lifestyle lifestyle) {
    int roll = ThreadLocalRandom.current().nextInt(1, 7);
    LifestyleLevel before = lifestyle.getLevel();
    MissedPaymentResult result = lifestyle.skipOutcome(roll);
    String outcome = result.downgraded()
        ? "Abstieg auf %s, Schulden +%s".formatted(result.level().getDisplayName(), Numbers.nuyen(result.debtAdded()))
        : "kein Problem";
    String text = "Monat ausgesetzt (%d. in Folge), Wurf %d: %s".formatted(result.missedMonths(), roll, outcome);
    host.services().bookNuyen(character, LogCategory.LIFESTYLE, "Lebensstil " + label(lifestyle)
        + before.getDisplayName() + ": " + text + interestText(), 0);
    character.skipLifestyleMonth(lifestyle, roll);
    host.services().warn(TITLE, text);
    onChanged.run();
  }

  /** Monat nicht voll bezahlt (RK S. 168): Dialog, dann Buchung des gezahlten Betrags samt Ergebnis. */
  void payPartly(@NonNull Lifestyle lifestyle) {
    try {
      DialogHandle dialog = host.services().openDialog("LifestyleArrearsDialog.fxml", "Monat nicht voll bezahlt");
      LifestyleArrearsDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.prefill(character, lifestyle);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(r -> {
        String lowered = r.targets().isEmpty() ? "keine Kategorie gesenkt" : "gesenkt: " + String.join(", ",
            r.targets().entrySet().stream().map(e -> "%s %s → %s".formatted(e.getKey().getDisplayName(),
                lifestyle.getGrade(e.getKey()).getDisplayName(), e.getValue().getDisplayName())).toList());
        String label = "Lebensstil teilweise bezahlt (%d von %d LP), %d Erfolge, %s, Schuld +%s%s".formatted(
            r.arrears().paidPoints(), r.arrears().paidPoints() + r.arrears().unpaidPoints(), r.successes(), lowered,
            Numbers.nuyen(r.arrears().debtAdded()), interestText());
        if (r.arrears().paid() == 0) {
          host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
        } else if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, r.arrears().paid())) {
          return;
        }
        character.lapseLifestyleMonth(lifestyle, r.arrears(), r.targets());
        onChanged.run();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Tilgt die Schulden eines Lebensstils (GRW S. 312, RK S. 168). */
  void payDebt(@NonNull Lifestyle lifestyle) {
    if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, "Schulden aus Lebensstil "
        + label(lifestyle) + "getilgt", lifestyle.getDebt())) {
      lifestyle.payDebt();
      onChanged.run();
    }
  }

  /** Tilgt einen frei gewählten Teil der Restschuld aus Verschuldet (RK S. 116). */
  void payQualityDebt() {
    int debt = character.getQualityDebt();
    Optional<String> answer = AppDialogs.input(host.services().owner(), "Schulden tilgen",
        "Restschuld aus Verschuldet: %s.".formatted(Numbers.nuyen(debt)), "Betrag in ¥", String.valueOf(debt));
    answer.ifPresent(text -> {
      int amount;
      try {
        amount = Integer.parseInt(text);
      } catch (NumberFormatException _) {
        amount = 0;
      }
      if (amount < 1 || amount > debt) {
        host.services().warn("Schulden tilgen", "Bitte einen Betrag zwischen 1 und %s angeben."
            .formatted(Numbers.nuyen(debt)));
        return;
      }
      if (!host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, "Schulden aus Verschuldet getilgt",
          amount)) {
        character.payQualityDebt(amount);
        onChanged.run();
      }
    });
  }

  // ── Permanenter Kauf (GRW S. 312, RK S. 167) ─────────────

  /**
   * Kauft: bei der Erschaffung nach Rückfrage mit Preis (zählt gegen das Ressourcengeld, mit dem Haken „Gratis“ nicht,
   * ADR-089), in der Karriere über die Buchung vor der Änderung (dort mit dem Haken „Gratis“ aus ADR-071).
   */
  void buy(@NonNull Lifestyle lifestyle, @NonNull String label, int price, @NonNull Runnable apply) {
    boolean free = false;
    if (character.isCreated()) {
      if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, price)) {
        return;
      }
    } else {
      SpendChoice choice = host.services().confirmCreationPurchase(character, label.replace("gekauft", "kaufen") + "?",
          "Kaufen", price, new ChangeRow("Kaufpreis", Numbers.nuyen(lifestyle.getPurchasedTotal()),
              Numbers.nuyen(lifestyle.getPurchasedTotal() + price), Tone.ACCENT));
      if (choice == SpendChoice.CANCEL) {
        return;
      }
      free = choice == SpendChoice.FREE;
    }
    apply.run();
    if (free) {
      lifestyle.addFreePurchase(price);
    }
    onChanged.run();
  }

  /** Nimmt einen Kauf bei der Erschaffung ohne Kosten zurück. */
  void cancel(@NonNull Runnable cancel) {
    cancel.run();
    onChanged.run();
  }

  /** Verkauft (Karriere, GRW S. 312): Dialog mit Würfeln; der Erlös wird vor der Änderung gebucht. */
  void sell(@NonNull String what, int price, @NonNull Runnable sell) {
    try {
      DialogHandle dialog = host.services().openDialog("LifestyleSaleDialog.fxml", what + " verkaufen");
      LifestyleSaleDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.prefill(character, price);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(sale -> {
        host.services().bookNuyen(character, LogCategory.SALE, "%s verkauft (%dW6, Wurf %d)".formatted(what,
            sale.dice(), sale.roll()), sale.proceeds());
        sell.run();
        onChanged.run();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  // ── Hilfen ────────────────────────────────────────────────

  /**
   * In der Karriere ein Log-Eintrag ohne Betrag vor einer Änderung der Lebensstile, damit Rückgängig greift;
   * bei der Erschaffung nichts.
   */
  private void bookCareerNote(@NonNull String label) {
    if (character.isCreated()) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
    }
  }

  /** Lebensstilgabe mit LP, z.B. „Feng Shui (+5 LP)“ (RK S. 169). */
  private static @NonNull String qualityText(@NonNull LifestyleQualityData quality) {
    return "%s (%s LP)".formatted(quality.name(), Numbers.signed(quality.points()));
  }

  /** „„Unterschlupf“ “ für Buchungstexte, wenn der Charakter mehrere Lebensstile hat; sonst leer. */
  private @NonNull String label(@NonNull Lifestyle lifestyle) {
    return character.getEquipment().getLifestyles().size() > 1 ? "„" + lifestyle.getName() + "“ " : "";
  }

  /** „; Zinsen Verschuldet +2.250 ¥“ für die Buchung eines Lebensstil-Ereignisses, leer ohne Restschuld. */
  private @NonNull String interestText() {
    int interest = character.getQualityDebtInterest();
    return interest == 0 ? "" : "; Zinsen Verschuldet +" + Numbers.nuyen(interest);
  }
}
