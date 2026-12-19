package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.model.character.contact.Enemy;
import de.shalorian.chummer.model.character.contact.GroupModifier;
import de.shalorian.chummer.model.character.contact.NetworkType;
import de.shalorian.chummer.view.dialog.ContactEditDialogController;
import de.shalorian.chummer.view.dialog.ContactEditResult;
import de.shalorian.chummer.view.dialog.ContactModifierResult;
import de.shalorian.chummer.view.dialog.DialogHandle;
import java.io.IOException;
import java.util.Optional;
import java.util.function.IntFunction;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Anlegen, Bearbeiten und Entfernen von Kontakten und Feinden. Bearbeiten ändert mit dem Runner-Kompendium auch Art und
 * Modifikatoren (RK S. 132, 137). Änderungen an Feinden melden {@link CharacterTabHost#onQualitiesChanged()}, weil das
 * Handicap Feind aus ihnen folgt (RK S. 110).
 */
final class ContactActions {

  private final @NonNull Character character;
  private final @NonNull CharacterTabHost host;
  private final @NonNull Runnable rebuild;
  private final boolean rk;

  ContactActions(@NonNull Character character, @NonNull CharacterTabHost host, @NonNull Runnable rebuild, boolean rk) {
    this.character = character;
    this.host = host;
    this.rebuild = rebuild;
    this.rk = rk;
  }

  void addContact() {
    // eine neue Connection beginnt mit Connection und Loyalität auf dem Minimum
    String problem = character.getCreationShortfallProblem(
        2 * Contact.MIN_RATING * character.getContactPointCreationCost());
    if (problem != null) {
      host.services().warn("Kontakt hinzufügen", problem);
      return;
    }
    openDialog("Kontakt hinzufügen").ifPresent(result -> {
      character.addContact(result.name(), result.description());
      contactsChanged();
    });
  }

  void editContact(@NonNull Contact contact) {
    edit(contact, "Kontakt bearbeiten", character.getContactLockReason(contact),
        delta -> character.getContactModifierProblem(contact, delta));
  }

  void removeContact(@NonNull Contact contact) {
    character.removeContact(contact);
    contactsChanged();
  }

  void addEnemy() {
    String problem = character.getEnemyChangeProblem(2);
    if (problem != null) {
      host.services().warn("Feind hinzufügen", problem);
      return;
    }
    openDialog("Feind hinzufügen").ifPresent(result -> {
      character.addEnemy(result.name(), result.description());
      enemiesChanged();
    });
  }

  void editEnemy(@NonNull Enemy enemy) {
    edit(enemy.getConnection(), "Feind bearbeiten", character.getEnemyChangeProblem(0),
        delta -> character.getEnemyModifierProblem(enemy, delta));
  }

  void removeEnemy(@NonNull Enemy enemy) {
    character.removeEnemy(enemy);
    enemiesChanged();
  }

  private void edit(@NonNull Contact contact, @NonNull String title, @Nullable String lock,
      @NonNull IntFunction<@Nullable String> validator) {
    openDialog(title, contact, lock, validator).ifPresent(result -> {
      contact.setName(result.name());
      contact.setDescription(result.description());
      ContactKind kind = result.kind();
      ContactModifierResult modifiers = result.modifiers();
      if (kind != null && modifiers != null) {
        apply(contact, kind, modifiers);
      }
      contactsChanged();
    });
  }

  /** Der Wechsel der Art entfernt Modifikatoren, die die neue Art nicht kennt; danach gelten die gewählten. */
  private static void apply(@NonNull Contact contact, @NonNull ContactKind kind,
      @NonNull ContactModifierResult modifiers) {
    contact.setKind(kind);
    for (GroupModifier modifier : GroupModifier.values()) {
      if (modifier.isAllowedFor(kind)) {
        contact.setModifier(modifier, modifiers.modifiers().getOrDefault(modifier, 0));
      }
    }
    NetworkType network = modifiers.networkType();
    if (network != null) {
      contact.setNetworkType(network);
    }
  }

  /** Öffnet den Dialog zum Anlegen: nur Name und Beschreibung. */
  private @NonNull Optional<ContactEditResult> openDialog(@NonNull String title) {
    return openDialog(title, null, null, _ -> null);
  }

  /**
   * Öffnet den Dialog; {@code contact} füllt ihn vor, ohne ist es Anlegen. Art und Modifikatoren zeigt er nur beim
   * Bearbeiten mit Runner-Kompendium.
   */
  private @NonNull Optional<ContactEditResult> openDialog(@NonNull String title, @Nullable Contact contact,
      @Nullable String lock, @NonNull IntFunction<@Nullable String> validator) {
    try {
      DialogHandle dialog = host.services().openDialog("ContactEditDialog.fxml", title);
      ContactEditDialogController controller = dialog.loader().getController();
      controller.setStage(dialog.stage());
      if (contact != null && rk) {
        controller.prefillWithKind(contact, lock, validator);
      } else if (contact != null) {
        controller.prefill(contact);
      }
      dialog.stage().showAndWait();
      return controller.getResult();
    } catch (IOException _) {
      host.services().showDialogLoadError();
      return Optional.empty();
    }
  }

  private void contactsChanged() {
    rebuild.run();
    host.onBpChanged();
    host.refreshRows();
  }

  private void enemiesChanged() {
    host.onQualitiesChanged();
    host.onBpChanged();
  }
}
