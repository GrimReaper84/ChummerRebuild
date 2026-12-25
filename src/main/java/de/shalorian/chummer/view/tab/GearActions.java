package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearCategory;
import de.shalorian.chummer.model.character.gear.GearData;
import de.shalorian.chummer.model.character.magic.Foci;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.GearSelectDialogController;
import java.io.IOException;
import java.util.function.Consumer;
import org.jspecify.annotations.NonNull;

/**
 * Aktionen der Seite Ausrüstung (ADR-099): Kauf von Gegenständen und Einbauten über den Auswahldialog, Menge,
 * Verkauf, Ausbauen und Entfernen, Programme laufen lassen, Talentsofts laden, Foki binden, lösen und aktivieren.
 * Bei der Erschaffung zählt ein Kauf gegen das Ressourcengeld, im Karrieremodus wird er nach Bestätigung abgebucht
 * ({@link TabServices#nuyenChargeFailed}); weniger Menge ist Verbrauch ohne Erstattung. Entfernen und Ausbauen fragen
 * nach, in der Karriere mit dem Hinweis, dass bezahlte Nuyen verloren sind. Nach jeder Änderung läuft
 * {@code onChanged}.
 */
final class GearActions {

  private static final String NO_REFUND = " Bezahlte Nuyen werden nicht erstattet.";

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Runnable onChanged;

  /** @param onChanged zieht die Seite nach und meldet die Änderung an den Charakterbogen */
  GearActions(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onChanged) {
    this.host = host;
    this.character = character;
    this.onChanged = onChanged;
  }

  /** Führt eine Änderung aus und zieht die Anzeigen nach. */
  private void change(@NonNull Runnable mutation) {
    mutation.run();
    onChanged.run();
  }

