package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.technomancer.ComplexForm;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.grid.RowModel;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Stufe einer Komplexen Form: höchstens die wirksame Resonanz ({@link Character#getComplexFormRaiseProblem}), 1 BP je
 * Stufe bei der Erschaffung, Karma nach {@link ComplexForm#getKarmaCost(int)} in der Karriere.
 */
final class ComplexFormRowModel implements RowModel {

  private final @NonNull Character character;
  private final @NonNull ComplexForm form;

  ComplexFormRowModel(@NonNull Character character, @NonNull ComplexForm form) {
    this.character = character;
    this.form = form;
  }

  @Override
  public int value() {
    return form.getRating();
  }

  @Override
  public int min() {
    return ComplexForm.MIN_RATING;
  }

  @Override
  public int max() {
    return character.hasResonance() ? character.getEffectiveMagicOrResonanceValue() : ComplexForm.MIN_RATING;
  }

  @Override
  public @Nullable String incrementProblem() {
    return character.getComplexFormRaiseProblem(form);
  }

  @Override
  public int bpStepCost() {
    return form.getBpCostPerRating();
  }

  @Override
  public @NonNull String bpDisplayText() {
    int bp = form.getRating() * form.getBpCostPerRating();
    return Numbers.integer(bp) + " BP";
  }

  @Override
  public int karmaStepCost() {
    return form.getKarmaCost(form.getRating());
  }

  @Override
  public void increment() {
    form.setRating(form.getRating() + 1);
  }

  @Override
  public void decrement() {
    form.setRating(form.getRating() - 1);
  }

  @Override
  public @NonNull String actionLabel(int from, int to) {
    return form.getName() + " " + Numbers.integer(from) + " → " + Numbers.integer(to);
  }
}
