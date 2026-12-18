package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.skill.ExoticSkills;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.view.dialog.DialogButtons;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.ExoticSkillAddDialogController;
import de.shalorian.chummer.view.dialog.ExoticSkillAddResult;
import java.io.IOException;
import java.util.Objects;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Aktionen der aktiven Fertigkeiten, die einen Dialog brauchen: Auskoppeln, Spezialisieren, Exotische Fertigkeiten. */
final class SkillActions {

  private final @NonNull Character character;
  private final @NonNull CharacterTabHost host;
  private final @NonNull Runnable rebuild;

  /** {@code rebuild} baut die Zeilen neu, wenn sich ihre Verdrahtung oder Anzahl ändert. */
  SkillActions(@NonNull Character character, @NonNull CharacterTabHost host, @NonNull Runnable rebuild) {
    this.character = character;
    this.host = host;
    this.rebuild = rebuild;
  }

  private void rebuildAndNotify() {
    rebuild.run();
    host.onBpChanged();
    host.refreshRows();
  }

  void decouple(@NonNull String groupName) {
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "", DialogButtons.OK, DialogButtons.CANCEL);
    TabServices.applyDialogStyle(confirm);
    confirm.setTitle("Gruppe auskoppeln");
    confirm.setHeaderText("Skillgruppe \"" + groupName + "\" wirklich auskoppeln?");
    int rating = character.getGroupRating(groupName);
    String costInfo = rating == 0 ? ""
        : character.isKarmaCreation() && !character.isCreated()
            ? "\nAchtung: Die " + groupName + "-Skills werden ab jetzt einzeln mit Karma bepreist (RK S. 45)."
            : "\nAchtung: Die " + groupName + "-Skills werden ab jetzt einzeln bepreist "
                + "(je " + (rating * 4) + " BP statt " + (rating * 10) + " BP gesamt).";
    confirm.setContentText("Nach dem Auskoppeln können die Skills der Gruppe unabhängig voneinander "
        + "erhöht werden." + costInfo);
    confirm.showAndWait().filter(button -> button == DialogButtons.OK).ifPresent(_ -> {
      character.decoupleGroup(groupName);
      rebuildAndNotify();
    });
  }

  /**
   * Legt eine Exotik-Instanz an. Im Karrieremodus ist das eine neue Fertigkeit: 4 Karma, Start mit Wert 1 (GRW S. 313);
   * die Buchung kommt vor dem Anlegen, damit Rückgängig den Stand ohne Instanz wiederherstellt.
   *
   * @return true, wenn eine Fertigkeit angelegt wurde
   */
  boolean addExotic() {
    try {
      DialogHandle dialog = host.services().openDialog("ExoticSkillAddDialog.fxml", "Exotische Fertigkeit hinzufügen");
      ExoticSkillAddDialogController controller = dialog.loader().getController();
      controller.setStage(dialog.stage());
      controller.setup(character);
      dialog.stage().showAndWait();
      return controller.getResult().filter(this::addExotic).isPresent();
    } catch (IOException _) {
      host.services().showDialogLoadError();
      return false;
    }
  }

  private boolean addExotic(@NonNull ExoticSkillAddResult result) {
    if (character.isCreated()) {
      int cost = character.getSkillKarmaCost(Objects.requireNonNull(character.getSkill(result.base())));
      String name = ExoticSkills.instanceName(result.base(), result.target());
      if (host.services().karmaChargeFailed(character, LogCategory.SKILL, name + " 0 → 1", cost)) {
        return false;
      }
      character.addExoticSkill(result.base(), result.target()).setRating(1);
    } else {
      character.addExoticSkill(result.base(), result.target());
    }
    rebuildAndNotify();
    return true;
  }

  void removeExotic(@NonNull Skill skill) {
    character.removeExoticSkill(skill);
    rebuildAndNotify();
  }

  /**
   * Setzt, ändert oder löscht (leere Eingabe) die Spezialisierung. Bei der Erschaffung kostet nur das erste Setzen
   * ({@link Character#getActiveSkillSpecializationBpCost()}), in der Karriere jede Änderung Karma (GRW S. 312).
   */
  void editSpecialization(@NonNull Skill skill) {
    String current = skill.getSpecialization();
    TextInputDialog dialog = new TextInputDialog(current != null ? current : "");
    dialog.getDialogPane().getButtonTypes().setAll(DialogButtons.OK, DialogButtons.CANCEL);
    TabServices.applyDialogStyle(dialog);
    dialog.setTitle("Spezialisierung");
    dialog.setHeaderText(skill.getName() + " – Spezialisierung");
    dialog.setContentText("Spezialisierung:");
    dialog.showAndWait().map(String::trim)
        .ifPresent(value -> applySpecialization(skill, value.isBlank() ? null : value));
  }

  private void applySpecialization(@NonNull Skill skill, @Nullable String specialization) {
    if (!character.isCreated()) {
      character.setSkillSpecialization(skill, specialization);
      host.refreshRows();
      host.onBpChanged();
      return;
    }
    String group = skill.getGroupName();
    String warning = group != null && character.isGroupCoupled(group)
        ? "Dies löst die Fertigkeitsgruppe \"" + group + "\" auf. Die Mitglieder "
        + "behalten ihr aktuelles Rating, können danach aber einzeln gesteigert werden."
        : null;
    String label = skill.getName() + ": Spezialisierung \"" + (specialization == null ? "–" : specialization) + "\"";
    if (!host.services().karmaChargeFailed(character, LogCategory.SKILL, label,
        character.getSpecializationKarmaCost(), warning)) {
      character.setSkillSpecialization(skill, specialization);
      // Neu bauen statt nur bewerten: Eine aufgelöste Gruppe verdrahtet ihre Mitglieder anders.
      rebuildAndNotify();
    }
  }
}
