package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.cyberware.Cyberware;
import de.shalorian.chummer.model.character.cyberware.EquipmentKind;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.dialog.CyberwareSelectDialogController;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.GearSelectDialogController;
import java.io.IOException;
import org.jspecify.annotations.NonNull;

/**
 * Aktionen der Seite Cyber- &amp; Bioware (ADR-095): Kauf über die Auswahldialoge, Einbau von Zubehör und Kommlink,
 * An- und Abnehmen von Gliedern, Ausbau. Bei der Erschaffung zählt ein Kauf gegen das Ressourcengeld, im
 * Karrieremodus wird er nach Bestätigung abgebucht ({@link TabServices#nuyenChargeFailed}). Entfernen eines Implantats
 * oder Glieds fragt nach, weil Zubehör, Einbauten und Kommlink mit wegfallen; einzelnes Zubehör, Kommlink und
 * Programme baut ein Klick aus. Nach jeder Änderung läuft {@code onChanged}.
 */
final class ImplantActions {

  private static final String SELECT_DIALOG = "CyberwareSelectDialog.fxml";
  private static final String GEAR_DIALOG = "GearSelectDialog.fxml";

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Runnable onChanged;

  /** @param onChanged baut die Seite neu und meldet die Änderung an den Charakterbogen */
  ImplantActions(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onChanged) {
    this.host = host;
    this.character = character;
    this.onChanged = onChanged;
  }

  /** Führt eine Änderung aus und zieht die Anzeigen nach. */
  void change(@NonNull Runnable mutation) {
    mutation.run();
    onChanged.run();
  }

  /** Öffnet die Auswahl für Cyberware bzw. Bioware und implantiert die Wahl. */
  void addImplant(@NonNull EquipmentKind kind) {
    try {
      DialogHandle dialog = host.services().openDialog(SELECT_DIALOG, kind.getDisplayName() + " hinzufügen");
      CyberwareSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setKind(kind);
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(this::buy);
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /**
   * Kauft ein Glied über den Dialog (Kauf wie bei Implantaten). An einer belegten Stelle kommt es abgenommen dazu; der
   * Dialog weist vorher darauf hin.
   */
  void addLimb() {
    try {
      DialogHandle dialog = host.services().openDialog(SELECT_DIALOG, "Cyberglied hinzufügen");
      CyberwareSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      ctrl.setLimbMode();
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(this::buy);
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  private void buy(@NonNull Cyberware implant) {
    if (chargeFailed(label(implant), implant.getNuyenCost())) {
      return;
    }
    change(() -> character.getImplants().add(implant));
  }

  /**
   * Wählt Zubehör für ein Basissystem (Cyberaugen, Cyberohren) bzw. einen Einbau für ein Glied und baut es ein; kostet
   * Kapazität, keine Essenz. In Gliedern prüft {@code Implants#installInLimb} die Regeln mit Charakterbezug.
   */
  void installAccessory(@NonNull Cyberware base) {
    try {
      DialogHandle dialog = host.services().openDialog(SELECT_DIALOG, "Zubehör für " + base.getName());
      CyberwareSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      ctrl.setInstallTarget(base);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(accessory -> {
        if (chargeFailed(label(accessory) + " in " + base.getName(), accessory.getNuyenCost())) {
          return;
        }
        change(() -> {
          if (base.getLocation() != null) {
            character.getImplants().installInLimb(base, accessory);
          } else {
            base.install(accessory);
          }
        });
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Wählt ein Kommlink-Modell aus dem Ausrüstungskatalog und baut es in die Kommlink-Headware ein (GRW S. 386). */
  void installCommlink(@NonNull Cyberware headware) {
    try {
      DialogHandle dialog = host.services().openDialog(GEAR_DIALOG, "Kommlink einbauen");
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCommlinkTarget(character, headware);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(commlink -> {
        if (chargeFailed(commlink.getName() + " in " + headware.getName(), commlink.getNuyenCost())) {
          return;
        }
        change(() -> headware.setCommlink(commlink));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Baut Betriebssystem, Module oder Programme in das Kommlink der Kommlink-Headware ein, wie im Ausrüstungs-Tab. */
  void installIntoCommlink(@NonNull Gear commlink) {
    try {
      DialogHandle dialog = host.services().openDialog(GEAR_DIALOG, "Einbau in " + commlink.getName());
      GearSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setInstallTarget(character, commlink);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(part -> {
        if (chargeFailed(part.getName() + " in " + commlink.getName(), part.getNuyenCost())) {
          return;
        }
        change(() -> commlink.install(part));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Schließt ein Glied an bzw. nimmt es ab; mehrfach belegte Stellen zeigt die Seite als Hinweis. */
  void toggleAttached(@NonNull Cyberware limb) {
    change(() -> limb.setAttached(!limb.isAttached()));
  }

  /** Entfernt ein Implantat oder Glied nach Rückfrage; Zubehör, Einbauten und Kommlink fallen mit weg. */
  void remove(@NonNull Cyberware implant) {
    boolean hasContent = !implant.getInstalled().isEmpty() || implant.getCommlink() != null;
    String text = "„%s“ wird %sentfernt.".formatted(implant.getDisplayName(),
        hasContent ? "mit Zubehör, Einbauten und Kommlink " : "");
    if (character.isCreated()) {
      text += " Bezahlte Nuyen werden nicht erstattet.";
    }
    String title = implant.getLocation() != null ? "Glied entfernen?" : "Implantat entfernen?";
    if (AppDialogs.confirmDanger(host.services().owner(), title, text, "Entfernen")) {
      change(() -> character.getImplants().remove(implant));
    }
  }

  /** Im Karrieremodus wird der Preis nach Bestätigung abgebucht; {@code true}, wenn der Kauf abgebrochen wurde. */
  private boolean chargeFailed(@NonNull String label, int nuyenCost) {
    return character.isCreated() && host.services().nuyenChargeFailed(character, "Kauf: " + label, nuyenCost);
  }

  /** Bezeichnung eines Implantats für Log-Einträge, z.B. „Dermalpanzerung (Stufe 2, Alphaware)“. */
  private static @NonNull String label(@NonNull Cyberware implant) {
    String details = implant.getGrade().getDisplayName();
    if (implant.getData().hasRating()) {
      details = "Stufe " + Numbers.integer(implant.getRating()) + ", " + details;
    }
    return implant.getDisplayName() + " (" + details + ")";
  }
}
