package de.shalorian.chummer.model.character.contact;

import de.shalorian.chummer.model.character.Contact;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Ein Feind (RK S. 140): eine Connection mit Art und Modifikatoren wie ein Kontakt, aber statt der Loyalität eine
 * Feindschaftsstufe 1–6. Bringt als Handicap Feind (RK S. 110) GP in Höhe von modifizierter Connection plus
 * Feindschaftsstufe.
 */
public class Enemy {

  public static final int MIN_ENMITY = 1;
  public static final int MAX_ENMITY = 6;

  /** Feindschaftsstufen 1–6 (RK S. 141) in eigenen Worten. */
  private static final List<String> ENMITY_LEVELS = List.of(
      "Konkurrent: selten unterwegs oder in ganz anderen Kreisen",
      "Rivale: bekannt und oft zu sehen; das Umfeld weiß von der Feindschaft",
      "Widersacher: stört regelmäßig und erschwert manchen Auftrag",
      "Gegenspieler: dieselben Kreise, häufige Zusammenstöße; die Szene kennt die Fehde",
      "Todfeind: scheint dem Charakter überallhin zu folgen",
      "Nemesis: lebt dafür, dem Charakter zu schaden; alle seine Connections kennen ihn");

  private final @NonNull Contact connection;
  private int enmity = MIN_ENMITY;

  public Enemy(@NonNull String name, @Nullable String description) {
    this.connection = new Contact(name, description);
  }

  /** Name, Beschreibung, Art, Connectionstufe und Modifikatoren; die Loyalität dieses Kontakts zählt nicht. */
  public @NonNull Contact getConnection() {
    return connection;
  }

  public int getEnmity() {
    return enmity;
  }

  public void setEnmity(int enmity) {
    if (enmity < MIN_ENMITY || enmity > MAX_ENMITY) {
      throw new IllegalArgumentException("%s: Feindschaftsstufe %d liegt außerhalb [%d/%d]"
          .formatted(connection.getName(), enmity, MIN_ENMITY, MAX_ENMITY));
    }
    this.enmity = enmity;
  }

  /** Beschreibung einer Feindschaftsstufe für Tooltips, z.B. „Stufe 2 – Rivale: …“ (RK S. 141). */
  public static @NonNull String enmityDescription(int enmity) {
    return "Stufe %d – %s (RK S. 141)".formatted(enmity, ENMITY_LEVELS.get(enmity - 1));
  }

  /** GP-Bonus dieses Feindes: modifizierte Connection plus Feindschaftsstufe (RK S. 110). */
  public int getBonus() {
    return connection.getModifiedConnection() + enmity;
  }
}
