package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.view.grid.RowModel;
import org.jspecify.annotations.NonNull;

/**
 * Stepper „Magie für Kräfte“ des Magieradepten (GRW S. 229): kostet weder BP noch Karma; Grenzen aus {@link
 * de.shalorian.chummer.model.character.adept.AdeptPowers#getMinAdeptMagic()} bis zur wirksamen Magie.
 */
final class AdeptMagicRowModel implements RowModel {

  private final @NonNull Character character;

  AdeptMagicRowModel(@NonNull Character character) {
    this.character = character;
  }

  @Override
  public int value() {
    return character.getAdeptPowers().getAdeptMagic();
  }

  @Override
  public int min() {
    return character.getAdeptPowers().getMinAdeptMagic();
  }

  @Override
  public int max() {
    return character.getEffectiveMagicOrResonanceValue();
  }

  @Override
  public int bpStepCost() {
    return 0;
  }

  @Override
  public @NonNull String bpDisplayText() {
    return "";
  }

  @Override
  public int karmaStepCost() {
    return 0;
  }

  @Override
  public void increment() {
    character.getAdeptPowers().setAdeptMagic(value() + 1);
  }

  @Override
  public void decrement() {
    character.getAdeptPowers().setAdeptMagic(value() - 1);
  }

  @Override
  public @NonNull String actionLabel(int from, int to) {
    return "Magie für Kräfte " + from + " → " + to;
  }
}
