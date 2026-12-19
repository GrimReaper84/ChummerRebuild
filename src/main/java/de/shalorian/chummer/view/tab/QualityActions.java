package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.quality.CharacterQuality;
import de.shalorian.chummer.model.character.quality.QualityType;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.QualitySelectDialogController;
import de.shalorian.chummer.view.dialog.QualitySelectResult;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;

/**
 * Hinzufügen und Entfernen von Gaben und Handicaps samt Rückfragen und Karma-Buchung. Jede Änderung meldet
 * {@link CharacterTabHost#onQualitiesChanged()}, weil Attribute, Fertigkeiten, Cyberware und die Sichtbarkeit der
 * Magie-/Technomancer-Bereiche davon abhängen.
 */
final class QualityActions {

  private final @NonNull Character character;
  private final @NonNull CharacterTabHost host;

  QualityActions(@NonNull Character character, @NonNull CharacterTabHost host) {
    this.character = character;
    this.host = host;
  }

  /** Öffnet den Auswahldialog, bis der Nutzer ohne „noch eine“ schließt. */
  void add(@NonNull QualityType filter) {
    boolean again = true;
    while (again) {
      again = addOnce(filter);
    }
  }

  /**
   * Entfernt eine gewählte Gabe. Handicaps in der Karriere loszuwerden kostet die doppelten GP in Karma (siehe
   * {@link Character#getQualityKarmaCost}); alle anderen Fälle (Erschaffung, Gaben, Gratis-Einträge) kosten nichts.
   */
  void remove(@NonNull CharacterQuality quality) {
    String blocked = character.getQualityRemovalBlockReason(quality);
    if (blocked != null) {
      host.services().warn("Nicht möglich", blocked + ".");
      return;
    }
    if (!confirmRemovalConsequences(quality)) {
      return;
    }
    if (character.isCreated() && quality.data().type() == QualityType.NEGATIVE && !quality.gratis()
        && host.services().karmaChargeFailed(character, LogCategory.QUALITY,
            "%s loswerden".formatted(quality.displayName()), character.getQualityKarmaCost(quality.data()))) {
      return;
    }
    character.removeQuality(quality);
    host.onQualitiesChanged();
  }

  /**
   * Fragt nach, wenn das Entfernen mehr bewirkt als den Wegfall der Gabe: mit entfernte Gaben, nicht mehr erlernbare
   * Fertigkeiten, gesunkene Maxima (siehe {@link Character#getQualityRemovalConsequences(CharacterQuality)}). Ohne
   * solche Folgen keine Rückfrage.
   *
   * @return true, wenn entfernt werden darf
   */
  private boolean confirmRemovalConsequences(@NonNull CharacterQuality quality) {
    List<String> consequences = character.getQualityRemovalConsequences(quality);
    if (consequences.isEmpty()) {
      return true;
    }
    String list = consequences.stream().map(line -> "• " + line).collect(Collectors.joining("\n"));
    return host.services().confirmYesNo("Quality entfernen",
        "\"%s\" wirklich entfernen?".formatted(quality.displayName()), "Dabei ändert sich außerdem:\n" + list);
  }

  /**
   * Öffnet den Auswahldialog einmal und wertet das Ergebnis aus.
   *
   * @return ob der Dialog erneut geöffnet werden soll ({@code addAnother})
   */
  private boolean addOnce(@NonNull QualityType filter) {
    try {
      DialogHandle dialog = host.services().openDialog("QualitySelectDialog.fxml", "Quality hinzufügen");
      QualitySelectDialogController controller = dialog.loader().getController();
      controller.setStage(dialog.stage());
      controller.setCharacter(character);
      controller.setFilter(filter);
      dialog.stage().showAndWait();

      Optional<QualitySelectResult> result = controller.getResult();
      if (result.isEmpty()) {
        return false;
      }
      tryAdd(result.get());
      host.onQualitiesChanged();
      return result.get().addAnother();
    } catch (IOException _) {
      host.services().showDialogLoadError();
      return false;
    }
  }

  private void tryAdd(@NonNull QualitySelectResult selection) {
    // Erst prüfen, dann Karma abbuchen, damit bei einer Ablehnung kein Karma verloren geht.
    String problem = character.getQualityAddProblem(selection.data(), selection.gratis(), selection.choice());
    if (problem != null) {
      host.services().warn("Nicht wählbar", problem);
      return;
    }
    // Eine Gabe in der Karriere kostet die doppelten GP in Karma; gratis steht sie mit 0 im Protokoll (ADR-071).
    if (character.isCreated() && selection.data().type() == QualityType.POSITIVE) {
      String label = "%s erwerben".formatted(selection.data().name());
      if (selection.gratis()) {
        host.services().bookKarma(character, LogCategory.QUALITY, label, 0);
      } else if (host.services().karmaChargeFailed(character, LogCategory.QUALITY, label,
          character.getQualityKarmaCost(selection.data()))) {
        return;
      }
    }
    character.addQuality(selection.data(), selection.gratis(), selection.choice());
  }
}
