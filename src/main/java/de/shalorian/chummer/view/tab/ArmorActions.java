package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.armor.Armor;
import de.shalorian.chummer.model.character.armor.ArmorMod;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.dialog.ArmorModSelectDialogController;
import de.shalorian.chummer.view.dialog.ArmorSelectDialogController;
import de.shalorian.chummer.view.dialog.DialogHandle;
import java.io.IOException;
import java.util.function.Consumer;
import org.jspecify.annotations.NonNull;

/**
 * Aktionen der Seite Rüstung (ADR-098): Kauf von Teilen und Einbauten über die Auswahldialoge, Anlegen und Ablegen,
 * Verkauf, Ausbauen und Entfernen. Bei der Erschaffung zählt ein Kauf gegen das Ressourcengeld, im Karrieremodus wird
 * er nach Bestätigung abgebucht ({@link TabServices#nuyenChargeFailed}). Entfernen und Ausbauen fragen nach, in der
 * Karriere mit dem Hinweis, dass bezahlte Nuyen verloren sind. Nach jeder Änderung läuft {@code onChanged}.
 */
final class ArmorActions {

  private static final String NO_REFUND = " Bezahlte Nuyen werden nicht erstattet.";

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull Runnable onChanged;

  /** @param onChanged zieht die Seite nach und meldet die Änderung an den Charakterbogen */
  ArmorActions(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull Runnable onChanged) {
    this.host = host;
    this.character = character;
    this.onChanged = onChanged;
  }

  /** Führt eine Änderung aus und zieht die Anzeigen nach. */
  private void change(@NonNull Runnable mutation) {
    mutation.run();
    onChanged.run();
  }

  /** Öffnet die Rüstungsauswahl und kauft die Wahl; {@code bought} wählt das neue Teil danach aus. */
  void addArmor(@NonNull Consumer<Armor> bought) {
    try {
      DialogHandle dialog = host.services().openDialog("ArmorSelectDialog.fxml", "Rüstung hinzufügen");
      ArmorSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(piece -> {
        if (chargeFailed(piece.getName(), piece.getNuyenCost())) {
          return;
        }
        change(() -> character.getEquipment().addArmor(piece));
        bought.accept(piece);
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Öffnet den Einbau-Dialog für {@code piece} und baut die Wahl ein (Kauf wie bei Rüstung). */
  void install(@NonNull Armor piece) {
    String problem = piece.installProblem();
    if (problem != null) {
      host.services().warn("Einbauen", problem);
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("ArmorModSelectDialog.fxml", "Einbau in " + piece.getName());
      ArmorModSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setTarget(character, piece);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(mod -> {
        if (chargeFailed(mod.getDisplayName() + " in " + piece.getName(), mod.getNuyenCost())) {
          return;
        }
        change(() -> piece.install(mod));
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  void setEquipped(@NonNull Armor piece, boolean equipped) {
    change(() -> piece.setEquipped(equipped));
  }

  void setAllEquipped(boolean equipped) {
    change(() -> character.getEquipment().getArmor().forEach(piece -> piece.setEquipped(equipped)));
  }

  /** Verkauf im Karrieremodus mit Erlösabfrage (GRW S. 358), samt Einbauten. */
  void sell(@NonNull Armor piece) {
    if (host.services().sell(character, piece.getName(), piece.getNuyenCost())) {
      change(() -> character.getEquipment().removeArmor(piece));
    }
  }

  void remove(@NonNull Armor piece) {
    String text = "„%s“ wird %sentfernt.".formatted(piece.getName(),
        piece.getMods().isEmpty() ? "" : "mit allen Einbauten ");
    if (confirm("Rüstung entfernen?", text, "Entfernen")) {
      change(() -> character.getEquipment().removeArmor(piece));
    }
  }

  void uninstall(@NonNull Armor piece, @NonNull ArmorMod mod) {
    if (piece.uninstallProblem(mod) != null) {
      return;
    }
    if (confirm("Einbau ausbauen?", "„%s“ wird aus „%s“ ausgebaut.".formatted(mod.getDisplayName(), piece.getName()),
        "Ausbauen")) {
      change(() -> piece.uninstall(mod));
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
