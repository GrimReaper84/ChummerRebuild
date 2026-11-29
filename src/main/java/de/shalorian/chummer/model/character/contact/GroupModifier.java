package de.shalorian.chummer.model.character.contact;

import java.util.List;
import org.jspecify.annotations.NonNull;

/**
 * Modifikatoren einer Gruppen-Connection (RK S. 132): Größe, Reichweite des Einflusses, magische und Matrix-Ressourcen
 * erhöhen die Connectionstufe. Virtuelle Connections kennen nur Mitglieder und Matrix (RK S. 137).
 */
public enum GroupModifier {
  MEMBERS("Mitglieder", List.of(new GroupModifierLevel("2–19", 1), new GroupModifierLevel("20–99", 2),
      new GroupModifierLevel("100–1.000", 4), new GroupModifierLevel("über 1.000", 6))),
  INFLUENCE("Einfluss", List.of(new GroupModifierLevel("Stadtviertel", 1), new GroupModifierLevel("Sprawl", 2),
      new GroupModifierLevel("national", 4), new GroupModifierLevel("global", 6))),
  MAGIC("Magie", List.of(new GroupModifierLevel("einige Erwachte", 1), new GroupModifierLevel("meist Erwachte", 4),
      new GroupModifierLevel("umfassend", 6))),
  MATRIX("Matrix", List.of(new GroupModifierLevel("aktiv", 1), new GroupModifierLevel("weitreichend", 2),
      new GroupModifierLevel("tiefgreifend", 4)));

  private final @NonNull String displayName;
  private final @NonNull List<GroupModifierLevel> levels;

  GroupModifier(@NonNull String displayName, @NonNull List<GroupModifierLevel> levels) {
    this.displayName = displayName;
    this.levels = levels;
  }

  public @NonNull String getDisplayName() {
    return displayName;
  }

  /** Mögliche Stufen, aufsteigend. */
  public @NonNull List<GroupModifierLevel> getLevels() {
    return levels;
  }

  /** Ob es eine Stufe mit diesem Zuschlag gibt. */
  public boolean isValidValue(int value) {
    return levels.stream().anyMatch(l -> l.value() == value);
  }

  /** Ob die Art diesen Modifikator haben darf: Gruppe alle, virtuell nur Mitglieder und Matrix, Person keinen. */
  public boolean isAllowedFor(@NonNull ContactKind kind) {
    return switch (kind) {
      case PERSON -> false;
      case GROUP -> true;
      case VIRTUAL -> this == MEMBERS || this == MATRIX;
    };
  }
}
