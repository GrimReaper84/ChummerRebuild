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
import de.shalorian.chummer.model.character.lifestyle.MissedPaymentResult;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.component.dialog.Selection;
import de.shalorian.chummer.view.component.dialog.SelectionDialog;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.LifestyleArrearsDialogController;
import de.shalorian.chummer.view.dialog.LifestyleSaleDialogController;
import java.io.IOException;
import java.util.Comparator;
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

  /** Wechselt zwischen einfachem und erweitertem Lebensstil; zurück zum einfachen fragt nach, wenn Gaben entfallen. */
  void setAdvanced(@NonNull Lifestyle lifestyle, boolean advanced) {
    if (advanced == lifestyle.isAdvanced()) {
      return;
    }
    if (!advanced && !lifestyle.getQualities().isEmpty() && !host.services().confirmYesNo(TITLE,
        "Zurück zum einfachen Lebensstil?", "Die Lebensstilgaben und -handicaps entfallen.")) {
      onChanged.run();
      return;
    }
    lifestyle.setAdvanced(advanced);
    onChanged.run();
  }

  void setLevel(@NonNull Lifestyle lifestyle, @NonNull LifestyleLevel level) {
    if (level != lifestyle.getLevel()) {
      lifestyle.setLevel(level);
      onChanged.run();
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
      lifestyle.setGrade(category, grade);
      onChanged.run();
    }
  }

  void applyHotel(@NonNull Lifestyle lifestyle, @NonNull LifestyleHotel hotel) {
    lifestyle.applyHotel(hotel);
    onChanged.run();
  }

  void removeQuality(@NonNull Lifestyle lifestyle, @NonNull LifestyleQualityData quality) {
    lifestyle.removeQuality(quality);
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
        lifestyle.addQuality(quality);
        onChanged.run();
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

  /** Neue Stufe des einfachen Lebensstils; bucht ihren ersten Monat, eine kostenlose Stufe ohne Betrag. */
  void changeLevel(@NonNull Lifestyle lifestyle, @NonNull LifestyleLevel target) {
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
    int cost = draft.monthlyCost();
    String label = "Lebensstil geändert, %s LP (1. Monat)".formatted(Numbers.integer(draft.points()));
    if (cost == 0) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, label, 0);
    } else if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, cost)) {
      return;
    }
    character.changeLifestyleAdvanced(lifestyle, draft.grades(), draft.qualities());
    onChanged.run();
  }

  /**
   * Setzt die Mitbewohner. In der Karriere ändert das die Kosten ab dem nächsten Monat; ein Log-Eintrag ohne Betrag hält
   * die Änderung fest.
   */
  void changeRoommates(@NonNull Lifestyle lifestyle, int delta) {
    int roommates = lifestyle.getRoommates() + delta;
    if (roommates < 0) {
      return;
    }
    if (character.isCreated()) {
      host.services().bookNuyen(character, LogCategory.LIFESTYLE, "Lebensstil: Mitbewohner %d → %d"
          .formatted(lifestyle.getRoommates(), roommates), 0);
    }
    lifestyle.setRoommates(roommates);
    onChanged.run();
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
   * Kauft: bei der Erschaffung nach Rückfrage mit Preis (zählt gegen das Ressourcengeld), in der Karriere über die
   * Buchung vor der Änderung.
   */
  void buy(@NonNull String label, int price, @NonNull Runnable apply) {
    if (character.isCreated()) {
      if (host.services().nuyenChargeFailed(character, LogCategory.LIFESTYLE, label, price)) {
        return;
      }
    } else if (!host.services().confirmYesNo(TITLE, label.replace("gekauft", "kaufen") + "?",
        "Preis: %s aus dem Ressourcengeld.".formatted(Numbers.nuyen(price)))) {
      return;
    }
    apply.run();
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
