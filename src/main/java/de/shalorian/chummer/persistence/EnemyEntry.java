package de.shalorian.chummer.persistence;

import org.jspecify.annotations.NonNull;

/** Feind (RK S. 140): seine Connection und die Feindschaftsstufe. */
class EnemyEntry {

  public @NonNull ContactEntry connection = new ContactEntry();
  public int enmity = 1;

  public EnemyEntry() {
  }

  EnemyEntry(@NonNull ContactEntry connection, int enmity) {
    this.connection = connection;
    this.enmity = enmity;
  }
}
