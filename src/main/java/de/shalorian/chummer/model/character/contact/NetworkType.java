package de.shalorian.chummer.model.character.contact;

import org.jspecify.annotations.NonNull;

/**
 * Netzwerkart einer virtuellen Connection (RK S. 137). Sie ändert nur Würfe bei der Beinarbeit und steht deshalb
 * nur als Angabe da.
 */
public enum NetworkType {
  GENERAL("Allgemein"),
  THEMATIC("Thematisch"),
  SPECIALIZED("Spezialisiert");

  private final @NonNull String displayName;

  NetworkType(@NonNull String displayName) {
    this.displayName = displayName;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }
}