  /**
   * Öffnet die Auswahl und kauft die Wahl; gleiche Gegenstände werden zusammengeführt ({@code Equipment#addGear}).
   * {@code bought} wählt danach den neuen bzw. den vergrößerten Stapel aus.
   */
  void addGear(@NonNull Consumer<Gear> bought) {
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml", "Gegenstand hinzufügen");
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(gear -> {
        if (chargeFailed(gear.getDisplayName(), gear.getNuyenCost())) {
          return;
        }
        Gear stack = character.getEquipment().addGear(gear);
        onChanged.run();
        bought.accept(stack);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Öffnet die Auswahl gefiltert auf das, was {@code device} aufnimmt, und baut die Wahl ein. */
  void install(@NonNull Gear device) {
    String problem = device.installProblem();
    if (problem != null) {
      host.services().warn("Einbauen", problem);
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("GearSelectDialog.fxml", "Einbau in " + device.getDisplayName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setInstallTarget(character, device);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(child -> {
        if (chargeFailed(child.getDisplayName() + " für " + device.getDisplayName(), child.getNuyenCost())) {
          return;
        }
        change(() -> device.install(child));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Eine Packung mehr; kostet im Karrieremodus den Packungspreis. */
  void addPack(@NonNull Gear gear) {
    GearData data = gear.getData();
    if (chargeFailed(data.name() + " +" + data.unit().format(data.packSize()), gear.getPackPrice())) {
      return;
    }
    change(gear::addPack);
  }

  /** Eine Packung weniger (verbraucht, ohne Erstattung); die letzte geht nur über Entfernen. */
  void removePack(@NonNull Gear gear) {
    if (gear.canRemovePack()) {
      change(gear::removePack);
    }
  }

  /** Programm im Kommlink starten bzw. beenden; laufende Programme zählen gegen das Prozessorlimit (GRW S. 261). */
  void setRunning(@NonNull Gear program, boolean running) {
    change(() -> program.setRunning(running));
  }

  /**
   * Talentsoft laden bzw. entladen. Aktionssofts prüft der Charakter gegen die Talentleitungen (Stufe und doppelte
   * Stufe gesamt, GRW S. 389); dann gibt es eine Warnung statt des Ladens.
   *
   * @return {@code false}, wenn nichts geändert wurde; der Schalter springt dann zurück
   */
  boolean setLoaded(@NonNull Gear soft, boolean loaded) {
    String problem = loaded ? character.getSkillsoftLoadProblem(soft) : null;
    if (problem != null) {
      host.services().warn("Talentsoft", problem);
      return false;
    }
    change(() -> soft.setRunning(loaded));
    return true;
  }

  /**
   * Bindet einen Fokus bzw. löst ihn (GRW S. 233/234). Binden kostet bei der Erschaffung BP bzw. Karma (S. 112,
   * RK S. 46), Lösen gibt sie frei; im Karrieremodus kostet Binden Karma mit Bestätigung, Lösen erstattet nichts. Die
   * Grenzen hängen an anderen Foki und werden deshalb erst beim Klick geprüft.
   */
  void toggleBinding(@NonNull Gear focus) {
    Foci foci = character.getFoci();
    if (focus.isBound()) {
      String text = character.isCreated() ? "Gezahltes Karma wird nicht erstattet."
          : "Die %s werden wieder frei.".formatted(character.getCreationMethod().getUnit());
      if (AppDialogs.confirm(host.services().owner(), "Fokus lösen?",
          "„%s“ wird gelöst. %s".formatted(focus.getDisplayName(), text), "Lösen")) {
        change(() -> foci.unbind(focus));
      }
      return;
    }
    String problem = foci.getBindProblem(focus);
    if (problem == null) {
      problem = character.getCreationShortfallProblem(character.creationCost(focus.getRating(),
          foci.getBindingKarma(focus)));
    }
    if (problem != null) {
      host.services().warn("Fokus binden", problem);
      return;
    }
    if (character.isCreated() && host.services().karmaChargeFailed(character, LogCategory.MAGIC_RESONANCE,
        "Fokus binden: " + focus.getDisplayName(), foci.getBindingKarma(focus))) {
      return;
    }
    change(() -> foci.bind(focus));
  }

  /**
   * Gebundenen Fokus aktivieren bzw. abschalten; die Grenze aktiver Foki prüft {@link Foci#getActivateProblem}.
   *
   * @return {@code false}, wenn nichts geändert wurde; der Schalter springt dann zurück
   */
  boolean setFocusActive(@NonNull Gear focus, boolean active) {
    Foci foci = character.getFoci();
    String problem = active ? foci.getActivateProblem(focus) : null;
    if (problem != null) {
      host.services().warn("Fokus aktivieren", problem);
      return false;
    }
    change(() -> foci.setActive(focus, active));
    return true;
  }

  /** Verkauf im Karrieremodus mit Erlösabfrage (GRW S. 358), samt Einbauten. */
  void sell(@NonNull Gear gear) {
    if (host.services().sell(character, gear.getDisplayName(), gear.getNuyenCost())) {
      change(() -> character.getEquipment().removeGear(gear));
    }
  }

  void remove(@NonNull Gear gear) {
    String text = "„%s“ wird %sentfernt.".formatted(gear.getDisplayName(),
        gear.getInstalled().isEmpty() ? "" : "mit allen Einbauten ");
    if (confirm("Gegenstand entfernen?", text, "Entfernen")) {
      change(() -> character.getEquipment().removeGear(gear));
    }
  }

  /** Baut {@code child} aus; mit dem Betriebssystem gehen die Softwarepakete ({@link Gear#uninstall}). */
  void uninstall(@NonNull Gear device, @NonNull Gear child) {
    String text = "„%s“ wird aus „%s“ ausgebaut.".formatted(child.getDisplayName(), device.getDisplayName());
    if (child.getData().category() == GearCategory.OPERATING_SYSTEMS) {
      text += " Die Softwarepakete gehen mit.";
    }
    if (confirm("Einbau ausbauen?", text, "Ausbauen")) {
      change(() -> device.uninstall(child));
    }
  }

  /** Rückfrage vor dem Entfernen; im Karrieremodus mit dem Hinweis, dass nichts erstattet wird. */
  private boolean confirm(@NonNull String title, @NonNull String text, @NonNull String label) {
    return AppDialogs.confirmDanger(host.services().owner(), title, character.isCreated() ? text + NO_REFUND : text,
        label);
  }

  /** Im Karrieremodus wird der Preis nach Bestätigung abgebucht; {@code true}, wenn der Kauf abgebrochen wurde. */
  private boolean chargeFailed(@NonNull String label, int nuyenCost) {
    return character.isCreated() && host.services().nuyenChargeFailed(character, "Kauf: " + label, nuyenCost);
  }
}
