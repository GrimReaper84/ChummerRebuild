package de.shalorian.chummer.persistence;

import java.util.LinkedHashMap;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Kontakt bzw. Connection eines Feindes; Art, Modifikatoren, Netzwerkart und Gabe fehlen in älteren Dateien. */
class ContactEntry {

  /** Gratis-Anteil aus dem Spielleiter-Modus (ADR-070); fehlt in älteren Dateien, dann 0. */
  public int gmFreeBp;

  public @NonNull String name = "";
  public @Nullable String description = null;
  public int connection = 1;
  public int loyalty = 1;
  /** {@code ContactKind}-Name; fehlt er, ist es eine Person. */
  public @NonNull String kind = "PERSON";
  /** {@code GroupModifier}-Name → Zuschlag. */
  public @NonNull Map<String, Integer> modifiers = new LinkedHashMap<>();
  public @Nullable String networkType = null;
  /** Gabe, aus der die Connection stammt (Mafiasoldat). */
  public @Nullable String grantedBy = null;

  public ContactEntry() {
  }

  public ContactEntry(@NonNull String name, @Nullable String description, int connection,
      int loyalty) {
    this.name = name;
    this.description = description;
    this.connection = connection;
    this.loyalty = loyalty;
  }
}
