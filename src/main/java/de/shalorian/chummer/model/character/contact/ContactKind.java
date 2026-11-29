package de.shalorian.chummer.model.character.contact;

import org.jspecify.annotations.NonNull;

/** Art einer Connection: einzelne Person (GRW S. 285), Gruppe (RK S. 132) oder virtuelles Netzwerk (RK S. 137). */
public enum ContactKind {
  PERSON("Person"),
  GROUP("Gruppe"),
  VIRTUAL("Virtuell");

  private final @NonNull String displayName;

  ContactKind(@NonNull String displayName) {
    this.displayName = displayName;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }
}
