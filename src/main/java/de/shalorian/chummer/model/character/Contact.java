package de.shalorian.chummer.model.character;

import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.model.character.contact.GroupModifier;
import de.shalorian.chummer.model.character.contact.NetworkType;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Ein Kontakt (NSC) eines Charakters mit Connection- und Loyalitätsstufe (SR4-Grundregelwerk S.
 * 329f., jeweils 1–6). Mit dem Runner-Kompendium auch Gruppen und virtuelle Netzwerke, deren Modifikatoren die
 * Connectionstufe erhöhen (RK S. 132, 137). Keine Datei-Verknüpfung wie im C#-Original. Namensduplikate sind
 * zulässig (siehe {@link Character#addContact(String, String)}).
 */
public class Contact {

  public static final int MIN_RATING = 1;
  public static final int MAX_RATING = 6;
  /** Höchste Connectionstufe mit Gruppenmodifikatoren (RK S. 132, Grenze für Straßenkampagnen). */
  public static final int MAX_MODIFIED_CONNECTION = 14;

  /** Gratis-Anteil (BP) aus dem Spielleiter-Modus bei der Erschaffung, ADR-070; zählt nicht gegen die 400 BP. */
  private int gmFreeBp;
  private @NonNull String name;
  private @Nullable String description;
  private int connection = MIN_RATING;
  private int loyalty = MIN_RATING;
  private @NonNull ContactKind kind = ContactKind.PERSON;
  private final Map<GroupModifier, Integer> modifiers = new EnumMap<>(GroupModifier.class);
  private @Nullable NetworkType networkType;
  private @Nullable String grantedBy;

  /**
   * Legt einen neuen Kontakt an. Connection und Loyalty starten auf dem Minimum ({@link
   * #MIN_RATING}) und werden danach über {@link #setConnection(int)}/{@link #setLoyalty(int)}
   * angepasst.
   */
  public Contact(@NonNull String name, @Nullable String description) {
    if (name.isBlank()) {
      throw new IllegalArgumentException("Name eines Kontakts darf nicht leer sein");
    }
    this.name = name;
    setDescription(description);
  }

  public @NonNull String getName() {
    return name;
  }

  public void setName(@NonNull String name) {
    if (name.isBlank()) {
      throw new IllegalArgumentException("Name eines Kontakts darf nicht leer sein");
    }
    this.name = name;
  }

  /**
   * Freitext-Kurzbeschreibung des Kontakts, oder {@code null} wenn keine gesetzt ist. Wird in der
   * UI als Tooltip auf dem Namen angezeigt.
   */
  public @Nullable String getDescription() {
    return description;
  }

  /**
   * Setzt die Kurzbeschreibung. Ein leerer oder nur aus Leerzeichen bestehender Wert wird als
   * "keine Beschreibung" ({@code null}) normalisiert.
   */
  public void setDescription(@Nullable String description) {
    this.description = (description == null || description.isBlank())
        ? null
        : description.trim();
  }

  public int getConnection() {
    return connection;
  }

  public void setConnection(int connection) {
    if (connection < MIN_RATING || connection > MAX_RATING) {
      throw new IllegalArgumentException(
          "%s: Connection %d liegt außerhalb [%d/%d]"
              .formatted(name, connection, MIN_RATING, MAX_RATING));
    }
    this.connection = connection;
  }

  public int getLoyalty() {
    return loyalty;
  }

  public void setLoyalty(int loyalty) {
    if (loyalty < MIN_RATING || loyalty > MAX_RATING) {
      throw new IllegalArgumentException(
          "%s: Loyalty %d liegt außerhalb [%d/%d]"
              .formatted(name, loyalty, MIN_RATING, MAX_RATING));
    }
    this.loyalty = loyalty;
  }

  /** Gratis-Anteil (BP) aus dem Spielleiter-Modus bei der Erschaffung (ADR-070). */
  public int getGmFreeBp() {
    return gmFreeBp;
  }

  public void setGmFreeBp(int gmFreeBp) {
    this.gmFreeBp = Math.max(0, gmFreeBp);
  }

  public @NonNull ContactKind getKind() {
    return kind;
  }

  /**
   * Setzt die Art. Modifikatoren, die die neue Art nicht kennt, entfallen; virtuelle Connections starten mit der
   * Netzwerkart {@link NetworkType#GENERAL}, die anderen haben keine.
   */
  public void setKind(@NonNull ContactKind kind) {
    this.kind = kind;
    modifiers.keySet().removeIf(m -> !m.isAllowedFor(kind));
    networkType = kind == ContactKind.VIRTUAL ? Objects.requireNonNullElse(networkType, NetworkType.GENERAL) : null;
  }

  /** Gewählte Modifikatoren mit ihrem Zuschlag. */
  public @NonNull Map<GroupModifier, Integer> getModifiers() {
    return Collections.unmodifiableMap(modifiers);
  }

  /** Zuschlag eines Modifikators, 0 ohne. */
  public int getModifier(@NonNull GroupModifier modifier) {
    return modifiers.getOrDefault(modifier, 0);
  }

  /**
   * Setzt einen Modifikator; 0 entfernt ihn.
   *
   * @throws IllegalArgumentException wenn die Art ihn nicht kennt oder es die Stufe nicht gibt
   */
  public void setModifier(@NonNull GroupModifier modifier, int value) {
    if (value == 0) {
      modifiers.remove(modifier);
      return;
    }
    if (!modifier.isAllowedFor(kind) || !modifier.isValidValue(value)) {
      throw new IllegalArgumentException("%s: %s +%d nicht möglich".formatted(name, modifier.getDisplayName(), value));
    }
    modifiers.put(modifier, value);
  }

  /**
   * Connectionstufe samt Gruppenmodifikatoren (RK S. 132): zählt wie ein modifiziertes Attribut, darf 6 übersteigen
   * und bestimmt die BP (Beispiel S. 134: Connection 2, Mitglieder +4, Einfluss +1 ergibt 7).
   */
  public int getModifiedConnection() {
    return connection + modifiers.values().stream().mapToInt(Integer::intValue).sum();
  }

  /** Punkte, nach denen der Kontakt bei der Erschaffung BP kostet: modifizierte Connection plus Loyalität. */
  public int getRatingPoints() {
    return getModifiedConnection() + loyalty;
  }

  /** Modifikatoren als Text, z.B. „Mitglieder +4, Einfluss +1“; leer ohne. */
  public @NonNull String getModifiersText() {
    return modifiers.entrySet().stream()
        .map(e -> e.getKey().getDisplayName() + " +" + e.getValue())
        .collect(Collectors.joining(", "));
  }

  /** Netzwerkart einer virtuellen Connection (RK S. 137), sonst {@code null}. */
  public @Nullable NetworkType getNetworkType() {
    return networkType;
  }

  public void setNetworkType(@NonNull NetworkType networkType) {
    if (kind != ContactKind.VIRTUAL) {
      throw new IllegalArgumentException(name + ": Netzwerkart nur bei virtuellen Connections");
    }
    this.networkType = networkType;
  }

  /** Name der Gabe, aus der diese Connection kostenlos stammt (Mafiasoldat, RK S. 106), sonst {@code null}. */
  public @Nullable String getGrantedBy() {
    return grantedBy;
  }

  public void setGrantedBy(@Nullable String grantedBy) {
    this.grantedBy = grantedBy;
  }
}
