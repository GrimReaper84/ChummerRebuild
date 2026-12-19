package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Label;
import org.jspecify.annotations.NonNull;

/**
 * Karte Kontakte: je Kontakt Name mit Angaben, bei der Erschaffung darunter die Kosten (1 BP je Punkt, GRW S. 112;
 * 2 Karma, RK S. 46), Connection und Loyalität als Stepper, Bearbeiten und Entfernen. In der Karriere sind die Stufen frei
 * änderbar, weil das Grundregelwerk keinen Kauf mit Karma kennt. Kontakte aus Gaben sind fest (RK S. 106).
 */
final class ContactCard extends Card {

  private final @NonNull Character character;
  private final @NonNull ContactActions actions;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> refreshers;
  private final boolean rk;

  ContactCard(@NonNull Character character, @NonNull ContactActions actions, @NonNull IncrementWiring wiring,
      @NonNull List<Runnable> refreshers, boolean rk) {
    this.character = character;
    this.actions = actions;
    this.wiring = wiring;
    this.refreshers = refreshers;
    this.rk = rk;
    setKind(CardKind.SECTION);
    setTitle("Kontakte");
    setTrailing(AppButton.add("Kontakt hinzufügen", actions::addContact));
    DataGrid<Contact> grid = new DataGrid<>(List.of(
        GridColumn.<Contact>node("Kontakt", this::name).growing(),
        GridColumn.node("Verbindung", this::connection),
        GridColumn.node("Loyalität", this::loyalty),
        GridColumn.node("", this::buttons)))
        .withEmptyState(new EmptyState("Keine Kontakte", "Hinzufügen über den Knopf oben rechts", null));
    grid.show(character.getContacts());
    getContent().add(grid);
  }

  private @NonNull Node name(@NonNull Contact contact) {
    // Kurzform ohne Seitenangabe, damit der Name Platz behält; die volle Form mit Seite nennt die Sperre der Stufen
    // (Character.getContactLockReason).
    String origin = contact.getGrantedBy() != null ? "Aus der Gabe " + contact.getGrantedBy() : null;
    // Kosten nur bei der Erschaffung und mit eingeschalteter Kostenanzeige; ein Kontakt aus einer Gabe kostet nichts
    boolean showCost = !character.isCreated() && wiring.isCostColumnShown() && contact.getGrantedBy() == null;
    return ContactRows.name(contact, rk, origin, showCost ? () -> cost(contact) : null, null, refreshers);
  }

  private @NonNull Node connection(@NonNull Contact contact) {
    return stepper(ContactRows.connectionModel(contact, character.getContactLockReason(contact),
        delta -> character.getContactModifierProblem(contact, delta)));
  }

  private @NonNull Node loyalty(@NonNull Contact contact) {
    return stepper(new RatingModel(contact.getName() + " Loyalität", contact::getLoyalty, contact::setLoyalty,
        Contact.MIN_RATING, Contact.MAX_RATING, character.getContactLockReason(contact)));
  }

  private @NonNull Node stepper(@NonNull RowModel model) {
    return character.isCreated() ? wiring.freeStepper(refreshers, model)
        : wiring.stepper(refreshers, model, character, LogCategory.CONTACT, new Label());
  }

  private @NonNull String cost(@NonNull Contact contact) {
    return "Kosten: " + Numbers.integer(character.getContactCreationCost(contact)) + " "
        + character.getCreationMethod().getUnit();
  }

  private @NonNull Node buttons(@NonNull Contact contact) {
    String lock = character.getContactLockReason(contact);
    return ContactRows.buttons(contact.getName(), () -> actions.editContact(contact),
        () -> actions.removeContact(contact), lock);
  }
}
